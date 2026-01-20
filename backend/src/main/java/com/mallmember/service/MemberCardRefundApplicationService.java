package com.mallmember.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.MemberCardRefundApplication;
import com.mallmember.entity.MemberCardTransaction;
import com.mallmember.entity.User;
import com.mallmember.mapper.MemberCardMapper;
import com.mallmember.mapper.MemberCardRefundApplicationMapper;
import com.mallmember.mapper.MemberCardTransactionMapper;
import com.mallmember.mapper.UserMapper;
import com.mallmember.mapper.PaymentOrderMapper;
import com.mallmember.entity.PaymentOrder;
import com.mallmember.vo.RefundApplicationVO;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.exception.WxPayException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 会员卡退款申请服务
 */
@Slf4j
@Service
public class MemberCardRefundApplicationService {

    @Autowired
    private MemberCardRefundApplicationMapper refundApplicationMapper;

    @Autowired
    private MemberCardMapper memberCardMapper;

    @Autowired
    private MemberCardTransactionMapper transactionMapper;

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private WxPayService wxPayService;
    
    @Autowired
    private PaymentOrderMapper paymentOrderMapper;
    
    @Value("${wx.pay.enableRealRefund:true}")
    private boolean enableRealRefund;

    /**
     * 创建退款申请
     */
    @Transactional
    public void createRefundApplication(Long userId, BigDecimal amount, String reason) {
        // 获取用户会员卡
        LambdaQueryWrapper<MemberCard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberCard::getUserId, userId);
        MemberCard card = memberCardMapper.selectOne(wrapper);
        
        if (card == null) {
            throw new RuntimeException("会员卡不存在");
        }

        // 验证余额
        if (card.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }

        // 创建退款申请
        MemberCardRefundApplication application = new MemberCardRefundApplication();
        application.setUserId(userId);
        application.setCardId(card.getId());
        application.setCardNo(card.getCardNo());
        application.setAmount(amount);
        application.setBalanceBefore(card.getBalance());
        application.setReason(reason);
        application.setStatus(0); // 0-待审核
        application.setCreatedAt(DateTimeUtil.now());
        application.setUpdatedAt(DateTimeUtil.now());

        refundApplicationMapper.insert(application);
        
