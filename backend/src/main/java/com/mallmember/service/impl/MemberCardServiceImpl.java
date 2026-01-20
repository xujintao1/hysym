package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.MemberCardTransaction;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.MemberCardMapper;
import com.mallmember.mapper.MemberCardTransactionMapper;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.service.MemberCardService;
import com.mallmember.service.PointsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import com.mallmember.util.DateTimeUtil;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 会员卡服务实现类
 */
@Slf4j
@Service
public class MemberCardServiceImpl implements MemberCardService {

    @Autowired
    private MemberCardMapper memberCardMapper;

    @Autowired
    private MemberCardTransactionMapper transactionMapper;

    @Autowired
    private MemberUserMapper memberUserMapper;

    @Autowired
    private PointsService pointsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberCard openCard(Long userId) {
        log.info("用户{}开通会员卡", userId);
        
        // 检查是否已存在会员卡（包括所有状态）
        MemberCard existCard = memberCardMapper.selectByUserIdAllStatus(userId);
        if (existCard != null) {
            // 如果会员卡状态为已注销（status=0），则重新激活
            if (existCard.getStatus() == 0) {
                log.info("用户{}的会员卡已注销，重新激活，卡号：{}", userId, existCard.getCardNo());
                existCard.setStatus(1); // 重新激活
                existCard.setBalance(BigDecimal.ZERO); // 余额清零
                existCard.setTotalRecharge(BigDecimal.ZERO); // 总充值清零
                existCard.setTotalConsumption(BigDecimal.ZERO); // 总消费清零
                existCard.setOpenedAt(DateTimeUtil.now()); // 更新开卡时间
                memberCardMapper.updateById(existCard);
                
                // 更新用户表
                MemberUser user = memberUserMapper.selectById(userId);
                if (user != null) {
                    user.setHasCard(1);
                    user.setCardNo(existCard.getCardNo());
                    memberUserMapper.updateById(user);
                }
                
                log.info("用户{}会员卡重新激活成功，卡号：{}", userId, existCard.getCardNo());
                return existCard;
            } else {
                // 状态为正常或其他，说明已开通
                throw new RuntimeException("该用户已开通会员卡");
            }
        }

        // 生成唯一卡号
        String cardNo = generateCardNo();
        
        // 创建会员卡
        MemberCard card = new MemberCard();
        card.setUserId(userId);
        card.setCardNo(cardNo);
        card.setCardType(1); // 电子卡
        card.setStatus(1);   // 正常
        card.setBalance(BigDecimal.ZERO);
        card.setTotalRecharge(BigDecimal.ZERO);
        card.setTotalConsumption(BigDecimal.ZERO);
        card.setOpenedAt(DateTimeUtil.now());
        
        memberCardMapper.insert(card);
        
        // 更新用户表
        MemberUser user = memberUserMapper.selectById(userId);
        if (user != null) {
            user.setHasCard(1);
            user.setCardNo(cardNo);
            memberUserMapper.updateById(user);
        }
        
        log.info("用户{}开卡成功，卡号：{}", userId, cardNo);
        
        // 发放开卡积分（从积分规则表动态获取）
        try {
            List<com.mallmember.entity.PointsRule> rules = pointsService.getPointsRulesByType("OPEN_CARD");
            if (!rules.isEmpty()) {
                com.mallmember.entity.PointsRule rule = rules.get(0);
                if (rule.getStatus() != null && rule.getStatus() == 1) {
                    int points = rule.getPoints() != null ? rule.getPoints() : 20;
                    pointsService.addPoints(userId, points, "OPEN_CARD", "开通会员卡赠送积分", null);
                    log.info("开卡积分发放成功: userId={}, points={}", userId, points);
                }
            } else {
                log.info("未配置开卡积分规则，跳过积分发放: userId={}", userId);
            }
        } catch (Exception e) {
            log.error("开卡积分发放失败: userId={}, error={}", userId, e.getMessage());
        }
        
        return card;
    }

    @Override
    public MemberCard getCardByUserId(Long userId) {
        return memberCardMapper.selectByUserId(userId);
    }

