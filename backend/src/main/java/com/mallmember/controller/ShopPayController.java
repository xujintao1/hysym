package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import com.mallmember.service.PointsService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 店铺买单控制器
 * 处理店铺内扫码买单功能
 */
@Slf4j
@RestController
@RequestMapping("/api/shop-pay")
public class ShopPayController {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ShopMapper shopMapper;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private MemberCardMapper memberCardMapper;

    @Autowired
    private MemberCardTransactionMapper transactionMapper;

    @Autowired
    private PointsService pointsService;

    /**
     * 创建买单订单
     */
    @PostMapping("/create")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> createShopPayOrder(@RequestBody ShopPayRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        try {
            // 1. 验证店铺
            Shop shop = shopMapper.selectById(request.getShopId());
            if (shop == null) {
                return Result.error("店铺不存在");
            }

            // 2. 验证金额
            if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("请输入有效的消费金额");
            }

            // 3. 处理优惠券 - 锁定优惠券
            BigDecimal couponAmount = BigDecimal.ZERO;
            Long couponId = null;
            if (request.getUserCouponId() != null) {
                UserCoupon userCoupon = userCouponMapper.selectById(request.getUserCouponId());
                if (userCoupon == null || !userCoupon.getUserId().equals(userId)) {
                    return Result.error("优惠券不存在或无权使用");
                }
                if (userCoupon.getStatus() != 0) {
                    return Result.error("优惠券已使用或已过期");
                }
                couponAmount = request.getCouponAmount() != null ? request.getCouponAmount() : BigDecimal.ZERO;
                couponId = userCoupon.getCouponId();
                
                // 锁定优惠券（防止重复使用）
                userCoupon.setStatus(3); // 3-已锁定
                userCouponMapper.updateById(userCoupon);
            }

            // 4. 计算实付金额
            BigDecimal payAmount = request.getAmount().subtract(couponAmount);
            if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
                payAmount = BigDecimal.ZERO;
            }

            // 5. 生成订单号
            String orderNo = generateOrderNo("SP");

            // 6. 创建订单
            Order order = new Order();
            order.setUserId(userId);
            order.setShopId(request.getShopId());
            order.setOrderNo(orderNo);
            order.setOrderSource(3); // 3-店铺买单
            order.setTotalAmount(request.getAmount());
            order.setCouponAmount(couponAmount);
            order.setPayAmount(payAmount);
            order.setOrderStatus(1); // 1-待支付
            order.setPayStatus(0); // 0-未支付
            order.setCouponId(couponId);
            order.setRemark("店铺买单 - " + shop.getShopName());

            orderMapper.insert(order);

            log.info("创建买单订单成功: orderId={}, orderNo={}, amount={}, payAmount={}", 
                    order.getId(), orderNo, request.getAmount(), payAmount);

            // 7. 返回订单信息
            Map<String, Object> result = new HashMap<>();
            result.put("orderId", order.getId());
            result.put("orderNo", orderNo);
            result.put("payAmount", payAmount);

