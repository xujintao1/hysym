package com.mallmember.service.impl;

import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyResult;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyResult;
import com.github.binarywang.wxpay.bean.order.WxPayMpOrderResult;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import com.mallmember.service.WxPaymentService;
import com.mallmember.service.PointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 微信支付服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxPaymentServiceImpl implements WxPaymentService {

    private final WxPayService wxPayService;
    private final PaymentOrderMapper paymentOrderMapper;
    private final MemberCardMapper memberCardMapper;
    private final MemberCardTransactionMapper transactionMapper;
    private final OrderMapper orderMapper;
    private final UserCouponMapper userCouponMapper;
    private final PointsService pointsService;
    private final ProductMapper productMapper;
    private final OrderItemMapper orderItemMapper;
    private final GoodPriceMapper goodPriceMapper;
    private final WxShippingServiceImpl wxShippingService;

    @Value("${wx.pay.notifyUrl}")
    private String notifyUrl;

    @Value("${wx.pay.refundNotifyUrl:}")
    private String refundNotifyUrl;
    
    @Value("${wx.pay.enableRealPayment:true}")
    private boolean enableRealPayment;

    /**
     * 生成支付订单号
     */
    private String generatePaymentNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "PAY" + timestamp + uuid;
    }

    @Override
    @Transactional
    public Map<String, String> createRechargeOrder(Long userId, Long memberCardId, BigDecimal amount, String openid) {
        log.info("创建会员卡充值订单: userId={}, memberCardId={}, amount={}", userId, memberCardId, amount);

        // 1. 创建支付订单记录
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPaymentNo(generatePaymentNo());
        paymentOrder.setUserId(userId);
        paymentOrder.setBusinessType(PaymentOrder.TYPE_RECHARGE);
        paymentOrder.setBusinessId(memberCardId);
        paymentOrder.setAmount(amount);
        paymentOrder.setPaymentType(PaymentOrder.PAY_TYPE_WECHAT);
        paymentOrder.setPaymentStatus(PaymentOrder.STATUS_PENDING);
        paymentOrder.setDescription("会员卡充值 ¥" + amount);
        paymentOrder.setOpenid(openid);
        paymentOrderMapper.insert(paymentOrder);

        // 2. 根据配置决定是否调用真实微信支付
        if (!enableRealPayment) {
            // 【开发模式】模拟微信支付
            log.info("【开发模式】模拟微信支付，自动完成充值");
            paymentOrder.setPaymentStatus(PaymentOrder.STATUS_PAID);
            paymentOrder.setPaymentTime(LocalDateTime.now());
            paymentOrder.setTransactionId("MOCK_" + System.currentTimeMillis());
            paymentOrder.setRemark("开发模式-模拟支付");
            paymentOrderMapper.updateById(paymentOrder);
            handleRechargeSuccess(paymentOrder);
            
            Map<String, String> result = new HashMap<>();
            result.put("paymentNo", paymentOrder.getPaymentNo());
            result.put("status", "success");
            result.put("message", "充值成功（开发模式）");
            log.info("【开发模式】充值完成: paymentNo={}, amount={}", paymentOrder.getPaymentNo(), amount);
            return result;
        }
        
        // 3. 【生产环境】调用真实微信支付API
        try {
            log.info("调用微信支付API创建充值订单: paymentNo={}", paymentOrder.getPaymentNo());
            log.info("⭐ 使用的回调地址: notifyUrl={}", notifyUrl);
            
            WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
            request.setBody("会员卡充值");
            request.setOutTradeNo(paymentOrder.getPaymentNo());
            request.setTotalFee(amount.multiply(new BigDecimal("100")).intValue()); // 单位：分
            request.setSpbillCreateIp("127.0.0.1");
            request.setNotifyUrl(notifyUrl);
            request.setTradeType("JSAPI");
            request.setOpenid(openid);
            
            // 调用微信统一下单接口（小程序支付）
            WxPayMpOrderResult orderResult = wxPayService.createOrder(request);
            
            // 直接使用SDK返回的小程序支付参数
            Map<String, String> result = new HashMap<>();
            result.put("paymentNo", paymentOrder.getPaymentNo());
            result.put("timeStamp", orderResult.getTimeStamp());
            result.put("nonceStr", orderResult.getNonceStr());
            result.put("package", orderResult.getPackageValue());
            result.put("signType", orderResult.getSignType());
            result.put("paySign", orderResult.getPaySign());
            
            log.info("微信支付预下单成功: paymentNo={}, package={}", 
                    paymentOrder.getPaymentNo(), orderResult.getPackageValue());
            return result;
            
        } catch (WxPayException e) {
            log.error("微信支付API调用失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建支付订单失败: " + e.getReturnMsg());
        }
    }

    @Override
    @Transactional
    public Map<String, String> createOrderPayment(Long userId, Long orderId, String orderNo, BigDecimal amount, String openid) {
        log.info("创建订单支付: userId={}, orderId={}, orderNo={}, amount={}", userId, orderId, orderNo, amount);

        // 1. 检查订单状态
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getPayStatus() != null && order.getPayStatus() != 0) { // 0-未支付
            throw new RuntimeException("订单状态不正确");
        }

        // 2. 创建支付订单记录
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPaymentNo(generatePaymentNo());
        paymentOrder.setUserId(userId);
        paymentOrder.setBusinessType(PaymentOrder.TYPE_ORDER);
        paymentOrder.setBusinessId(orderId);
        paymentOrder.setBusinessNo(orderNo);
        paymentOrder.setAmount(amount);
        paymentOrder.setPaymentType(PaymentOrder.PAY_TYPE_WECHAT);
        paymentOrder.setPaymentStatus(PaymentOrder.STATUS_PENDING);
        paymentOrder.setDescription("商品订单 " + orderNo);
        paymentOrder.setOpenid(openid);
        paymentOrderMapper.insert(paymentOrder);

        // 3. 根据配置决定是否调用真实微信支付
        if (!enableRealPayment) {
            // 【开发模式】模拟微信支付
            log.info("【开发模式】模拟微信支付，自动完成订单支付");
            paymentOrder.setPaymentStatus(PaymentOrder.STATUS_PAID);
            paymentOrder.setPaymentTime(LocalDateTime.now());
            paymentOrder.setTransactionId("MOCK_" + System.currentTimeMillis());
            paymentOrder.setRemark("开发模式-模拟支付");
            paymentOrderMapper.updateById(paymentOrder);
            handleOrderPaySuccess(paymentOrder);
            
            Map<String, String> result = new HashMap<>();
            result.put("paymentNo", paymentOrder.getPaymentNo());
            result.put("status", "success");
            result.put("message", "支付成功（开发模式）");
            log.info("【开发模式】订单支付完成: paymentNo={}, orderId={}", paymentOrder.getPaymentNo(), orderId);
            return result;
        }
        
        // 4. 【生产环境】调用真实微信支付API
        try {
            log.info("调用微信支付API创建订单支付: paymentNo={}, orderNo={}", paymentOrder.getPaymentNo(), orderNo);
            
            WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
            request.setBody("商品订单-" + orderNo);
            request.setOutTradeNo(paymentOrder.getPaymentNo());
            request.setTotalFee(amount.multiply(new BigDecimal("100")).intValue()); // 单位：分
            request.setSpbillCreateIp("127.0.0.1");
            request.setNotifyUrl(notifyUrl);
            request.setTradeType("JSAPI");
            request.setOpenid(openid);
            
            // 调用微信统一下单接口（小程序支付）
            WxPayMpOrderResult orderResult = wxPayService.createOrder(request);
            
            // 直接使用SDK返回的小程序支付参数
            Map<String, String> result = new HashMap<>();
            result.put("paymentNo", paymentOrder.getPaymentNo());
            result.put("timeStamp", orderResult.getTimeStamp());
            result.put("nonceStr", orderResult.getNonceStr());
            result.put("package", orderResult.getPackageValue());
            result.put("signType", orderResult.getSignType());
            result.put("paySign", orderResult.getPaySign());
            
            log.info("微信支付预下单成功: paymentNo={}, orderId={}, package={}", 
                    paymentOrder.getPaymentNo(), orderId, orderResult.getPackageValue());
            return result;
            
        } catch (WxPayException e) {
            log.error("微信支付API调用失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建支付订单失败: " + e.getReturnMsg());
        }
    }

    @Override
    @Transactional
    public boolean payOrderWithBalance(Long userId, Long orderId, String orderNo, BigDecimal amount) {
        log.info("使用会员卡余额支付: userId={}, orderId={}, amount={}", userId, orderId, amount);

        // 1. 查询用户会员卡
        MemberCard memberCard = memberCardMapper.selectByUserId(userId);
        if (memberCard == null) {
            throw new RuntimeException("未找到会员卡");
        }
        if (memberCard.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("会员卡余额不足");
        }
        if (memberCard.getStatus() != 1) { // 1-正常
            throw new RuntimeException("会员卡状态异常");
        }

        // 2. 检查订单状态
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getPayStatus() != null && order.getPayStatus() != 0) {
            throw new RuntimeException("订单状态不正确");
        }

        // 3. 保存扣款前余额并扣减
        BigDecimal balanceBefore = memberCard.getBalance();
        BigDecimal newBalance = balanceBefore.subtract(amount);
        memberCard.setBalance(newBalance);
        memberCardMapper.updateById(memberCard);

        // 4. 记录会员卡交易
        MemberCardTransaction transaction = new MemberCardTransaction();
        transaction.setCardId(memberCard.getId());
        transaction.setUserId(userId);
        transaction.setTransactionType(2); // 2-消费
        transaction.setAmount(amount.negate()); // 负数表示支出
        transaction.setBalanceBefore(balanceBefore); // 交易前余额
        transaction.setBalanceAfter(newBalance);
        transaction.setTransactionNo(generatePaymentNo());
        transaction.setPaymentMethod("BALANCE"); // 会员卡余额支付
        transaction.setRemark("订单支付: " + orderNo);
        transactionMapper.insert(transaction);

        // 5. 更新订单状态并生成核销码
        order.setPayStatus(1); // 1-已支付
        order.setOrderStatus(2); // 2-待核销
        order.setPaymentType(2); // 2-余额支付
        order.setPayTime(LocalDateTime.now());
        
        // 自动生成核销码和有效期（1个月）
        if (order.getPickupCode() == null || order.getPickupCode().isEmpty()) {
            String pickupCode = generatePickupCode(order.getOrderNo());
            order.setPickupCode(pickupCode);
            order.setPickupExpireTime(LocalDateTime.now().plusMonths(1));
            log.info("✅ 自动生成核销码: orderId={}, pickupCode={}, expireTime={}", 
                    orderId, pickupCode, order.getPickupExpireTime());
        }
        
        orderMapper.updateById(order);

        // 6. 记录支付订单
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPaymentNo(transaction.getTransactionNo());
        paymentOrder.setUserId(userId);
        paymentOrder.setBusinessType(PaymentOrder.TYPE_ORDER);
        paymentOrder.setBusinessId(orderId);
        paymentOrder.setBusinessNo(orderNo);
        paymentOrder.setAmount(amount);
        paymentOrder.setPaymentType(PaymentOrder.PAY_TYPE_BALANCE);
        paymentOrder.setPaymentStatus(PaymentOrder.STATUS_PAID);
        paymentOrder.setDescription("会员卡余额支付订单 " + orderNo);
        paymentOrder.setPaymentTime(LocalDateTime.now());
        paymentOrderMapper.insert(paymentOrder);

        // 7. 🎫 使用优惠券（支付成功后才真正使用优惠券）
        if (order.getCouponId() != null) {
            try {
                LambdaQueryWrapper<UserCoupon> couponWrapper = new LambdaQueryWrapper<>();
                couponWrapper.eq(UserCoupon::getUserId, userId);
                couponWrapper.eq(UserCoupon::getCouponId, order.getCouponId());
                couponWrapper.eq(UserCoupon::getStatus, 3); // 已锁定（创建订单时锁定的）
                couponWrapper.orderByDesc(UserCoupon::getReceiveTime);
                couponWrapper.last("LIMIT 1");
                UserCoupon userCoupon = userCouponMapper.selectOne(couponWrapper);
                
                if (userCoupon != null) {
                    userCoupon.setStatus(1); // 已使用
                    userCoupon.setUseTime(LocalDateTime.now());
                    userCoupon.setOrderId(orderId);
                    userCouponMapper.updateById(userCoupon);
                    log.info("✅ 优惠券已使用: orderId={}, userCouponId={}, couponId={}", 
                            orderId, userCoupon.getId(), order.getCouponId());
                }
            } catch (Exception e) {
                log.error("⚠️ 优惠券使用失败: orderId={}, error={}", orderId, e.getMessage());
            }
        }

        // 8. 📦 增加商品销量（同时更新Product和GoodPrice）
        try {
            List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
            );
            for (OrderItem item : orderItems) {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null) {
                    int newSalesCount = (product.getSalesCount() != null ? product.getSalesCount() : 0) + item.getQuantity();
                    product.setSalesCount(newSalesCount);
                    productMapper.updateById(product);
                    log.info("✅ 商品销量增加: productId={}, quantity={}", product.getId(), item.getQuantity());
                    
                    // ✅ 同步增加GoodPrice已售（如果商品参与了喵街好价活动）
                    syncGoodPriceSold(item.getProductId(), item.getQuantity());
                }
            }
        } catch (Exception e) {
            log.error("⚠️ 商品销量更新失败: orderId={}, error={}", orderId, e.getMessage());
        }

        // 9. 🎁 订单支付成功后返积分
        try {
            Integer earnedPoints = order.getPayAmount().intValue();
            if (earnedPoints > 0) {
                pointsService.earnPointsFromOrder(userId, orderId, order.getPayAmount().doubleValue());
                log.info("✅ 订单支付返积分成功: orderId={}, userId={}, points={}", orderId, userId, earnedPoints);
            }
        } catch (Exception e) {
            log.error("⚠️ 订单支付返积分失败: orderId={}, error={}", orderId, e.getMessage());
        }

        log.info("会员卡余额支付成功: orderId={}, amount={}", orderId, amount);
        return true;
    }

    @Override
    @Transactional
    public String handlePayNotify(String xmlData) {
        log.info("收到微信支付回调");
        
        try {
            WxPayOrderNotifyResult result = wxPayService.parseOrderNotifyResult(xmlData);
            
            String paymentNo = result.getOutTradeNo();
            String transactionId = result.getTransactionId();
            
            // 查询支付订单
            PaymentOrder paymentOrder = paymentOrderMapper.selectByPaymentNo(paymentNo);
            if (paymentOrder == null) {
                log.error("支付订单不存在: {}", paymentNo);
                return WxPayNotifyResponse.fail("订单不存在");
            }
            
            // 幂等性检查
            if (PaymentOrder.STATUS_PAID.equals(paymentOrder.getPaymentStatus())) {
                log.info("订单已处理: {}", paymentNo);
                return WxPayNotifyResponse.success("OK");
            }
            
            // 验证金额
            int totalFee = result.getTotalFee();
            int expectedFee = paymentOrder.getAmount().multiply(new BigDecimal("100")).intValue();
            if (totalFee != expectedFee) {
                log.error("支付金额不匹配: expected={}, actual={}", expectedFee, totalFee);
                return WxPayNotifyResponse.fail("金额不匹配");
            }
            
            // 更新支付订单状态
            paymentOrder.setTransactionId(transactionId);
            paymentOrder.setPaymentStatus(PaymentOrder.STATUS_PAID);
            paymentOrder.setPaymentTime(LocalDateTime.now());
            paymentOrderMapper.updateById(paymentOrder);
            
            // 根据业务类型处理
            if (PaymentOrder.TYPE_RECHARGE.equals(paymentOrder.getBusinessType())) {
                handleRechargeSuccess(paymentOrder);
            } else if (PaymentOrder.TYPE_ORDER.equals(paymentOrder.getBusinessType())) {
                handleOrderPaySuccess(paymentOrder);
            }
            
            log.info("支付回调处理成功: {}", paymentNo);
            return WxPayNotifyResponse.success("OK");
            
        } catch (WxPayException e) {
            log.error("解析支付回调失败: {}", e.getMessage(), e);
            return WxPayNotifyResponse.fail("解析失败");
        }
    }

    /**
     * 处理充值成功
     */
    private void handleRechargeSuccess(PaymentOrder paymentOrder) {
        Long memberCardId = paymentOrder.getBusinessId();
        BigDecimal amount = paymentOrder.getAmount();
        
        // 查询会员卡
        MemberCard memberCard = memberCardMapper.selectById(memberCardId);
        if (memberCard == null) {
            log.error("会员卡不存在: {}", memberCardId);
            return;
        }
        
        // 保存充值前余额
        BigDecimal balanceBefore = memberCard.getBalance();
        
        // 增加余额
        BigDecimal newBalance = balanceBefore.add(amount);
        memberCard.setBalance(newBalance);
        memberCard.setTotalRecharge(memberCard.getTotalRecharge().add(amount));
        memberCardMapper.updateById(memberCard);
        
        // 记录交易
        MemberCardTransaction transaction = new MemberCardTransaction();
        transaction.setCardId(memberCardId);
        transaction.setUserId(paymentOrder.getUserId());
        transaction.setTransactionType(1); // 1-充值
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore); // 充值前余额
        transaction.setBalanceAfter(newBalance);
        transaction.setTransactionNo(paymentOrder.getPaymentNo());
        transaction.setPaymentMethod("WECHAT");
        transaction.setRemark("微信支付充值");
        transactionMapper.insert(transaction);
        
        // 📦 上报发货信息（虚拟商品），解决微信商户平台显示"待发货"问题
        try {
            wxShippingService.uploadVirtualGoodsShipping(
                paymentOrder.getTransactionId(), 
                paymentOrder.getOpenid(), 
                "会员卡充值 ¥" + amount
            );
        } catch (Exception e) {
            log.warn("⚠️ 发货信息上报失败，不影响充值业务: {}", e.getMessage());
        }
        
        log.info("充值成功: memberCardId={}, amount={}, newBalance={}", memberCardId, amount, newBalance);
    }

    /**
     * 处理订单支付成功
     */
    private void handleOrderPaySuccess(PaymentOrder paymentOrder) {
        Long orderId = paymentOrder.getBusinessId();
        Long userId = paymentOrder.getUserId();
        
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            log.error("订单不存在: {}", orderId);
            return;
        }
        
        // 1. 更新订单状态并生成核销码
        order.setPayStatus(1); // 1-已支付
        order.setOrderStatus(2); // 2-待核销
        order.setPaymentType(1); // 1-微信支付
        order.setPayTime(LocalDateTime.now());
        
        // 自动生成核销码和有效期（1个月）
        if (order.getPickupCode() == null || order.getPickupCode().isEmpty()) {
            String pickupCode = generatePickupCode(order.getOrderNo());
            order.setPickupCode(pickupCode);
            order.setPickupExpireTime(LocalDateTime.now().plusMonths(1));
            log.info("✅ 自动生成核销码: orderId={}, pickupCode={}, expireTime={}", 
                    orderId, pickupCode, order.getPickupExpireTime());
        }
        
        orderMapper.updateById(order);
        
        // 2. 🎫 使用优惠券（支付成功后才真正使用优惠券）
        if (order.getCouponId() != null) {
            try {
                LambdaQueryWrapper<UserCoupon> couponWrapper = new LambdaQueryWrapper<>();
                couponWrapper.eq(UserCoupon::getUserId, userId);
                couponWrapper.eq(UserCoupon::getCouponId, order.getCouponId());
                couponWrapper.eq(UserCoupon::getStatus, 3); // 已锁定
                couponWrapper.orderByDesc(UserCoupon::getReceiveTime);
                couponWrapper.last("LIMIT 1");
                UserCoupon userCoupon = userCouponMapper.selectOne(couponWrapper);
                
                if (userCoupon != null) {
                    userCoupon.setStatus(1); // 已使用
                    userCoupon.setUseTime(LocalDateTime.now());
                    userCoupon.setOrderId(orderId);
                    userCouponMapper.updateById(userCoupon);
                    log.info("✅ 优惠券已使用: orderId={}, couponId={}", orderId, order.getCouponId());
                }
            } catch (Exception e) {
                log.error("⚠️ 优惠券使用失败: orderId={}, error={}", orderId, e.getMessage());
            }
        }

        // 3. 📦 增加商品销量（同时更新Product和GoodPrice）
        try {
            List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
            );
            for (OrderItem item : orderItems) {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null) {
                    int newSalesCount = (product.getSalesCount() != null ? product.getSalesCount() : 0) + item.getQuantity();
                    product.setSalesCount(newSalesCount);
                    productMapper.updateById(product);
                    log.info("✅ 商品销量增加: productId={}, quantity={}", product.getId(), item.getQuantity());
                    
                    // ✅ 同步增加GoodPrice已售（如果商品参与了喵街好价活动）
                    syncGoodPriceSold(item.getProductId(), item.getQuantity());
                }
            }
        } catch (Exception e) {
            log.error("⚠️ 商品销量更新失败: orderId={}, error={}", orderId, e.getMessage());
        }

        // 4. 🎁 订单支付成功后返积分
        try {
            Integer earnedPoints = order.getPayAmount().intValue();
            if (earnedPoints > 0) {
                pointsService.earnPointsFromOrder(userId, orderId, order.getPayAmount().doubleValue());
                log.info("✅ 订单支付返积分成功: orderId={}, userId={}, points={}", orderId, userId, earnedPoints);
            }
        } catch (Exception e) {
            log.error("⚠️ 订单支付返积分失败: orderId={}, error={}", orderId, e.getMessage());
        }
        
        log.info("订单支付成功: orderId={}", orderId);
    }

    /**
     * 生成核销码
     * 格式：TH + 时间戳后8位 + 订单号后4位 + 随机4位
     */
    private String generatePickupCode(String orderNo) {
        int maxRetries = 5;
        for (int i = 0; i < maxRetries; i++) {
            String timestamp = String.valueOf(System.currentTimeMillis());
            String orderSuffix = orderNo.length() >= 4 ? orderNo.substring(orderNo.length() - 4) : orderNo;
            String random = String.format("%04d", new java.util.Random().nextInt(10000));
            String pickupCode = String.format("TH%s%s%s", 
                timestamp.substring(timestamp.length() - 8), 
                orderSuffix, 
                random);
            
            // 验证唯一性
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getPickupCode, pickupCode);
            Long count = orderMapper.selectCount(wrapper);
            
            if (count == 0) {
                return pickupCode;
            }
            
            log.warn("核销码重复，重新生成 - attempt: {}, code: {}", i + 1, pickupCode);
        }
        
        throw new RuntimeException("生成核销码失败，请稍后重试");
    }

    @Override
    @Transactional
    public String handleRefundNotify(String xmlData) {
        log.info("收到微信退款回调");
        
        try {
            WxPayRefundNotifyResult result = wxPayService.parseRefundNotifyResult(xmlData);
            WxPayRefundNotifyResult.ReqInfo reqInfo = result.getReqInfo();
            
            String paymentNo = reqInfo.getOutTradeNo();
            String refundId = reqInfo.getRefundId();
            int refundFee = reqInfo.getRefundFee(); // 退款金额（分）
            
            PaymentOrder paymentOrder = paymentOrderMapper.selectByPaymentNo(paymentNo);
            if (paymentOrder == null) {
                log.error("支付订单不存在: {}", paymentNo);
                return WxPayNotifyResponse.fail("订单不存在");
            }
            
            // 幂等性检查
            if (PaymentOrder.STATUS_REFUNDED.equals(paymentOrder.getPaymentStatus())) {
                log.info("退款订单已处理: {}", paymentNo);
                return WxPayNotifyResponse.success("OK");
            }
            
            // 更新退款状态
            BigDecimal refundAmount = new BigDecimal(refundFee).divide(new BigDecimal("100"));
            paymentOrder.setPaymentStatus(PaymentOrder.STATUS_REFUNDED);
            paymentOrder.setRefundId(refundId);
            paymentOrder.setRefundAmount(refundAmount);
            paymentOrder.setRefundTime(LocalDateTime.now());
            paymentOrderMapper.updateById(paymentOrder);
            
            // 处理退款业务逻辑
            handleRefundSuccess(paymentOrder, refundAmount);
            
            log.info("退款回调处理成功: {}", paymentNo);
            return WxPayNotifyResponse.success("OK");
            
        } catch (WxPayException e) {
            log.error("解析退款回调失败: {}", e.getMessage(), e);
            return WxPayNotifyResponse.fail("解析失败");
        }
    }

    @Override
    @Transactional
    public boolean refund(String paymentNo, BigDecimal refundAmount, String reason) {
        log.info("发起退款: paymentNo={}, amount={}, reason={}", paymentNo, refundAmount, reason);
        
        PaymentOrder paymentOrder = paymentOrderMapper.selectByPaymentNo(paymentNo);
        if (paymentOrder == null) {
            throw new RuntimeException("支付订单不存在");
        }
        if (!PaymentOrder.STATUS_PAID.equals(paymentOrder.getPaymentStatus())) {
            throw new RuntimeException("订单状态不正确，无法退款");
        }
        if (refundAmount.compareTo(paymentOrder.getAmount()) > 0) {
            throw new RuntimeException("退款金额不能大于支付金额");
        }
        
        // 【开发模式】模拟退款，直接处理退款逻辑
        // TODO: 正式环境需要改回调用微信退款接口
        log.info("【开发模式】模拟退款，自动完成退款处理");
        
        // 更新支付订单状态
        paymentOrder.setRefundAmount(refundAmount);
        paymentOrder.setRefundReason(reason);
        paymentOrder.setRefundId("MOCK_REFUND_" + System.currentTimeMillis());
        paymentOrder.setPaymentStatus(PaymentOrder.STATUS_REFUNDED);
        paymentOrder.setRefundTime(LocalDateTime.now());
        paymentOrder.setRemark("开发模式-模拟退款");
        paymentOrderMapper.updateById(paymentOrder);
        
        // 处理退款业务逻辑
        handleRefundSuccess(paymentOrder, refundAmount);
        
        log.info("【开发模式】退款完成: paymentNo={}, amount={}", paymentNo, refundAmount);
        return true;
        
        /* 正式环境代码（微信退款API调用）
        try {
            WxPayRefundRequest request = new WxPayRefundRequest();
            request.setOutTradeNo(paymentNo);
            request.setOutRefundNo("REF" + paymentNo);
            request.setTotalFee(paymentOrder.getAmount().multiply(new BigDecimal("100")).intValue());
            request.setRefundFee(refundAmount.multiply(new BigDecimal("100")).intValue());
            request.setRefundDesc(reason);
            if (refundNotifyUrl != null && !refundNotifyUrl.isEmpty()) {
                request.setNotifyUrl(refundNotifyUrl);
            }
            
            WxPayRefundResult result = wxPayService.refund(request);
            
            // 更新支付订单
            paymentOrder.setRefundAmount(refundAmount);
            paymentOrder.setRefundReason(reason);
            paymentOrder.setRefundId(result.getRefundId());
            paymentOrder.setPaymentStatus(PaymentOrder.STATUS_REFUNDED);
            paymentOrder.setRefundTime(LocalDateTime.now());
            paymentOrderMapper.updateById(paymentOrder);
            
            // 处理退款业务逻辑
            handleRefundSuccess(paymentOrder, refundAmount);
            
            log.info("退款成功: paymentNo={}", paymentNo);
            return true;
            
        } catch (WxPayException e) {
            log.error("退款失败: {}", e.getMessage(), e);
            throw new RuntimeException("退款失败: " + e.getErrCodeDes());
        }
        */
    }

    @Override
    public PaymentOrder getPaymentOrder(String paymentNo) {
        return paymentOrderMapper.selectByPaymentNo(paymentNo);
    }

    @Override
    @Transactional
    public boolean closePaymentOrder(String paymentNo) {
        PaymentOrder paymentOrder = paymentOrderMapper.selectByPaymentNo(paymentNo);
        if (paymentOrder == null) {
            return false;
        }
        if (!PaymentOrder.STATUS_PENDING.equals(paymentOrder.getPaymentStatus())) {
            return false;
        }
        
        paymentOrder.setPaymentStatus(PaymentOrder.STATUS_CLOSED);
        paymentOrder.setRemark("订单超时关闭");
        paymentOrderMapper.updateById(paymentOrder);
        
        log.info("支付订单已关闭: {}", paymentNo);
        return true;
    }
    
    /**
     * 处理退款成功业务逻辑
     * @param paymentOrder 支付订单
     * @param refundAmount 退款金额
     */
    private void handleRefundSuccess(PaymentOrder paymentOrder, BigDecimal refundAmount) {
        Long orderId = paymentOrder.getBusinessId();
        Long userId = paymentOrder.getUserId();
        
        log.info("🔄 开始处理退款业务: orderId={}, userId={}, refundAmount={}", orderId, userId, refundAmount);
        
        // 只处理订单类型的退款
        if (!PaymentOrder.TYPE_ORDER.equals(paymentOrder.getBusinessType())) {
            log.info("非订单类型退款，跳过业务处理: businessType={}", paymentOrder.getBusinessType());
            return;
        }
        
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            log.error("订单不存在: {}", orderId);
            return;
        }
        
        // 1. 🎫 恢复优惠券（从1-已使用 → 0-未使用）
        if (order.getCouponId() != null) {
            try {
                LambdaQueryWrapper<UserCoupon> couponWrapper = new LambdaQueryWrapper<>();
                couponWrapper.eq(UserCoupon::getUserId, userId);
                couponWrapper.eq(UserCoupon::getCouponId, order.getCouponId());
                couponWrapper.eq(UserCoupon::getOrderId, orderId);
                couponWrapper.eq(UserCoupon::getStatus, 1); // 已使用
                couponWrapper.last("LIMIT 1");
                UserCoupon userCoupon = userCouponMapper.selectOne(couponWrapper);
                
                if (userCoupon != null) {
                    userCoupon.setStatus(0); // 恢复为未使用
                    userCoupon.setUseTime(null);
                    userCoupon.setOrderId(null);
                    userCouponMapper.updateById(userCoupon);
                    log.info("✅ 优惠券已恢复: orderId={}, userCouponId={}, couponId={}", 
                            orderId, userCoupon.getId(), order.getCouponId());
                }
            } catch (Exception e) {
                log.error("⚠️ 优惠券恢复失败: orderId={}, error={}", orderId, e.getMessage());
            }
        }
        
        // 2. 📦 扣减商品销量（同时更新Product和GoodPrice）
        try {
            List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
            );
            for (OrderItem item : orderItems) {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null) {
                    int currentSales = product.getSalesCount() != null ? product.getSalesCount() : 0;
                    int newSalesCount = Math.max(0, currentSales - item.getQuantity());
                    product.setSalesCount(newSalesCount);
                    productMapper.updateById(product);
                    log.info("✅ 商品销量扣减: productId={}, quantity={}, 新销量={}", 
                            product.getId(), item.getQuantity(), newSalesCount);
                    
                    // 同步扣减GoodPrice已售
                    syncGoodPriceSold(item.getProductId(), -item.getQuantity());
                }
            }
        } catch (Exception e) {
            log.error("⚠️ 商品销量扣减失败: orderId={}, error={}", orderId, e.getMessage());
        }
        
        // 3. 🎁 扣减用户积分（退款时扣除之前返还的积分）
        try {
            if (order.getPayAmount() != null && order.getPayAmount().doubleValue() > 0) {
                pointsService.deductPointsFromRefund(userId, orderId, order.getPayAmount().doubleValue());
                log.info("✅ 积分已扣减: orderId={}, userId={}, points={}", orderId, userId, order.getPayAmount().intValue());
            }
        } catch (Exception e) {
            log.error("⚠️ 积分扣减失败: orderId={}, error={}", orderId, e.getMessage());
        }
        
        // 4. 💰 根据支付方式退回金额
        if (PaymentOrder.PAY_TYPE_BALANCE.equals(paymentOrder.getPaymentType())) {
            // 会员卡余额支付 → 退回到会员卡余额
            try {
                MemberCard memberCard = memberCardMapper.selectByUserId(userId);
                if (memberCard != null) {
                    BigDecimal balanceBefore = memberCard.getBalance();
                    BigDecimal newBalance = balanceBefore.add(refundAmount);
                    memberCard.setBalance(newBalance);
                    memberCardMapper.updateById(memberCard);
                    
                    // 记录退款交易
                    MemberCardTransaction transaction = new MemberCardTransaction();
                    transaction.setCardId(memberCard.getId());
                    transaction.setUserId(userId);
                    transaction.setTransactionType(3); // 3-退款
                    transaction.setAmount(refundAmount); // 正数表示退回
                    transaction.setBalanceBefore(balanceBefore);
                    transaction.setBalanceAfter(newBalance);
                    transaction.setTransactionNo(generatePaymentNo());
                    transaction.setPaymentMethod("REFUND");
                    transaction.setRemark("订单退款: " + order.getOrderNo());
                    transactionMapper.insert(transaction);
                    
                    log.info("✅ 会员卡余额已退回: userId={}, refundAmount={}, newBalance={}", 
                            userId, refundAmount, newBalance);
                }
            } catch (Exception e) {
                log.error("⚠️ 会员卡余额退回失败: orderId={}, error={}", orderId, e.getMessage());
            }
        } else if (PaymentOrder.PAY_TYPE_WECHAT.equals(paymentOrder.getPaymentType())) {
            // 微信支付 → 退回到微信（由微信退款API自动处理）
            // 注意：微信支付的退款金额由微信支付系统自动退回到用户微信账户
            // 这里不需要手动处理，只需记录日志
            log.info("✅ 微信支付退款: orderId={}, refundAmount={}, 退款将自动退回用户微信账户", 
                    orderId, refundAmount);
        } else {
            log.warn("⚠️ 未知支付方式，无法处理退款: orderId={}, paymentType={}", 
                    orderId, paymentOrder.getPaymentType());
        }
        
        // 5. 📝 更新订单状态为已退款
        order.setOrderStatus(6); // 6-已退款
        order.setRefundStatus(2); // 2-已退款
        order.setRefundAmount(refundAmount);
        order.setUpdateTime(LocalDateTime.now()); // 使用updateTime记录退款时间
        orderMapper.updateById(order);
        
        log.info("✅ 退款业务处理完成: orderId={}, refundAmount={}", orderId, refundAmount);
    }
    
    @Override
    public boolean uploadShippingInfo(String transactionId, String openid, String shippingMode) {
        log.info("📦 上报发货信息: transactionId={}, openid={}, shippingMode={}", transactionId, openid, shippingMode);
        
        try {
            // 根据发货模式选择物流类型
            if ("VIRTUAL_GOODS".equals(shippingMode)) {
                // 虚拟商品（会员卡充值等）
                return wxShippingService.uploadVirtualGoodsShipping(transactionId, openid, "虚拟商品");
            } else if ("PICKUP".equals(shippingMode)) {
                // 用户自提
                return wxShippingService.uploadPickupShipping(transactionId, openid, "到店自提商品");
            } else {
                // 默认当作自提处理
                return wxShippingService.uploadPickupShipping(transactionId, openid, "商品");
            }
        } catch (Exception e) {
            log.error("❌ 发货信息上报失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 同步更新喵街好价商品已售数量
     * @param productId 商品ID
     * @param soldDelta 已售变化量（正数表示增加）
     */
    private void syncGoodPriceSold(Long productId, int soldDelta) {
        if (productId == null || soldDelta == 0) {
            return;
        }
        
        try {
            // 查询该商品关联的喵街好价记录（上架状态的）
            LambdaQueryWrapper<GoodPrice> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(GoodPrice::getProductId, productId)
                   .eq(GoodPrice::getStatus, 1); // 上架状态
            
            List<GoodPrice> goodPriceList = goodPriceMapper.selectList(wrapper);
            
            for (GoodPrice goodPrice : goodPriceList) {
                int currentSold = goodPrice.getTotalSold() != null ? goodPrice.getTotalSold() : 0;
                int newSold = Math.max(0, currentSold + soldDelta);
                goodPrice.setTotalSold(newSold);
                goodPriceMapper.updateById(goodPrice);
                log.info("✅ 喵街好价已售同步: goodPriceId={}, productId={}, soldDelta={}, 新已售={}", 
                        goodPrice.getId(), productId, soldDelta, newSold);
            }
        } catch (Exception e) {
            log.error("⚠️ 喵街好价已售同步失败: productId={}, error={}", productId, e.getMessage());
        }
    }
}