    @Override
    public boolean hasCard(Long userId) {
        MemberCard card = memberCardMapper.selectByUserId(userId);
        return card != null && card.getStatus() == 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recharge(Long userId, BigDecimal amount, String transactionNo, String remark) {
        log.info("用户{}充值，金额：{}", userId, amount);
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        
        // 查询会员卡
        MemberCard card = getCardByUserId(userId);
        if (card == null) {
            throw new RuntimeException("用户未开通会员卡");
        }
        if (card.getStatus() != 1) {
            throw new RuntimeException("会员卡状态异常");
        }
        
        BigDecimal balanceBefore = card.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);
        
        // 更新会员卡余额
        card.setBalance(balanceAfter);
        card.setTotalRecharge(card.getTotalRecharge().add(amount));
        memberCardMapper.updateById(card);
        
        // 记录交易
        MemberCardTransaction transaction = new MemberCardTransaction();
        transaction.setCardId(card.getId());
        transaction.setUserId(userId);
        transaction.setTransactionNo(transactionNo != null ? transactionNo : generateTransactionNo());
        transaction.setTransactionType(1); // 充值
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setPaymentMethod("WECHAT");
        transaction.setRemark(remark != null ? remark : "微信支付充值");
        
        transactionMapper.insert(transaction);
        
        log.info("用户{}充值成功，充值前余额：{}，充值后余额：{}", userId, balanceBefore, balanceAfter);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String consume(Long userId, BigDecimal amount, Long orderId, String remark) {
        log.info("用户{}消费，金额：{}，订单ID：{}", userId, amount, orderId);
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("消费金额必须大于0");
        }
        
        // 查询会员卡
        MemberCard card = getCardByUserId(userId);
        if (card == null) {
            throw new RuntimeException("用户未开通会员卡");
        }
        if (card.getStatus() != 1) {
            throw new RuntimeException("会员卡状态异常");
        }
        
        BigDecimal balanceBefore = card.getBalance();
        if (balanceBefore.compareTo(amount) < 0) {
            throw new RuntimeException("会员卡余额不足");
        }
        
        BigDecimal balanceAfter = balanceBefore.subtract(amount);
        
        // 更新会员卡余额和累计消费
        card.setBalance(balanceAfter);
        // ✅ 修复：消费金额应该累加，处理null值
        BigDecimal currentConsumption = card.getTotalConsumption() != null ? card.getTotalConsumption() : BigDecimal.ZERO;
        card.setTotalConsumption(currentConsumption.add(amount.abs()));
        memberCardMapper.updateById(card);
        
        // 记录交易
        String transactionNo = generateTransactionNo();
        MemberCardTransaction transaction = new MemberCardTransaction();
        transaction.setCardId(card.getId());
        transaction.setUserId(userId);
        transaction.setTransactionNo(transactionNo);
        transaction.setTransactionType(2); // 消费
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setOrderId(orderId);
        transaction.setPaymentMethod("CARD");
        transaction.setRemark(remark != null ? remark : "订单支付");
        
        transactionMapper.insert(transaction);
        
        log.info("用户{}消费成功，消费前余额：{}，消费后余额：{}", userId, balanceBefore, balanceAfter);
        return transactionNo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(Long userId, BigDecimal amount, Long orderId, String remark) {
        log.info("用户{}退款，金额：{}，订单ID：{}", userId, amount, orderId);
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("退款金额必须大于0");
        }
        
        // 查询会员卡
        MemberCard card = getCardByUserId(userId);
        if (card == null) {
            throw new RuntimeException("用户未开通会员卡");
        }
        
        BigDecimal balanceBefore = card.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);
        
        // 更新会员卡余额和累计消费
        card.setBalance(balanceAfter);
        // ✅ 修复：退款时减少累计消费，处理null值，确保不为负数
        BigDecimal currentConsumption = card.getTotalConsumption() != null ? card.getTotalConsumption() : BigDecimal.ZERO;
        BigDecimal newConsumption = currentConsumption.subtract(amount);
        if (newConsumption.compareTo(BigDecimal.ZERO) < 0) {
            newConsumption = BigDecimal.ZERO;
        }
        card.setTotalConsumption(newConsumption);
        memberCardMapper.updateById(card);
        