            return Result.success(result);

        } catch (Exception e) {
            log.error("创建买单订单失败", e);
            return Result.error("创建订单失败：" + e.getMessage());
        }
    }

    /**
     * 买单支付 - 支持微信支付和会员卡余额
     */
    @PostMapping("/pay")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> payShopOrder(@RequestBody PayRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        try {
            // 1. 查询订单
            Order order = orderMapper.selectById(request.getOrderId());
            if (order == null) {
                return Result.error("订单不存在");
            }
            if (!order.getUserId().equals(userId)) {
                return Result.error("无权操作此订单");
            }
            if (order.getPayStatus() != null && order.getPayStatus() != 0) {
                return Result.error("订单已支付");
            }

            BigDecimal payAmount = order.getPayAmount();
            Map<String, Object> result = new HashMap<>();

            String verifyCode;
            
            // 2. 根据支付方式处理
            if ("BALANCE".equals(request.getPaymentMethod())) {
                // 会员卡余额支付
                verifyCode = payWithBalance(userId, order);
                if (verifyCode == null) {
                    return Result.error("余额支付失败");
                }
                result.put("status", "success");
                result.put("message", "支付成功");
            } else {
                // 微信支付 - 开发模式直接模拟成功
                log.info("【开发模式】模拟微信支付，自动完成支付");
                verifyCode = handlePaySuccess(order, 1); // 1-微信支付
                result.put("status", "success");
                result.put("message", "支付成功（开发模式）");
            }

            result.put("orderId", order.getId());
            result.put("orderNo", order.getOrderNo());
            result.put("payAmount", payAmount);
            result.put("verifyCode", verifyCode); // 返回核验码

            return Result.success(result);

        } catch (Exception e) {
            log.error("买单支付失败", e);
            return Result.error("支付失败：" + e.getMessage());
        }
    }

    /**
     * 会员卡余额支付
     * @return 核验码，失败返回null
     */
    private String payWithBalance(Long userId, Order order) {
        // 1. 查询会员卡
        MemberCard memberCard = memberCardMapper.selectByUserId(userId);
        if (memberCard == null) {
            throw new RuntimeException("未找到会员卡");
        }
        if (memberCard.getBalance().compareTo(order.getPayAmount()) < 0) {
            throw new RuntimeException("会员卡余额不足");
        }
        if (memberCard.getStatus() != 1) {
            throw new RuntimeException("会员卡状态异常");
        }

        // 2. 扣减余额
        BigDecimal balanceBefore = memberCard.getBalance();
        BigDecimal newBalance = balanceBefore.subtract(order.getPayAmount());
        memberCard.setBalance(newBalance);
        memberCardMapper.updateById(memberCard);

        // 3. 记录交易流水
        MemberCardTransaction transaction = new MemberCardTransaction();
        transaction.setCardId(memberCard.getId());
        transaction.setUserId(userId);
        transaction.setTransactionType(2); // 2-消费
        transaction.setAmount(order.getPayAmount().negate()); // 负数表示支出
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(newBalance);
        transaction.setTransactionNo(generateOrderNo("TXN"));
        transaction.setPaymentMethod("BALANCE");
        transaction.setRemark("店铺买单: " + order.getOrderNo());
        transactionMapper.insert(transaction);

        // 4. 处理支付成功逻辑
        String verifyCode = handlePaySuccess(order, 2); // 2-余额支付

        log.info("会员卡余额支付成功: orderId={}, amount={}, newBalance={}, verifyCode={}", 
                order.getId(), order.getPayAmount(), newBalance, verifyCode);
        return verifyCode;
    }

    /**
     * 处理支付成功后的业务逻辑
     * @return 核验码
     */
    private String handlePaySuccess(Order order, Integer paymentType) {
        Long userId = order.getUserId();
        Long orderId = order.getId();

        // 1. 生成6位核验码
        String verifyCode = generateVerifyCode();
        
        // 2. 更新订单状态
        order.setPayStatus(1); // 1-已支付
        order.setOrderStatus(4); // 4-已完成（买单订单直接完成）
        order.setPaymentType(paymentType);
        order.setPayTime(LocalDateTime.now());
        order.setFinishTime(LocalDateTime.now());
        order.setPickupCode(verifyCode); // 保存核验码
        orderMapper.updateById(order);
        log.info("✅ 订单状态已更新: orderId={}, status=已完成, verifyCode={}", orderId, verifyCode);

        // 2. 核销优惠券
        if (order.getCouponId() != null) {
            try {
                com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserCoupon> wrapper = 
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
                wrapper.eq(UserCoupon::getUserId, userId);
                wrapper.eq(UserCoupon::getCouponId, order.getCouponId());
                wrapper.eq(UserCoupon::getStatus, 3); // 已锁定
                wrapper.last("LIMIT 1");
                UserCoupon userCoupon = userCouponMapper.selectOne(wrapper);
                
                if (userCoupon != null) {
                    userCoupon.setStatus(1); // 1-已使用
                    userCoupon.setUseTime(LocalDateTime.now());
                    userCoupon.setOrderId(orderId);
                    userCouponMapper.updateById(userCoupon);
                    log.info("✅ 优惠券已核销: orderId={}, couponId={}", orderId, order.getCouponId());
                }
            } catch (Exception e) {
                log.error("⚠️ 优惠券核销失败: orderId={}, error={}", orderId, e.getMessage());
            }
        }

        // 3. 赠送积分（消费金额1:1返积分）
        try {
            if (order.getPayAmount() != null && order.getPayAmount().doubleValue() > 0) {
                int points = order.getPayAmount().intValue();
                pointsService.earnPointsFromOrder(userId, orderId, order.getPayAmount().doubleValue());
                log.info("✅ 积分已赠送: orderId={}, userId={}, points={}", orderId, userId, points);
            }
        } catch (Exception e) {
            log.error("⚠️ 积分赠送失败: orderId={}, error={}", orderId, e.getMessage());
        }

        log.info("🎉 买单支付完成: orderId={}, payAmount={}, verifyCode={}", orderId, order.getPayAmount(), verifyCode);
        return verifyCode;
    }
    
    /**
     * 生成6位数字核验码
     */
    private String generateVerifyCode() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    /**
     * 商户核验买单订单
     * @param verifyCode 6位核验码
     */
    @PostMapping("/verify")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> verifyShopPayOrder(@RequestBody VerifyRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        try {
            String verifyCode = request.getVerifyCode();
            if (verifyCode == null || verifyCode.length() != 6) {
                return Result.error("请输入6位核验码");
            }

            // 查询核验码对应的订单
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(Order::getPickupCode, verifyCode);
            wrapper.eq(Order::getOrderSource, 3); // 店铺买单
            wrapper.eq(Order::getPayStatus, 1); // 已支付
            wrapper.orderByDesc(Order::getPayTime);
            wrapper.last("LIMIT 1");
            
            Order order = orderMapper.selectOne(wrapper);
            if (order == null) {
                return Result.error("核验码无效或订单不存在");
            }

            // 检查订单是否已核验（通过confirmTime判断）
            if (order.getConfirmTime() != null) {
                return Result.error("该订单已核验过");
            }

            // 标记订单为已核验
            order.setConfirmTime(LocalDateTime.now());
            orderMapper.updateById(order);

            // 获取店铺信息
            String shopName = "";
            if (order.getShopId() != null) {
                Shop shop = shopMapper.selectById(order.getShopId());
                if (shop != null) {
                    shopName = shop.getShopName();
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("orderId", order.getId());
            result.put("orderNo", order.getOrderNo());
            result.put("payAmount", order.getPayAmount());
            result.put("payTime", order.getPayTime());
            result.put("shopName", shopName);

            log.info("✅ 买单订单核验成功: orderId={}, verifyCode={}", order.getId(), verifyCode);
            return Result.success(result);

        } catch (Exception e) {
            log.error("核验失败", e);
            return Result.error("核验失败：" + e.getMessage());
        }
    }

    /**
     * 查询买单订单详情
     */
    @GetMapping("/detail/{orderId}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long orderId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        try {
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("订单不存在");
            }
            if (!order.getUserId().equals(userId)) {
                return Result.error("无权查看此订单");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("orderId", order.getId());
            result.put("orderNo", order.getOrderNo());
            result.put("totalAmount", order.getTotalAmount());
            result.put("couponAmount", order.getCouponAmount());
            result.put("payAmount", order.getPayAmount());
            result.put("status", order.getOrderStatus());
            result.put("paymentMethod", order.getPaymentType() == 1 ? "WECHAT" : "BALANCE");
            result.put("createdAt", order.getCreateTime());
            result.put("paidAt", order.getPayTime());
            result.put("verifyCode", order.getPickupCode()); // 核验码

            // 获取店铺信息
            if (order.getShopId() != null) {
                Shop shop = shopMapper.selectById(order.getShopId());
                if (shop != null) {
                    result.put("shopName", shop.getShopName());
                    result.put("shopLogo", shop.getShopLogo());
                }
            }

            return Result.success(result);

        } catch (Exception e) {
            log.error("查询订单详情失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户买单记录
     */
    @GetMapping("/list")
    public Result<Object> getShopPayList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        try {
            // 查询用户的买单订单（orderSource=3）
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(Order::getUserId, userId);
            wrapper.eq(Order::getOrderSource, 3); // 店铺买单
            wrapper.orderByDesc(Order::getCreateTime);
            
            java.util.List<Order> orders = orderMapper.selectList(wrapper);
            return Result.success(orders);
        } catch (Exception e) {
            log.error("查询买单记录失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return prefix + timestamp + random;
    }

    /**
     * 买单请求DTO
     */
    @Data
    public static class ShopPayRequest {
        private Long shopId;
        private BigDecimal amount;
        private BigDecimal payAmount;
        private Long userCouponId;
        private BigDecimal couponAmount;
        private String paymentMethod;
    }

    /**
     * 支付请求DTO
     */
    @Data
    public static class PayRequest {
        private Long orderId;
        private String paymentMethod; // WECHAT 或 BALANCE
    }

    /**
     * 核验请求DTO
     */
    @Data
    public static class VerifyRequest {
        private String verifyCode; // 6位核验码
    }
}
