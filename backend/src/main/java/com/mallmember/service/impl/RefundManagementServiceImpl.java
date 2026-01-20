package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.mallmember.dto.AuditRefundDTO;
import com.mallmember.dto.ProcessRefundDTO;
import com.mallmember.entity.MemberCard;
import com.mallmember.entity.Order;
import com.mallmember.entity.OrderItem;
import com.mallmember.entity.Product;
import com.mallmember.entity.Refund;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.mapper.OrderItemMapper;
import com.mallmember.mapper.ProductMapper;
import com.mallmember.mapper.RefundMapper;
import com.mallmember.mapper.PaymentOrderMapper;
import com.mallmember.mapper.GoodPriceMapper;
import com.mallmember.entity.GoodPrice;
import com.mallmember.service.IUserCouponService;
import com.mallmember.service.MemberCardService;
import com.mallmember.service.PointsService;
import com.mallmember.service.RefundManagementService;
import com.mallmember.vo.RefundStatsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import com.mallmember.util.DateTimeUtil;

/**
 * 退款管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundManagementServiceImpl extends ServiceImpl<RefundMapper, Refund> 
        implements RefundManagementService {
    
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final GoodPriceMapper goodPriceMapper;
    private final PaymentOrderMapper paymentOrderMapper;
    private final com.mallmember.mapper.ShopMapper shopMapper;
    private final MemberCardService memberCardService;
    private final WxPayService wxPayService;
    private final IUserCouponService userCouponService;
    private final PointsService pointsService;
    
    @Value("${wx.pay.enableRealRefund:false}")
    private boolean enableRealRefund;
    
    @Override
    public Page<Refund> getRefundList(Integer current, Integer size, String refundNo, 
                                      String orderNo, Integer status, 
                                      String startDate, String endDate) {
        Page<Refund> page = new Page<>(current, size);
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(refundNo)) {
            wrapper.eq(Refund::getRefundNo, refundNo);
        }
        if (StringUtils.hasText(orderNo)) {
            wrapper.eq(Refund::getOrderNo, orderNo);
        }
        if (status != null) {
            wrapper.eq(Refund::getStatus, status);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Refund::getCreateTime, startDate);
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Refund::getCreateTime, endDate);
        }
        
        wrapper.orderByDesc(Refund::getCreateTime);
        Page<Refund> result = page(page, wrapper);
        
        // 填充店铺信息和支付订单号
        for (Refund refund : result.getRecords()) {
            if (refund.getOrderId() != null) {
                Order order = orderMapper.selectById(refund.getOrderId());
                if (order != null && order.getShopId() != null) {
                    refund.setShopId(order.getShopId());
                    // 查询店铺表获取店铺名称和地址（包括已删除的店铺）
                    com.mallmember.entity.Shop shop = shopMapper.selectByIdIncludeDeleted(order.getShopId());
                    if (shop != null) {
                        refund.setShopName(shop.getShopName());
                        refund.setShopAddress(shop.getAddress());
                    }
                }
                
                // ✅ 查询支付订单号（用于微信对账）
                try {
                    LambdaQueryWrapper<com.mallmember.entity.PaymentOrder> paymentWrapper = new LambdaQueryWrapper<>();
                    paymentWrapper.eq(com.mallmember.entity.PaymentOrder::getBusinessId, refund.getOrderId());
                    paymentWrapper.eq(com.mallmember.entity.PaymentOrder::getBusinessType, com.mallmember.entity.PaymentOrder.TYPE_ORDER);
                    paymentWrapper.eq(com.mallmember.entity.PaymentOrder::getPaymentStatus, com.mallmember.entity.PaymentOrder.STATUS_PAID);
                    paymentWrapper.orderByDesc(com.mallmember.entity.PaymentOrder::getPaymentTime);
                    paymentWrapper.last("LIMIT 1");
                    com.mallmember.entity.PaymentOrder paymentOrder = paymentOrderMapper.selectOne(paymentWrapper);
                    if (paymentOrder != null) {
                        refund.setPaymentNo(paymentOrder.getPaymentNo());
                    }
                } catch (Exception e) {
                    log.warn("查询支付订单号失败: orderId={}, error={}", refund.getOrderId(), e.getMessage());
                }
            }
        }
        
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRefund(Long id, AuditRefundDTO dto) {
        Refund refund = getById(id);
        if (refund == null) {
            throw new RuntimeException("退款记录不存在");
        }
        if (refund.getStatus() != 1) {
            throw new RuntimeException("当前状态不允许审核");
        }
        
        // 更新退款申请状态
        refund.setStatus(dto.getStatus());
        refund.setAuditRemark(dto.getAuditRemark());
        refund.setAuditBy("管理员");
        refund.setAuditTime(DateTimeUtil.now());
        
        // 注意：退款方式由 executeRefund 方法根据订单支付方式自动设置，不需要手动指定
        
        updateById(refund);
        
        // 如果审核通过(status=2),则取消订单并立即执行退款
        if (dto.getStatus() == 2) {
            Order order = orderMapper.selectById(refund.getOrderId());
            if (order != null) {
                // 1. ✅ 记录原始状态（退款完成后会更新为6-已退款）
                Integer originalStatus = order.getOrderStatus();
                if (order.getOrderStatus() != 5 && order.getOrderStatus() != 6) {  // 如果订单不是已取消/已退款状态
                    // 暂时不更新订单状态，等退款完成后再更新为6
                    order.setCancelReason("退款审核通过: " + (dto.getAuditRemark() != null ? dto.getAuditRemark() : ""));
                    order.setCancelTime(DateTimeUtil.now());
                    order.setUpdateTime(DateTimeUtil.now());
                }
                // 设置退款状态：2-退款中（审核通过但未完成）
                order.setRefundStatus(2);
                orderMapper.updateById(order);
                
                log.info("✅ 订单已更新退款状态: orderId={}, orderNo={}, 原状态={}, refundStatus=2", 
                    order.getId(), order.getOrderNo(), originalStatus);
                
                // 2. 执行实际退款操作
                executeRefund(refund, order);
                
                // 3. 🎫 退还优惠券（如果订单使用了优惠券）
                if (order.getCouponId() != null) {
                    try {
                        userCouponService.returnCoupon(order.getId());
                        log.info("✅ 优惠券已退还: orderId={}, couponId={}", order.getId(), order.getCouponId());
                    } catch (Exception e) {
                        log.error("❌ 优惠券退还失败: orderId={}, error={}", order.getId(), e.getMessage());
                        // 不影响退款流程，仅记录错误
                    }
                }
                
                // 3.5 💰 扣减积分（退款时扣除支付时返还的积分）
                try {
                    pointsService.deductPointsFromRefund(
                        refund.getUserId(),
                        order.getId(),
                        order.getPayAmount() != null ? order.getPayAmount().doubleValue() : 0.0
                    );
                    log.info("✅ 积分已扣减: orderId={}, userId={}, payAmount={}", 
                            order.getId(), refund.getUserId(), order.getPayAmount());
                } catch (Exception e) {
                    log.error("❌ 积分扣减失败: orderId={}, error={}", order.getId(), e.getMessage());
                    // 积分扣减失败不影响退款流程（降级处理）
                }
                
                // 4. ✅ 恢复库存和减少销量（退款成功后）
                List<OrderItem> orderItems = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
                );
                for (OrderItem item : orderItems) {
                    Product product = productMapper.selectById(item.getProductId());
                    if (product != null) {
                        // 4.1 恢复库存（无论订单原状态如何，库存都在下单时已扣减，退款时需要恢复）
                        int newStock = product.getStock() + item.getQuantity();
                        product.setStock(newStock);
                        
                        // 4.2 减少销量（只有已支付订单才增加过销量，所以只在原状态>=2时减少）
                        if (originalStatus >= 2) {
                            int currentSales = product.getSalesCount() != null ? product.getSalesCount() : 0;
                            int newSalesCount = Math.max(0, currentSales - item.getQuantity());
                            product.setSalesCount(newSalesCount);
                            log.info("✅ 商品销量减少: productId={}, productName={}, quantity={}, 新销量={}", 
                                    product.getId(), product.getName(), item.getQuantity(), newSalesCount);
                        }
                        
                        productMapper.updateById(product);
                        log.info("✅ 商品库存恢复: productId={}, productName={}, quantity={}, 新库存={}", 
                                product.getId(), product.getName(), item.getQuantity(), newStock);
                        
                        // ✅ 同步更新GoodPrice的库存和已售（如果商品参与了喵街好价活动）
                        syncGoodPriceForRefund(item.getProductId(), item.getQuantity(), originalStatus >= 2 ? -item.getQuantity() : 0);
                    }
                }
                
                // 5. 更新退款状态为已完成
                refund.setStatus(4); // 已退款
                refund.setRefundTime(DateTimeUtil.now());
                updateById(refund);
                
                // 6. 更新订单状态和退款状态
                order.setOrderStatus(6);  // ✅ 已退款（区别于5-已取消）
                order.setRefundStatus(4);
                orderMapper.updateById(order);
                
                log.info("退款已完成: refundId={}, orderId={}, amount={}, method={}, orderStatus=6, orderRefundStatus=4", 
                        refund.getId(), order.getId(), refund.getAmount(), refund.getRefundMethod());
            }
        } else if (dto.getStatus() == 3) {
            // 如果审核拒绝，将订单退款状态重置为无（0），订单恢复正常状态
            Order order = orderMapper.selectById(refund.getOrderId());
            if (order != null) {
                // 重置退款状态为无退款（0），而不是设为拒绝状态
                order.setRefundStatus(0);
                orderMapper.updateById(order);
                log.info("退款申请被拒绝，订单已恢复正常状态: refundId={}, orderId={}, orderStatus={}, refundStatus=0", 
                        refund.getId(), order.getId(), order.getOrderStatus());
            }
            log.info("退款申请被拒绝: refundId={}, orderId={}, reason={}", 
                    refund.getId(), refund.getOrderId(), dto.getAuditRemark());
        }
    }
    
    /**
     * 执行实际退款操作
     * 根据订单的原始支付方式决定退款路径：
     * - 会员卡余额支付 → 退回会员卡余额
     * - 微信支付 → 原路退回微信（开发模式下模拟）
     * 
     * @param refund 退款信息
     * @param order 订单信息
     */
    private void executeRefund(Refund refund, Order order) {
        BigDecimal amount = refund.getAmount();
        
        // ✅ 根据订单原始支付方式决定退款路径
        Integer orderPaymentType = order.getPaymentType();
        // paymentType: 1=微信支付, 2=会员卡余额支付
        
        if (orderPaymentType != null && orderPaymentType == 2) {
            // 订单是会员卡余额支付 → 退回会员卡余额
            log.info("💳 会员卡余额支付订单，退款退回会员卡: userId={}, amount={}", refund.getUserId(), amount);
            refund.setRefundMethod(2); // 记录退款方式
            
            try {
                // 检查用户是否有会员卡
                MemberCard memberCard = memberCardService.getCardByUserId(refund.getUserId());
                if (memberCard == null) {
                    // 如果没有会员卡，自动开通
                    log.info("用户暂无会员卡，自动开通: userId={}", refund.getUserId());
                    memberCard = memberCardService.openCard(refund.getUserId());
                }
                
                // 退款到会员卡（交易类型=3退款）
                memberCardService.refund(
                    refund.getUserId(), 
                    amount, 
                    order.getId(), // 订单ID
                    "订单退款：" + refund.getOrderNo() // 备注
                );
                
                log.info("✅ 退款到会员卡成功: userId={}, cardNo={}, amount={}", 
                        refund.getUserId(), memberCard.getCardNo(), amount);
                
            } catch (Exception e) {
                log.error("❌ 退款到会员卡失败: userId={}, amount={}", refund.getUserId(), amount, e);
                throw new RuntimeException("退款到会员卡失败: " + e.getMessage());
            }
            
        } else {
            // 原路退回微信
            log.info("📱 退款原路退回微信: orderId={}, orderNo={}, amount={}", 
                    order.getId(), order.getOrderNo(), amount);
            refund.setRefundMethod(1);
            
            // 🔍 查询支付记录，检查是否有真实的微信交易记录
            LambdaQueryWrapper<com.mallmember.entity.PaymentOrder> payWrapper = new LambdaQueryWrapper<>();
            payWrapper.eq(com.mallmember.entity.PaymentOrder::getBusinessType, "ORDER")
                     .eq(com.mallmember.entity.PaymentOrder::getBusinessId, order.getId())
                     .eq(com.mallmember.entity.PaymentOrder::getPaymentStatus, 1);
            com.mallmember.entity.PaymentOrder paymentOrder = paymentOrderMapper.selectOne(payWrapper);
            
            // 检查是否为MOCK支付或无支付记录
            boolean isMockPayment = paymentOrder == null || 
                                   paymentOrder.getTransactionId() == null ||
                                   paymentOrder.getTransactionId().startsWith("MOCK_");
            
            // 检查是否启用真实微信支付退款
            if (!enableRealRefund || isMockPayment) {
                // 【开发模式 或 MOCK支付】模拟微信退款，只更新状态，不实际调用微信API
                if (isMockPayment) {
                    log.info("【MOCK支付订单】跳过微信退款API调用: orderNo={}, amount={}", order.getOrderNo(), amount);
                    log.info("💡 原因: 订单是模拟支付，没有真实的微信交易记录");
                } else {
                    log.info("【开发模式】模拟微信退款成功: orderNo={}, amount={}", order.getOrderNo(), amount);
                    log.info("💡 注意: 开发模式下微信支付退款仅模拟成功，不会真正退款到用户微信账户");
                    log.info("💡 正式环境请配置 wx.pay.enableRealRefund=true 并配置微信支付证书");
                }
                // 开发模式下不做实际退款操作，仅标记退款成功
                return;
            }
            
            try {
                // 构建微信支付退款请求
                WxPayRefundRequest refundRequest = new WxPayRefundRequest();
                // ⚠️ 关键修复：使用支付单号(payment_no)而不是订单号(order_no)
                refundRequest.setOutTradeNo(paymentOrder.getPaymentNo()); // 支付单号
                refundRequest.setOutRefundNo(refund.getRefundNo()); // 退款单号
                
                // 金额单位：分
                int totalFee = paymentOrder.getAmount().multiply(new BigDecimal("100")).intValue();
                int refundFee = amount.multiply(new BigDecimal("100")).intValue();
                
                refundRequest.setTotalFee(totalFee); // 支付总金额
                refundRequest.setRefundFee(refundFee); // 退款金额
                refundRequest.setRefundDesc("订单退款: " + refund.getReason()); // 退款原因
                refundRequest.setNotifyUrl(""); // 退款结果通知URL（可选）
                
                log.info("🔄 准备调用微信退款API: paymentNo={}, transactionId={}, totalFee={}分, refundFee={}分", 
                        paymentOrder.getPaymentNo(), paymentOrder.getTransactionId(), totalFee, refundFee);
                
                // 调用微信支付退款API
                WxPayRefundResult refundResult = wxPayService.refund(refundRequest);
                
                // 检查退款结果
                if ("SUCCESS".equals(refundResult.getResultCode())) {
                    log.info("✅ 微信支付退款成功: orderNo={}, refundNo={}, transactionId={}, refundId={}", 
                            order.getOrderNo(), 
                            refund.getRefundNo(), 
                            refundResult.getTransactionId(),
                            refundResult.getRefundId());
                } else {
                    log.error("❌ 微信支付退款失败: orderNo={}, errCode={}, errCodeDes={}", 
                            order.getOrderNo(), 
                            refundResult.getErrCode(), 
                            refundResult.getErrCodeDes());
                    throw new RuntimeException("微信支付退款失败: " + refundResult.getErrCodeDes());
                }
                
            } catch (WxPayException e) {
                log.error("❌ 微信支付退款异常: orderNo={}, amount={}, error={}", 
                        order.getOrderNo(), amount, e.getMessage(), e);
                
                // 如果是证书未配置等问题，可以降级为退到余额
                if (e.getMessage().contains("证书") || e.getMessage().contains("certificate")) {
                    log.warn("⚠️ 微信支付退款失败（证书问题），降级为退到余额");
                    // 递归调用，使用退到余额方式
                    refund.setRefundMethod(2);
                    executeRefund(refund, order);
                    return;
                }
                
                throw new RuntimeException("微信支付退款失败: " + e.getErrCodeDes());
            } catch (Exception e) {
                log.error("❌ 微信支付退款异常: orderNo={}, amount={}", order.getOrderNo(), amount, e);
                throw new RuntimeException("微信支付退款失败: " + e.getMessage());
            }
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processRefund(Long id, ProcessRefundDTO dto) {
        Refund refund = getById(id);
        if (refund == null) {
            throw new RuntimeException("退款记录不存在");
        }
        if (refund.getStatus() != 2) {
            throw new RuntimeException("当前状态不允许处理");
        }
        
        // 查询订单
        Order order = orderMapper.selectById(refund.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // ✅ 记录原始订单状态（用于判断是否需要减少销量）
        Integer originalStatus = order.getOrderStatus();
        
        // ✅ 执行实际退款操作
        executeRefund(refund, order);
        
        // ✅ 扣减积分
        if (order.getPayAmount() != null && order.getPayAmount().doubleValue() > 0) {
            try {
                pointsService.deductPointsFromRefund(
                    refund.getUserId(), 
                    order.getId(),
                    order.getPayAmount().doubleValue()
                );
                log.info("✅ 积分已扣减: orderId={}, userId={}", order.getId(), refund.getUserId());
            } catch (Exception e) {
                log.error("❌ 积分扣减失败: orderId={}, error={}", order.getId(), e.getMessage());
            }
        }
        
        // ✅ 恢复库存和减少销量
        List<OrderItem> orderItems = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        for (OrderItem item : orderItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                int newStock = product.getStock() + item.getQuantity();
                product.setStock(newStock);
                
                if (originalStatus >= 2) {
                    int currentSales = product.getSalesCount() != null ? product.getSalesCount() : 0;
                    int newSalesCount = Math.max(0, currentSales - item.getQuantity());
                    product.setSalesCount(newSalesCount);
                }
                
                productMapper.updateById(product);
                syncGoodPriceForRefund(item.getProductId(), item.getQuantity(), originalStatus >= 2 ? -item.getQuantity() : 0);
            }
        }
        
        // ✅ 退还优惠券（使用统一的service方法）
        if (order.getCouponId() != null) {
            try {
                userCouponService.returnCoupon(order.getId());
                log.info("✅ 优惠券已退还: orderId={}, couponId={}", order.getId(), order.getCouponId());
            } catch (Exception e) {
                log.error("❌ 优惠券退还失败: orderId={}, error={}", order.getId(), e.getMessage());
                // 不影响退款流程，仅记录错误
            }
        }
        
        // ✅ 更新退款状态
        refund.setStatus(4);
        // 注意：refundMethod 已由 executeRefund 方法自动设置，无需手动指定
        refund.setRefundTime(DateTimeUtil.now());
        updateById(refund);
        
        // ✅ 更新订单状态
        order.setOrderStatus(6);
        order.setRefundStatus(4);
        orderMapper.updateById(order);
        
        log.info("退款处理完成: refundId={}, orderId={}, amount={}, method={}", 
                id, order.getId(), refund.getAmount(), refund.getRefundMethod());
    }
    
    @Override
    public RefundStatsVO getRefundStatistics() {
        RefundStatsVO vo = new RefundStatsVO();
        vo.setTotalCount((int) count());
        vo.setPendingCount((int) count(new LambdaQueryWrapper<Refund>().eq(Refund::getStatus, 1)));
        // 已同意 = 审核通过(status=2) + 已退款(status=4)，因为只有同意了才能退款
        int agreedCount = (int) count(new LambdaQueryWrapper<Refund>().eq(Refund::getStatus, 2));
        int completedCount = (int) count(new LambdaQueryWrapper<Refund>().eq(Refund::getStatus, 4));
        vo.setAgreedCount(agreedCount + completedCount);
        vo.setRefusedCount((int) count(new LambdaQueryWrapper<Refund>().eq(Refund::getStatus, 3)));
        vo.setCompletedCount(completedCount);
        
        // 计算已同意/已退款的退款总额（只统计实际退款金额）
        BigDecimal totalAmount = list(new LambdaQueryWrapper<Refund>()
            .in(Refund::getStatus, 2, 4)) // 只统计已同意和已退款的金额
            .stream()
            .map(Refund::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalAmount(totalAmount);
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Refund applyRefund(Long userId, Long orderId, BigDecimal amount, String reason, String images) {
        // 验证订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        
        // 退款申请规则：
        // - 待支付(1)：直接取消订单，无需退款
        // - 已支付(2)、已发货(3)：可以申请退款（未收货/未提货）
        // - 已完成(4)：不允许申请退款（已收货/已提货，需要先到店退货）
        // - 已取消(5)：不允许申请退款
        
        if (order.getOrderStatus() == 1) {
            throw new RuntimeException("待支付订单请直接取消，无需申请退款");
        }
        if (order.getOrderStatus() == 4) {
            throw new RuntimeException("订单已完成，如需退款请先到店退货，联系商家处理");
        }
        if (order.getOrderStatus() == 5) {
            throw new RuntimeException("订单已取消，无法申请退款");
        }
        if (order.getOrderStatus() != 2 && order.getOrderStatus() != 3) {
            throw new RuntimeException("当前订单状态不允许申请退款");
        }
        
        // 检查是否已有退款申请
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Refund::getOrderId, orderId)
               .in(Refund::getStatus, 1, 2, 4); // 待审核、已同意、已退款
        Long count = baseMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RuntimeException("该订单已有退款申请，请勿重复申请");
        }
        
        // 创建退款申请
        Refund refund = new Refund();
        refund.setRefundNo("RF" + System.currentTimeMillis());
        refund.setOrderId(orderId);
        refund.setOrderNo(order.getOrderNo());
        refund.setUserId(userId);
        refund.setAmount(amount);
        refund.setReason(reason);
        refund.setImages(images);
        refund.setStatus(1); // 待审核
        refund.setCreateTime(DateTimeUtil.now());
        refund.setUpdateTime(DateTimeUtil.now());
        
        save(refund);
        
        // ✅ 更新订单退款状态为待审核
        order.setRefundStatus(1);
        order.setRefundAmount(amount);
        order.setUpdateTime(DateTimeUtil.now());
        orderMapper.updateById(order);
        
        log.info("用户申请退款: userId={}, orderId={}, amount={}, reason={}, 订单refundStatus已更新为1", 
                userId, orderId, amount, reason);
        
        return refund;
    }
    
    @Override
    public Page<Refund> getUserRefundList(Long userId, Integer current, Integer size, Integer status) {
        Page<Refund> page = new Page<>(current, size);
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Refund::getUserId, userId);
        if (status != null) {
            wrapper.eq(Refund::getStatus, status);
        }
        
        wrapper.orderByDesc(Refund::getCreateTime);
        return page(page, wrapper);
    }
    
    @Override
    public Refund getRefundByOrderNo(String orderNo) {
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Refund::getOrderNo, orderNo)
               .orderByDesc(Refund::getCreateTime)
               .last("LIMIT 1");
        return getOne(wrapper);
    }
    
    @Override
    @Deprecated
    public Refund getRefundByOrderId(Long orderId) {
        log.warn("⚠️ getRefundByOrderId已废弃，可能返回错误数据（ID重复问题），请使用getRefundByOrderNo");
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Refund::getOrderId, orderId)
               .orderByDesc(Refund::getCreateTime)
               .last("LIMIT 1");
        return getOne(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createManualRefund(String orderNo, Long userId, BigDecimal amount, 
                                   String reason, String auditRemark) {
        log.info("管理员手动创建退款: orderNo={}, userId={}, amount={}", 
                orderNo, userId, amount);
        
        // 1. 根据订单号查找订单
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(orderWrapper);
        
        if (order == null) {
            throw new RuntimeException("订单不存在：" + orderNo);
        }
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("订单用户ID不匹配");
        }
        
        // 2. 检查是否已有退款申请
        LambdaQueryWrapper<Refund> refundWrapper = new LambdaQueryWrapper<>();
        refundWrapper.eq(Refund::getOrderId, order.getId())
                    .in(Refund::getStatus, 1, 2, 4); // 待审核、已同意、已退款
        Long existingCount = baseMapper.selectCount(refundWrapper);
        if (existingCount > 0) {
            throw new RuntimeException("该订单已有退款申请，请勿重复创建");
        }
        
        // 3. 创建退款申请
        Refund refund = new Refund();
        refund.setRefundNo("RF" + System.currentTimeMillis());
        refund.setOrderId(order.getId());
        refund.setOrderNo(orderNo);
        refund.setUserId(userId);
        refund.setAmount(amount);
        refund.setReason(reason);
        // 注意：不设置 refundMethod，将由 executeRefund 根据订单支付方式自动设置
        refund.setStatus(2); // 直接设为已同意
        refund.setAuditRemark(auditRemark);
        refund.setAuditTime(DateTimeUtil.now());
        refund.setCreateTime(DateTimeUtil.now());
        refund.setUpdateTime(DateTimeUtil.now());
        
        save(refund);
        
        log.info("退款申请创建成功: refundNo={}", refund.getRefundNo());
        
        // 4. 立即执行退款（会根据订单支付方式自动设置退款方式）
        try {
            // 执行实际退款操作
            executeRefund(refund, order);
            
            // 5. 🎫 退还优惠券（如果订单使用了优惠券）
            if (order.getCouponId() != null) {
                try {
                    userCouponService.returnCoupon(order.getId());
                    log.info("✅ 优惠券已退还: orderId={}, couponId={}", order.getId(), order.getCouponId());
                } catch (Exception e) {
                    log.error("❌ 优惠券退还失败: orderId={}, error={}", order.getId(), e.getMessage());
                    // 不影响退款流程，仅记录错误
                }
            }
            
            // 5.5 💰 扣减积分（退款时扣除支付时返还的积分）
            try {
                pointsService.deductPointsFromRefund(
                    userId,
                    order.getId(),
                    order.getPayAmount() != null ? order.getPayAmount().doubleValue() : 0.0
                );
                log.info("✅ 积分已扣减: orderId={}, userId={}, payAmount={}", 
                        order.getId(), userId, order.getPayAmount());
            } catch (Exception e) {
                log.error("❌ 积分扣减失败: orderId={}, error={}", order.getId(), e.getMessage());
                // 积分扣减失败不影响退款流程（降级处理）
            }
            
            // 6. ✅ 恢复库存和减少销量（手动退款）
            Integer originalStatus = order.getOrderStatus();
            List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
            );
            for (OrderItem item : orderItems) {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null) {
                    // 6.1 恢复库存（无论订单原状态如何，库存都在下单时已扣减，退款时需要恢复）
                    int newStock = product.getStock() + item.getQuantity();
                    product.setStock(newStock);
                    
                    // 6.2 减少销量（只有已支付订单才增加过销量，所以只在原状态>=2时减少）
                    if (originalStatus >= 2) {
                        int currentSales = product.getSalesCount() != null ? product.getSalesCount() : 0;
                        int newSalesCount = Math.max(0, currentSales - item.getQuantity());
                        product.setSalesCount(newSalesCount);
                        log.info("✅ 商品销量减少: productId={}, productName={}, quantity={}, 新销量={}", 
                                product.getId(), product.getName(), item.getQuantity(), newSalesCount);
                    }
                    
                    productMapper.updateById(product);
                    log.info("✅ 商品库存恢复: productId={}, productName={}, quantity={}, 新库存={}", 
                            product.getId(), product.getName(), item.getQuantity(), newStock);
                }
            }
            
            // 7. 更新退款状态为已完成
            refund.setStatus(4); // 已退款
            refund.setRefundTime(DateTimeUtil.now());
            updateById(refund);
            
            // 8. ✅ 更新订单状态为已退款
            if (order.getOrderStatus() != 6) {  // 如果订单不是已退款状态
                order.setOrderStatus(6); // ✅ 已退款（区别于5-已取消）
                order.setCancelReason("管理员手动退款: " + reason);
                order.setCancelTime(DateTimeUtil.now());
                order.setUpdateTime(DateTimeUtil.now());
                orderMapper.updateById(order);
                log.info("✅ 订单已取消: orderId={}, 原状态={}", order.getId(), originalStatus);
            } else {
                log.info("订单已是取消状态，无需更新: orderId={}", order.getId());
            }
            
            log.info("✅ 手动退款完成: refundNo={}, amount={}, method={}", 
                    refund.getRefundNo(), amount, refund.getRefundMethod());
                    
        } catch (Exception e) {
            log.error("❌ 退款执行失败: refundNo={}", refund.getRefundNo(), e);
            // 更新退款状态为失败
            refund.setStatus(3); // 已拒绝（表示失败）
            refund.setAuditRemark("退款执行失败: " + e.getMessage());
            updateById(refund);
            throw new RuntimeException("退款执行失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteRefunds(java.util.List<Long> ids) {
        log.info("批量物理删除退款记录，退款ID列表: {}", ids);
        
        if (ids == null || ids.isEmpty()) {
            log.warn("退款ID列表为空，跳过删除");
            return;
        }
        
        for (Long refundId : ids) {
            Refund refund = getById(refundId);
            if (refund == null) {
                log.warn("退款记录不存在，跳过删除: refundId={}", refundId);
                continue;
            }
            
            // 物理删除退款记录
            removeById(refundId);
            log.info("退款记录物理删除成功: refundId={}, refundNo={}", refundId, refund.getRefundNo());
        }
        
        log.info("批量物理删除退款记录完成，成功删除{}条记录", ids.size());
    }
    
    /**
     * 同步更新喵街好价的库存和已售数量（退款时调用）
     * @param productId 商品ID
     * @param stockDelta 库存变化量（正数表示恢复）
     * @param soldDelta 已售变化量（负数表示减少）
     */
    private void syncGoodPriceForRefund(Long productId, int stockDelta, int soldDelta) {
        if (productId == null) {
            return;
        }
        
        // 查询该商品关联的喵街好价记录（上架状态的）
        LambdaQueryWrapper<GoodPrice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodPrice::getProductId, productId)
               .eq(GoodPrice::getStatus, 1);
        
        List<GoodPrice> goodPriceList = goodPriceMapper.selectList(wrapper);
        
        for (GoodPrice goodPrice : goodPriceList) {
            boolean updated = false;
            
            // 更新库存
            if (stockDelta != 0) {
                int currentStock = goodPrice.getStock() != null ? goodPrice.getStock() : 0;
                int newStock = Math.max(0, currentStock + stockDelta);
                goodPrice.setStock(newStock);
                updated = true;
                log.info("✅ 喵街好价库存恢复(退款): goodPriceId={}, productId={}, stockDelta={}, 新库存={}", 
                        goodPrice.getId(), productId, stockDelta, newStock);
            }
            
            // 更新已售
            if (soldDelta != 0) {
                int currentSold = goodPrice.getTotalSold() != null ? goodPrice.getTotalSold() : 0;
                int newSold = Math.max(0, currentSold + soldDelta);
                goodPrice.setTotalSold(newSold);
                updated = true;
                log.info("✅ 喵街好价已售减少(退款): goodPriceId={}, productId={}, soldDelta={}, 新已售={}", 
                        goodPrice.getId(), productId, soldDelta, newSold);
            }
            
            if (updated) {
                goodPriceMapper.updateById(goodPrice);
            }
        }
    }
}