        // 记录交易
        MemberCardTransaction transaction = new MemberCardTransaction();
        transaction.setCardId(card.getId());
        transaction.setUserId(userId);
        transaction.setTransactionNo(generateTransactionNo());
        transaction.setTransactionType(3); // 退款
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setOrderId(orderId);
        transaction.setPaymentMethod("CARD");
        transaction.setRemark(remark != null ? remark : "订单退款");
        
        transactionMapper.insert(transaction);
        
        log.info("用户{}退款成功，退款前余额：{}，退款后余额：{}", userId, balanceBefore, balanceAfter);
    }

    @Override
    public BigDecimal getBalance(Long userId) {
        MemberCard card = getCardByUserId(userId);
        if (card == null) {
            return BigDecimal.ZERO;
        }
        return card.getBalance();
    }

    @Override
    public Page<MemberCardTransaction> getTransactions(Long userId, Integer page, Integer size, Integer transactionType) {
        Page<MemberCardTransaction> pageParam = new Page<>(page, size);
        return transactionMapper.selectPageByUserId(pageParam, userId, transactionType);
    }

    @Override
    public List<MemberCardTransaction> getRecentTransactions(Long userId, Integer limit) {
        return transactionMapper.selectRecentByUserId(userId, limit);
    }

    @Override
    public boolean checkBalance(Long userId, BigDecimal amount) {
        BigDecimal balance = getBalance(userId);
        return balance.compareTo(amount) >= 0;
    }

    @Override
    public Map<String, Object> getStatistics(Long userId) {
        MemberCard card = getCardByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        
        if (card == null) {
            result.put("hasCard", false);
            result.put("balance", BigDecimal.ZERO);
            result.put("totalRecharge", BigDecimal.ZERO);
            result.put("totalConsumption", BigDecimal.ZERO);
        } else {
            result.put("hasCard", true);
            result.put("cardNo", card.getCardNo());
            result.put("balance", card.getBalance());
            result.put("totalRecharge", card.getTotalRecharge());
            result.put("totalConsumption", card.getTotalConsumption());
            result.put("openedAt", card.getOpenedAt());
        }
        
        return result;
    }

    /**
     * 生成唯一卡号
     * 格式：MC + yyyyMMddHHmmss + 4位随机数
     */
    private String generateCardNo() {
        String dateTime = DateTimeUtil.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "MC" + dateTime + random;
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
    
    /**
     * 管理端：查询所有交易记录（分页）
     */
    @Override
    public Page<MemberCardTransaction> getAdminTransactions(int page, int size, Long shopId, Long userId, String cardNo,
            Integer transactionType, String paymentMethod, String remarkKeyword, String startTime, String endTime) {
        Page<MemberCardTransaction> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
        
        // 店铺筛选
        if (shopId != null) {
            wrapper.eq(MemberCardTransaction::getShopId, shopId);
        }
        
        if (userId != null) {
            wrapper.eq(MemberCardTransaction::getUserId, userId);
        }
        
        // 按会员卡号查询：先查卡ID，再按卡ID筛选
        if (cardNo != null && !cardNo.isEmpty()) {
            LambdaQueryWrapper<MemberCard> cardWrapper = new LambdaQueryWrapper<>();
            cardWrapper.like(MemberCard::getCardNo, cardNo);
            List<MemberCard> cards = memberCardMapper.selectList(cardWrapper);
            if (!cards.isEmpty()) {
                List<Long> cardIds = cards.stream().map(MemberCard::getId).collect(java.util.stream.Collectors.toList());
                wrapper.in(MemberCardTransaction::getCardId, cardIds);
            } else {
                // 没有匹配的卡号，返回空结果
                wrapper.eq(MemberCardTransaction::getId, -1);
            }
        }
        
        if (transactionType != null) {
            wrapper.eq(MemberCardTransaction::getTransactionType, transactionType);
        }
        
        if (paymentMethod != null && !paymentMethod.isEmpty()) {
            wrapper.eq(MemberCardTransaction::getPaymentMethod, paymentMethod);
        }
        
        // 支持备注关键词筛选（用于区分收银台交易和订单支付）
        if (remarkKeyword != null && !remarkKeyword.isEmpty()) {
            wrapper.like(MemberCardTransaction::getRemark, remarkKeyword);
        }
        
        // 时间范围筛选
        if (startTime != null && !startTime.isEmpty()) {
            try {
                java.time.LocalDateTime start = java.time.LocalDateTime.parse(startTime, 
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                wrapper.ge(MemberCardTransaction::getCreatedAt, start);
            } catch (Exception e) {
                log.warn("解析开始时间失败: {}", startTime);
            }
        }
        
        if (endTime != null && !endTime.isEmpty()) {
            try {
                java.time.LocalDateTime end = java.time.LocalDateTime.parse(endTime, 
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                wrapper.le(MemberCardTransaction::getCreatedAt, end);
            } catch (Exception e) {
                log.warn("解析结束时间失败: {}", endTime);
            }
        }
        
        wrapper.orderByDesc(MemberCardTransaction::getCreatedAt);
        
        return transactionMapper.selectPage(pageParam, wrapper);
    }
    
    /**
     * 管理端：查询所有充值记录（分页）
     * 充值记录即 transactionType = 1 的交易记录
     */
    @Override
    public Page<MemberCardTransaction> getAdminRechargeRecords(int page, int size, Long userId, Integer status) {
        Page<MemberCardTransaction> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询充值类型的记录（transactionType = 1）
        wrapper.eq(MemberCardTransaction::getTransactionType, 1);
        
        if (userId != null) {
            wrapper.eq(MemberCardTransaction::getUserId, userId);
        }
        
        // 注意：MemberCardTransaction表可能没有status字段
        // 如果有status字段，取消下面的注释
        // if (status != null) {
        //     wrapper.eq(MemberCardTransaction::getStatus, status);
        // }
        
        wrapper.orderByDesc(MemberCardTransaction::getCreatedAt);
        
        return transactionMapper.selectPage(pageParam, wrapper);
    }
    
    /**
     * 管理端：平台充值（赠送余额）
     * 用于中奖奖励、活动奖励等场景
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String platformRecharge(Long userId, BigDecimal amount, String type, String remark, Long operatorId) {
        log.info("平台充值: userId={}, amount={}, type={}, remark={}, operatorId={}", 
                userId, amount, type, remark, operatorId);
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        
        // 查询或自动开通会员卡
        MemberCard card = getCardByUserId(userId);
        if (card == null) {
            log.info("用户{}尚未开通会员卡，自动开通", userId);
            card = openCard(userId);
        }
        if (card.getStatus() != 1) {
            throw new RuntimeException("会员卡状态异常，无法充值");
        }
        
        BigDecimal balanceBefore = card.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);
        
        // 更新会员卡余额
        card.setBalance(balanceAfter);
        card.setTotalRecharge(card.getTotalRecharge().add(amount));
        memberCardMapper.updateById(card);
        
        // 记录交易
        String transactionNo = "PLT" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
        MemberCardTransaction transaction = new MemberCardTransaction();
        transaction.setCardId(card.getId());
        transaction.setUserId(userId);
        transaction.setTransactionNo(transactionNo);
        transaction.setTransactionType(1); // 充值
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setPaymentMethod("PLATFORM"); // 平台赠送
        transaction.setRemark("[" + getTypeLabel(type) + "] " + (remark != null ? remark : "平台充值"));
        
        transactionMapper.insert(transaction);
        
        log.info("✅ 平台充值成功: userId={}, amount={}, transactionNo={}", userId, amount, transactionNo);
        return transactionNo;
    }
    
    /**
     * 管理端：批量平台充值
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchPlatformRecharge(List<Long> userIds, BigDecimal amount, String type, String remark, Long operatorId) {
        log.info("批量平台充值: userCount={}, amount={}, type={}, operatorId={}", 
                userIds.size(), amount, type, operatorId);
        
        if (userIds == null || userIds.isEmpty()) {
            throw new RuntimeException("用户列表不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        
        int successCount = 0;
        StringBuilder failedUsers = new StringBuilder();
        
        for (Long userId : userIds) {
            try {
                platformRecharge(userId, amount, type, remark, operatorId);
                successCount++;
            } catch (Exception e) {
                log.error("批量充值失败 - userId={}, error={}", userId, e.getMessage());
                if (failedUsers.length() > 0) {
                    failedUsers.append(", ");
                }
                failedUsers.append(userId);
            }
        }
        
        log.info("✅ 批量充值完成: 成功{}人, 失败{}人", successCount, userIds.size() - successCount);
        if (failedUsers.length() > 0) {
            log.warn("充值失败的用户ID: {}", failedUsers);
        }
        
        return successCount;
    }
    
    /**
     * 获取充值类型标签
     */
    private String getTypeLabel(String type) {
        if (type == null) return "平台充值";
        switch (type.toUpperCase()) {
            case "LOTTERY": return "抽奖奖励";
            case "ACTIVITY": return "活动奖励";
            case "COMPENSATION": return "客服补偿";
            case "OTHER": return "其他";
            default: return "平台充值";
        }
    }
    
    /**
     * 重新计算所有会员卡的累计充值和累计消费
     * 从交易记录中重新统计，修复历史数据问题
     * 累计消费会剔除已退款的订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> recalculateAllStatistics() {
        log.info("开始重新计算所有会员卡的累计统计...");
        
        List<MemberCard> allCards = memberCardMapper.selectList(null);
        int successCount = 0;
        int errorCount = 0;
        
        for (MemberCard card : allCards) {
            try {
                // 查询该会员卡的所有交易记录
                LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(MemberCardTransaction::getCardId, card.getId());
                List<MemberCardTransaction> transactions = transactionMapper.selectList(wrapper);
                
                BigDecimal totalRecharge = BigDecimal.ZERO;
                BigDecimal totalConsumption = BigDecimal.ZERO;
                
                // 收集所有已退款的订单号
                java.util.Set<String> refundedOrderIds = new java.util.HashSet<>();
                for (MemberCardTransaction tx : transactions) {
                    if (tx.getTransactionType() == 3) { // 退款记录
                        String remark = tx.getRemark();
                        if (remark != null) {
                            // 从备注中提取订单号 (格式: "订单退款：ORDxxxx" 或 "订单退款:ORDxxxx")
                            String orderId = extractOrderId(remark);
                            if (orderId != null) {
                                refundedOrderIds.add(orderId);
                            }
                        }
                    }
                }
                
                for (MemberCardTransaction tx : transactions) {
                    BigDecimal amount = tx.getAmount() != null ? tx.getAmount().abs() : BigDecimal.ZERO;
                    
                    if (tx.getTransactionType() == 1) {
                        // 充值：累加（不包括退款类型的充值，即会员卡余额退款）
                        totalRecharge = totalRecharge.add(amount);
                    } else if (tx.getTransactionType() == 2) {
                        // 消费：检查是否已退款
                        String remark = tx.getRemark();
                        String orderId = remark != null ? extractOrderId(remark) : null;
                        
                        // 如果该订单已退款，则不计入累计消费
                        if (orderId != null && refundedOrderIds.contains(orderId)) {
                            log.debug("订单 {} 已退款，消费金额 {} 不计入累计消费", orderId, amount);
                            continue;
                        }
                        
                        totalConsumption = totalConsumption.add(amount);
                    }
                }
                
                // 更新会员卡统计
                card.setTotalRecharge(totalRecharge);
                card.setTotalConsumption(totalConsumption);
                memberCardMapper.updateById(card);
                
                successCount++;
                log.debug("会员卡 {} 重新计算完成: 累计充值={}, 累计消费={}", 
                    card.getCardNo(), totalRecharge, totalConsumption);
                    
            } catch (Exception e) {
                errorCount++;
                log.error("会员卡 {} 重新计算失败: {}", card.getCardNo(), e.getMessage());
            }
        }
        
        log.info("✅ 重新计算完成: 成功{}张, 失败{}张", successCount, errorCount);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", allCards.size());
        result.put("success", successCount);
        result.put("error", errorCount);
        return result;
    }
    
    /**
     * 从备注中提取订单号
     * 支持格式: "订单支付: ORDxxxx", "订单退款：ORDxxxx", "订单退款:ORDxxxx"
     */
    private String extractOrderId(String remark) {
        if (remark == null) return null;
        
        // 使用正则匹配订单号 (ORD开头的数字串)
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("ORD\\d+");
        java.util.regex.Matcher matcher = pattern.matcher(remark);
        
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }
}