        log.info("创建退款申请成功，用户ID：{}，金额：{}", userId, amount);
    }

    /**
     * 分页查询退款申请（返回VO对象）
     */
    public Page<RefundApplicationVO> getRefundApplicationPage(int page, int size, Integer status, Long userId) {
        Page<MemberCardRefundApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<MemberCardRefundApplication> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(MemberCardRefundApplication::getStatus, status);
        }
        
        if (userId != null) {
            wrapper.eq(MemberCardRefundApplication::getUserId, userId);
        }
        
        wrapper.orderByDesc(MemberCardRefundApplication::getCreatedAt);
        
        Page<MemberCardRefundApplication> entityPage = refundApplicationMapper.selectPage(pageParam, wrapper);
        
        // 转换为VO对象
        Page<RefundApplicationVO> voPage = new Page<>(page, size);
        voPage.setTotal(entityPage.getTotal());
        voPage.setPages(entityPage.getPages());
        voPage.setCurrent(entityPage.getCurrent());
        voPage.setSize(entityPage.getSize());
        
        List<RefundApplicationVO> voList = entityPage.getRecords().stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }
    
    /**
     * 将实体转换为VO对象
     */
    private RefundApplicationVO convertToVO(MemberCardRefundApplication entity) {
        RefundApplicationVO vo = new RefundApplicationVO();
        BeanUtils.copyProperties(entity, vo);
        
        // 设置字段映射
        vo.setRefundAmount(entity.getAmount());
        vo.setCardNumber(entity.getCardNo());
        
        // 查询用户名
        if (entity.getUserId() != null) {
            User user = userMapper.selectById(entity.getUserId());
            if (user != null) {
                vo.setUserName(user.getNickname() != null ? user.getNickname() : user.getPhone());
            } else {
                vo.setUserName("未知用户");
            }
        }
        
        return vo;
    }

    /**
     * 审核退款申请
     */
    @Transactional
    public void auditRefundApplication(Long applicationId, Integer status, String processRemark, Long processBy) {
        // 获取申请记录
        MemberCardRefundApplication application = refundApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw new RuntimeException("退款申请不存在");
        }

        if (application.getStatus() != 0) {
            throw new RuntimeException("该申请已处理");
        }

        // 更新申请状态
        application.setStatus(status); // 1-通过，2-拒绝
        application.setProcessRemark(processRemark);
        application.setProcessBy(processBy);
        application.setProcessedAt(DateTimeUtil.now());
        application.setUpdatedAt(DateTimeUtil.now());
        
        refundApplicationMapper.updateById(application);

        // 如果审核通过，执行退款
        if (status == 1) {
            processRefund(application);
        }
        
        log.info("退款申请审核完成，申请ID：{}，状态：{}", applicationId, status);
    }

    /**
     * 处理退款（审核通过后）
     * ⚠️ 重要：先调用微信退款API，成功后再扣减余额和记录流水
     * 这样可以确保微信退款失败时，事务能正确回滚
     */
    @Transactional
    private void processRefund(MemberCardRefundApplication application) {
        // 获取会员卡
        MemberCard card = memberCardMapper.selectById(application.getCardId());
        if (card == null) {
            throw new RuntimeException("会员卡不存在");
        }

        // 验证余额
        if (card.getBalance().compareTo(application.getAmount()) < 0) {
            throw new RuntimeException("余额不足，无法退款");
        }

        // 生成退款流水号
        String refundNo = generateTransactionNo();
        
        // ✅ 关键修复：先调用微信退款API
        // 如果微信退款失败，会抛出异常，事务自动回滚，不会扣减余额
        executeWxRefund(application, refundNo);
        
        // 微信退款成功后，才扣减余额
        BigDecimal newBalance = card.getBalance().subtract(application.getAmount());
        card.setBalance(newBalance);
        // ⚠️ 退款不影响累计充值和累计消费，只更新余额即可
        // 累计充值 = 所有充值交易的总和
        // 累计消费 = 所有消费交易的总和
        // 退款是独立的交易类型，不应该修改统计数据
        card.setUpdatedAt(DateTimeUtil.now());
        memberCardMapper.updateById(card);
        
        // 创建交易记录
        MemberCardTransaction transaction = new MemberCardTransaction();
        transaction.setUserId(application.getUserId());
        transaction.setCardId(application.getCardId());
        transaction.setTransactionNo(refundNo);
        transaction.setAmount(application.getAmount());
        transaction.setBalanceBefore(application.getBalanceBefore());
        transaction.setBalanceAfter(newBalance);
        transaction.setTransactionType(3); // 3-退款
        transaction.setRemark("余额退款到微信：" + (application.getReason() != null ? application.getReason() : ""));
        transaction.setCreatedAt(DateTimeUtil.now());
        
        transactionMapper.insert(transaction);
        
        log.info("✅ 会员卡余额退款到微信完成，卡号：{}，金额：{}", card.getCardNo(), application.getAmount());
    }
    
    /**
     * 执行微信退款（将会员卡余额退回用户微信）
     * 智能匹配充值记录：优先使用金额相等的，退款金额不能超过原充值金额
     */
    private void executeWxRefund(MemberCardRefundApplication application, String refundNo) {
        BigDecimal amount = application.getAmount();
        
        // 查找可用的微信充值记录（未全额退款的）
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentOrder::getUserId, application.getUserId())
               .eq(PaymentOrder::getBusinessType, PaymentOrder.TYPE_RECHARGE)
               .eq(PaymentOrder::getPaymentType, PaymentOrder.PAY_TYPE_WECHAT)
               .eq(PaymentOrder::getPaymentStatus, PaymentOrder.STATUS_PAID)
               .isNotNull(PaymentOrder::getTransactionId)
               .and(w -> w.isNull(PaymentOrder::getRefundAmount)
                          .or()
                          .apply("refund_amount < payment_amount"))
               .orderByDesc(PaymentOrder::getPaymentTime);
        List<PaymentOrder> rechargeOrders = paymentOrderMapper.selectList(wrapper);
        
        // 智能匹配：优先选择金额足够的充值记录
        PaymentOrder rechargeOrder = null;
        for (PaymentOrder order : rechargeOrders) {
            BigDecimal availableAmount = order.getAmount();
            if (order.getRefundAmount() != null) {
                availableAmount = availableAmount.subtract(order.getRefundAmount());
            }
            // 找到第一个剩余金额>=退款金额的记录
            if (availableAmount.compareTo(amount) >= 0) {
                rechargeOrder = order;
                break;
            }
        }
        
        // 如果没有足够金额的单笔充值，提示需要拆分
        if (rechargeOrder == null && !rechargeOrders.isEmpty()) {
            PaymentOrder firstOrder = rechargeOrders.get(0);
            BigDecimal maxRefund = firstOrder.getAmount();
            if (firstOrder.getRefundAmount() != null) {
                maxRefund = maxRefund.subtract(firstOrder.getRefundAmount());
            }
            log.warn("⚠️ 退款金额{}超过单笔充值可退金额{}，请拆分为多次申请", amount, maxRefund);
            throw new RuntimeException(String.format(
                "退款金额%.2f元超过单笔充值可退金额%.2f元，请分多次申请退款", 
                amount, maxRefund));
        }
        
        if (!enableRealRefund) {
            // 【开发模式】模拟微信退款成功
            log.info("【开发模式】模拟会员卡余额退款到微信成功: userId={}, amount={}", application.getUserId(), amount);
            log.info("💡 注意: 开发模式下不会真正退款到用户微信，正式环境请配置 wx.pay.enableRealRefund=true");
            return;
        }
        
        if (rechargeOrder == null || rechargeOrder.getTransactionId() == null) {
            // ❌ 没有找到微信充值记录，无法原路退回
            // ⚠️ 必须抛出异常，触发事务回滚，防止余额被扣但微信未退款
            log.error("❌ 未找到用户微信充值记录，无法退款: userId={}, amount={}", 
                    application.getUserId(), amount);
            throw new RuntimeException(
                "未找到可用的微信充值记录，无法退款。请确保用户有微信充值记录，或联系管理员线下处理。");
        }
        
        try {
            // 构建微信退款请求
            WxPayRefundRequest refundRequest = new WxPayRefundRequest();
            refundRequest.setTransactionId(rechargeOrder.getTransactionId()); // 微信订单号
            refundRequest.setOutTradeNo(rechargeOrder.getPaymentNo()); // 商户订单号
            refundRequest.setOutRefundNo(refundNo); // 退款单号
            
            // 计算可退金额：原充值金额 - 已退款金额
            BigDecimal alreadyRefunded = rechargeOrder.getRefundAmount() != null 
                ? rechargeOrder.getRefundAmount() : BigDecimal.ZERO;
            BigDecimal availableAmount = rechargeOrder.getAmount().subtract(alreadyRefunded);
            
            // 验证退款金额
            if (amount.compareTo(availableAmount) > 0) {
                log.error("❌ 退款金额{}超过可退金额{}", amount, availableAmount);
                throw new RuntimeException(String.format(
                    "退款金额%.2f元超过该充值记录可退金额%.2f元", amount, availableAmount));
            }
            
            // 金额单位：分
            int totalFee = rechargeOrder.getAmount().multiply(new BigDecimal("100")).intValue();
            int refundFee = amount.multiply(new BigDecimal("100")).intValue();
            
            refundRequest.setTotalFee(totalFee); // 原充值金额
            refundRequest.setRefundFee(refundFee); // 本次退款金额
            
            log.info("💰 充值记录: ID={}, 原充值={}, 已退={}, 可退={}, 本次退={}",
                rechargeOrder.getId(), rechargeOrder.getAmount(), alreadyRefunded, 
                availableAmount, amount);
            refundRequest.setRefundDesc("会员卡余额退款: " + application.getReason());
            
            // 调用微信退款API
            WxPayRefundResult refundResult = wxPayService.refund(refundRequest);
            
            if ("SUCCESS".equals(refundResult.getResultCode())) {
                log.info("✅ 微信退款成功: userId={}, amount={}, refundId={}", 
                        application.getUserId(), amount, refundResult.getRefundId());
                
                // 更新支付记录的退款金额
                BigDecimal currentRefundAmount = rechargeOrder.getRefundAmount() != null 
                    ? rechargeOrder.getRefundAmount() : BigDecimal.ZERO;
                rechargeOrder.setRefundAmount(currentRefundAmount.add(amount));
                rechargeOrder.setRefundTime(DateTimeUtil.now());
                rechargeOrder.setRefundId(refundResult.getRefundId());
                paymentOrderMapper.updateById(rechargeOrder);
                
                log.info("✅ 已更新支付记录退款金额: paymentId={}, totalRefund={}", 
                        rechargeOrder.getId(), rechargeOrder.getRefundAmount());
            } else {
                log.error("❌ 微信退款失败: userId={}, errCode={}, errMsg={}", 
                        application.getUserId(), refundResult.getErrCode(), refundResult.getErrCodeDes());
                throw new RuntimeException("微信退款失败: " + refundResult.getErrCodeDes());
            }
            
        } catch (WxPayException e) {
            log.error("❌ 微信退款异常: userId={}, amount={}, error={}", 
                    application.getUserId(), amount, e.getMessage(), e);
            // ⚠️ 必须重新抛出异常，触发事务回滚
            throw new RuntimeException("微信退款失败: " + e.getErrCodeDes(), e);
        }
    }

    /**
     * 获取退款申请统计
     */
    public Map<String, Object> getRefundStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        // 待审核数量
        QueryWrapper<MemberCardRefundApplication> pendingWrapper = new QueryWrapper<>();
        pendingWrapper.eq("status", 0);
        Long pendingCount = refundApplicationMapper.selectCount(pendingWrapper);
        
        // 已通过数量
        QueryWrapper<MemberCardRefundApplication> approvedWrapper = new QueryWrapper<>();
        approvedWrapper.eq("status", 1);
        Long approvedCount = refundApplicationMapper.selectCount(approvedWrapper);
        
        // 已拒绝数量
        QueryWrapper<MemberCardRefundApplication> rejectedWrapper = new QueryWrapper<>();
        rejectedWrapper.eq("status", 2);
        Long rejectedCount = refundApplicationMapper.selectCount(rejectedWrapper);
        
        // 已退款数量（status=3）
        QueryWrapper<MemberCardRefundApplication> refundedWrapper = new QueryWrapper<>();
        refundedWrapper.eq("status", 3);
        Long refundedCount = refundApplicationMapper.selectCount(refundedWrapper);
        
        // 计算退款总额（已通过和已退款的申请）
        QueryWrapper<MemberCardRefundApplication> amountWrapper = new QueryWrapper<>();
        amountWrapper.in("status", 1, 3);  // 1=已通过, 3=已退款
        List<MemberCardRefundApplication> refundList = refundApplicationMapper.selectList(amountWrapper);
        BigDecimal totalRefundAmount = refundList.stream()
            .map(MemberCardRefundApplication::getAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        result.put("pendingCount", pendingCount);
        result.put("approvedCount", approvedCount);
        result.put("rejectedCount", rejectedCount);
        result.put("refundedCount", refundedCount);
        result.put("totalCount", pendingCount + approvedCount + rejectedCount + refundedCount);
        result.put("totalRefundAmount", totalRefundAmount);
        
        return result;
    }
    
    /**
     * 生成交易流水号
     * 格式：TXN + timestamp + 4位随机数
     */
    private String generateTransactionNo() {
        long timestamp = System.currentTimeMillis();
        String random = String.format("%04d", new Random().nextInt(10000));
        return "TXN" + timestamp + random;
    }
}
