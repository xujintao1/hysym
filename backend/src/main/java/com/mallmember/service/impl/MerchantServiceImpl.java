package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.dto.CashierDTO;
import com.mallmember.dto.OrderItemDTO;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import com.mallmember.mapper.MerchantStaffMapper;
import com.mallmember.service.MerchantService;
import com.mallmember.service.MerchantSettlementService;
import com.mallmember.service.WxTransferService;
import com.mallmember.service.ICouponService;
import com.mallmember.service.GoodPriceService;
import com.mallmember.service.MemberCardService;
import com.mallmember.vo.MerchantStatsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * 商户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {
    
    private final MemberUserMapper userMapper;
    private final ShopMapper shopMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final ICouponService couponService;
    private final GoodPriceService goodPriceService;
    private final RefundMapper refundMapper;
    private final MemberCardMapper memberCardMapper;
    private final MemberCardTransactionMapper transactionMapper;
    private final MemberCardService memberCardService;
    private final UserCouponMapper userCouponMapper;
    private final PaymentOrderMapper paymentOrderMapper;
    private final WxShippingServiceImpl wxShippingService;
    private final MerchantStaffMapper merchantStaffMapper;
    private final MerchantSettlementService settlementService;
    private final WxTransferService wxTransferService;
    
    @Override
    public boolean isMerchantUser(Long userId) {
        // 方式1：检查用户表的shop_id（兼容旧数据）
        MemberUser user = userMapper.selectById(userId);
        if (user != null && user.getShopId() != null) {
            return true;
        }
        
        // 方式2：检查员工表（新的多员工支持）
        Long shopId = merchantStaffMapper.getShopIdByUserId(userId);
        return shopId != null;
    }
    
    @Override
    public Shop getMerchantShop(Long userId) {
        Long shopId = null;
        
        // 方式1：从用户表获取（兼容旧数据）
        MemberUser user = userMapper.selectById(userId);
        if (user != null && user.getShopId() != null) {
            shopId = user.getShopId();
        }
        
        // 方式2：从员工表获取（新的多员工支持）
        if (shopId == null) {
            shopId = merchantStaffMapper.getShopIdByUserId(userId);
        }
        
        if (shopId == null) {
            return null;
        }
        
        Shop shop = shopMapper.selectById(shopId);
        
        // ⚠️ 检查店铺状态：禁用的店铺不允许登录
        if (shop != null && shop.getStatus() != null && shop.getStatus() == 0) {
            throw new RuntimeException("店铺已被禁用，无法访问商户功能");
        }
        
        return shop;
    }
    
    @Override
    public Shop getShopById(Long shopId) {
        if (shopId == null) {
            return null;
        }
        return shopMapper.selectById(shopId);
    }
    
    @Override
    public Map<String, Object> getTodayStats(Long shopId) {
        Map<String, Object> stats = new HashMap<>();
        
        log.info("📊 开始查询商户今日统计数据 - shopId: {}", shopId);
        
        // 今日开始和结束时间
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        
        log.info("📅 今日时间范围: {} ~ {}", todayStart, todayEnd);
        
        // ============ 1. 统计订单表数据 ============
        // ⚠️ 只统计已支付的订单，排除待付款(1)和已取消(5)
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order> orderWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getShopId, shopId)
               .ge(Order::getCreateTime, todayStart)
               .le(Order::getCreateTime, todayEnd)
               .ne(Order::getOrderStatus, 1)  // ✅ 排除待付款(1)
               .ne(Order::getOrderStatus, 5); // ✅ 排除已取消(5)，保留已退款(6)订单
        
        List<Order> todayOrders = orderMapper.selectList(orderWrapper);
        
        log.info("🔍 查询到今日订单数: {}", todayOrders.size());
        
        // 订单销售额 - 使用actualAmount（实付金额）
        BigDecimal orderSalesAmount = todayOrders.stream()
                .map(order -> order.getActualAmount() != null ? order.getActualAmount() : order.getPayAmount())
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 待取货订单数（已支付但未取货，且是线上订单）
        long pendingPickup = todayOrders.stream()
                .filter(o -> o.getOrderStatus() == 2 && o.getOrderSource() == 1)
                .count();
        
        // 店内订单数
        long inStoreOrders = todayOrders.stream()
                .filter(o -> o.getOrderSource() == 2)
                .count();
        
        // ============ 2. 统计收银台交易数据 ============
        QueryWrapper<MemberCardTransaction> cashierWrapper = new QueryWrapper<>();
        cashierWrapper.eq("shop_id", shopId)
                .eq("transaction_type", 2) // 2=消费
                .ge("created_at", todayStart)
                .le("created_at", todayEnd);
        
        List<MemberCardTransaction> cashierTransactions = transactionMapper.selectList(cashierWrapper);
        
        int cashierCount = cashierTransactions.size();
        BigDecimal cashierAmount = cashierTransactions.stream()
                .map(MemberCardTransaction::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        log.info("💳 收银台交易统计 - 笔数: {}, 金额: {}", cashierCount, cashierAmount);
        
        // ============ 3. 统计退款金额 ============
        // ⚠️ 修正：根据退款时间统计，而不是订单创建时间
        // 只有实际退款完成的才算今日支出
        QueryWrapper<Refund> refundWrapper = new QueryWrapper<>();
        refundWrapper.inSql("order_id", "SELECT id FROM `order` WHERE shop_id = " + shopId);
        refundWrapper.eq("status", 4); // 4-已退款（只统计已完成的退款）
        refundWrapper.ge("refund_time", todayStart);
        refundWrapper.le("refund_time", todayEnd);
        
        List<Refund> refunds = refundMapper.selectList(refundWrapper);
        BigDecimal refundAmount = refunds.stream()
                .map(Refund::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        log.info("🔄 退款统计 - 笔数: {}, 金额: {} (根据退款时间统计)", refunds.size(), refundAmount);
        
        // ============ 4. 统计待处理退款 ============
        QueryWrapper<Refund> pendingRefundWrapper = new QueryWrapper<>();
        pendingRefundWrapper.inSql("order_id", "SELECT id FROM `order` WHERE shop_id = " + shopId);
        pendingRefundWrapper.eq("status", 1); // 1-待审核（待处理退款）
        long pendingRefunds = refundMapper.selectCount(pendingRefundWrapper);
        
        log.info("⏳ 待处理退款数: {}", pendingRefunds);
        
        // ============ 5. 汇总统计 ============
        int totalOrderCount = todayOrders.size() + cashierCount;
        BigDecimal totalSalesAmount = orderSalesAmount.add(cashierAmount);
        BigDecimal totalIncome = totalSalesAmount.subtract(refundAmount); // 总收入 = 销售额 - 退款支出
        
        log.info("💰 汇总统计 - 总订单数: {}, 销售额: {}, 退款支出: {}, 总收入: {}, 待取货: {}, 店内订单: {}, 待处理退款: {}", 
                totalOrderCount, totalSalesAmount, refundAmount, totalIncome, pendingPickup, inStoreOrders, pendingRefunds);
        
        stats.put("orderCount", totalOrderCount);
        stats.put("salesAmount", totalIncome); // 显示总收入（销售额-退款）
        stats.put("pendingPickup", pendingPickup);
        stats.put("pendingRefunds", pendingRefunds); // ✅ 添加待处理退款统计
        stats.put("inStoreOrders", inStoreOrders + cashierCount); // 收银台交易也算店内
        stats.put("cashierCount", cashierCount); // 单独显示收银台交易数
        stats.put("cashierAmount", cashierAmount); // 单独显示收银台金额
        stats.put("newMembers", 0); // 暂时固定为0，后续可扩展
        
        return stats;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order verifyPickupCode(String pickupCode, Long shopId) {
        // ✅ 优化：查询时直接加上 shop_id 条件，防止信息泄露
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("pickup_code", pickupCode)
               .eq("shop_id", shopId)           // ✅ 添加店铺ID验证
               .eq("order_status", 2);          // 只能核销已支付（待核销）的订单
        
        Order order = orderMapper.selectOne(wrapper);
        
        if (order == null) {
            throw new RuntimeException("取货码无效或不属于本店铺");
        }
        
        // 检查核销码有效期
        if (order.getPickupExpireTime() != null) {
            if (LocalDateTime.now().isAfter(order.getPickupExpireTime())) {
                throw new RuntimeException("核销码已过期，请联系客服");
            }
        }
        
        // 验证订单配送方式必须是到店自提
        if (order.getDeliveryType() == null || order.getDeliveryType() != 2) {
            throw new RuntimeException("该订单不是到店自提订单，无法核销");
        }
        
        // 更新订单状态为已完成
        order.setOrderStatus(4);
        order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        log.info("核销成功 - 店铺ID: {}, 取货码: {}, 订单号: {}", shopId, pickupCode, order.getOrderNo());
        
        // 📦 核销后上报发货信息给微信（自提模式）
        try {
            // 查询对应的支付订单获取transactionId和openid
            QueryWrapper<PaymentOrder> paymentWrapper = new QueryWrapper<>();
            paymentWrapper.eq("business_id", order.getId())
                         .eq("business_type", "ORDER")
                         .eq("payment_status", 1); // 已支付
            PaymentOrder paymentOrder = paymentOrderMapper.selectOne(paymentWrapper);
            
            if (paymentOrder != null && paymentOrder.getTransactionId() != null) {
                wxShippingService.uploadPickupShipping(
                    paymentOrder.getTransactionId(),
                    paymentOrder.getOpenid(),
                    "到店自提商品 - " + order.getOrderNo()
                );
                log.info("✅ 发货信息已上报微信: orderId={}, transactionId={}", 
                        order.getId(), paymentOrder.getTransactionId());
            } else {
                log.info("⚠️ 未找到支付订单或无transactionId，跳过发货信息上报: orderId={}", order.getId());
            }
        } catch (Exception e) {
            log.warn("⚠️ 发货信息上报失败，不影响核销业务: {}", e.getMessage());
        }
        
        return order;
    }
    
    @Override
    public Page<Order> getMerchantOrders(Long shopId, Integer status, Integer orderSource, String orderNo, Integer page, Integer pageSize) {
        log.info("📋 查询商户订单列表 - shopId: {}, status: {}, orderSource: {}, orderNo: {}, page: {}, pageSize: {}", 
                shopId, status, orderSource, orderNo, page, pageSize);
        
        Page<Order> orderPage = new Page<>(page, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        
        wrapper.eq(Order::getShopId, shopId);
        
        // 订单号搜索（模糊匹配）
        if (orderNo != null && !orderNo.trim().isEmpty()) {
            wrapper.like(Order::getOrderNo, orderNo.trim());
        }
        
        // ⚠️ 待付款(1)和已取消(5)订单只在「全部」Tab显示，其他Tab按状态过滤
        if (status != null) {
            wrapper.eq(Order::getOrderStatus, status);
        }
        
        if (orderSource != null) {
            wrapper.eq(Order::getOrderSource, orderSource);
        }
        
        wrapper.orderByDesc(Order::getCreateTime);
        
        Page<Order> result = orderMapper.selectPage(orderPage, wrapper);
        
        log.info("✅ 查询结果 - 总数: {}, 当前页: {}, 每页: {}", result.getTotal(), result.getCurrent(), result.getSize());
        
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createInStoreOrder(CashierDTO dto, Long shopId) {
        // 1. 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setShopId(shopId);
        order.setUserId(dto.getCustomerId() != null ? dto.getCustomerId() : 0L); // 0表示非会员
        order.setOrderSource(2); // 店内订单
        order.setPaymentType(dto.getPaymentType());
        
        // 2. 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemDTO item : dto.getItems()) {
            BigDecimal subtotal = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
        }
        
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount); // 暂时不考虑优惠
        order.setDiscountAmount(BigDecimal.ZERO);
        
        // 3. 设置订单状态（店内订单直接已支付、已完成）
        order.setOrderStatus(4); // 已完成
        order.setPayStatus(1); // 已支付
        order.setPayTime(LocalDateTime.now());
        order.setFinishTime(LocalDateTime.now());
        order.setRemark(dto.getRemark());
        
        orderMapper.insert(order);
        
        // 4. 创建订单商品项
        for (OrderItemDTO itemDTO : dto.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(itemDTO.getProductId());
            orderItem.setSkuId(itemDTO.getSkuId());
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setPrice(itemDTO.getPrice());
            orderItem.setSubtotal(itemDTO.getPrice().multiply(new BigDecimal(itemDTO.getQuantity())));
            
            // 获取商品名称
            if (itemDTO.getProductName() != null) {
                orderItem.setProductName(itemDTO.getProductName());
            } else {
                Product product = productMapper.selectById(itemDTO.getProductId());
                if (product != null) {
                    orderItem.setProductName(product.getProductName());
                }
            }
            
            orderItemMapper.insert(orderItem);
        }
        
        log.info("店内订单创建成功 - 店铺ID: {}, 订单号: {}, 金额: {}", shopId, order.getOrderNo(), order.getPayAmount());
        
        return order;
    }
    
    /**
     * 生成订单号（时间戳 + 随机数）
     */
    private String generateOrderNo() {
        return System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }
    
    @Override
    public Order getOrderById(Long orderId) {
        return orderMapper.selectById(orderId);
    }
    
    @Override
    public Order getOrderByNoAndShopId(String orderNo, Long shopId) {
        if (orderNo == null || shopId == null) {
            return null;
        }
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("order_no", orderNo.trim());
        wrapper.eq("shop_id", shopId);
        return orderMapper.selectOne(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliverOrder(Long orderId, Integer deliveryType, String pickupCode, 
                            String logisticsCompany, String trackingNumber, String remark) {
        
        log.info("订单发货 - orderId: {}, deliveryType: {}, pickupCode: {}", orderId, deliveryType, pickupCode);
        
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getOrderStatus() != 2) {
            throw new RuntimeException("订单状态不正确，无法发货");
        }
        
        // 设置发货信息
        if (deliveryType != null && deliveryType == 2) {
            // 自提模式：自动生成核销码（不再由前端提供）
            if (pickupCode == null || pickupCode.trim().isEmpty()) {
                pickupCode = generateUniquePickupCode(order.getOrderNo());
                log.info("自动生成核销码 - orderId: {}, pickupCode: {}", orderId, pickupCode);
            }
            
            // 验证核销码唯一性
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(Order::getPickupCode, pickupCode.trim())
                   .ne(Order::getId, orderId);
            Long count = orderMapper.selectCount(wrapper);
            if (count > 0) {
                throw new RuntimeException("核销码已存在，请重新生成");
            }
            
            order.setPickupCode(pickupCode.trim());
            order.setDeliveryType(2);
            // 自提订单状态仍为2（待取货）
        } else {
            // 快递配送：保存物流信息
            order.setLogisticsCompany(logisticsCompany);
            order.setLogisticsNo(trackingNumber);
            order.setDeliveryType(1);
            // 快递订单状态改为3（已发货）
            order.setOrderStatus(3);
            order.setDeliveryTime(LocalDateTime.now());
        }
        
        order.setRemark(remark);
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
        
        log.info("订单发货成功 - orderId: {}, pickupCode: {}", orderId, pickupCode);
    }
    
    /**
     * 生成唯一的核销码
     * 格式：TH + 时间戳后8位 + 订单号后4位 + 随机4位
     */
    private String generateUniquePickupCode(String orderNo) {
        int maxRetries = 5;
        for (int i = 0; i < maxRetries; i++) {
            String timestamp = String.valueOf(System.currentTimeMillis());
            String orderSuffix = orderNo.length() >= 4 ? orderNo.substring(orderNo.length() - 4) : orderNo;
            String random = String.format("%04d", new java.util.Random().nextInt(10000));
            String pickupCode = String.format("TH%s-%s-%s", 
                timestamp.substring(timestamp.length() - 8), 
                orderSuffix, 
                random);
            
            // 验证唯一性
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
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
    @Transactional(rollbackFor = Exception.class)
    public void finishOrder(Long orderId) {
        log.info("核销订单 - orderId: {}", orderId);
        
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 严格验证：只有已支付且有核销码的订单才能完成
        if (order.getOrderStatus() != 2) {
            throw new RuntimeException("订单状态不正确，只能核销待取货订单");
        }
        
        // 门店自提订单必须有核销码
        if (order.getDeliveryType() == 2) {
            if (order.getPickupCode() == null || order.getPickupCode().trim().isEmpty()) {
                throw new RuntimeException("该订单未生成核销码，请先发货");
            }
        }
        
        // 快递订单必须是已发货状态
        if (order.getDeliveryType() == 1 && order.getOrderStatus() != 3) {
            throw new RuntimeException("快递订单需先发货才能完成");
        }
        
        order.setOrderStatus(4); // 已完成
        order.setFinishTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
        
        log.info("订单核销成功 - orderId: {}, pickupCode: {}", orderId, order.getPickupCode());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, String reason) {
        log.info("取消订单 - orderId: {}, reason: {}", orderId, reason);
        
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getOrderStatus() != 1) {
            throw new RuntimeException("只能取消待支付订单");
        }
        
        // 1. ✅ 恢复商品库存
        QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
        itemWrapper.eq("order_id", orderId);
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        for (OrderItem item : orderItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                int newStock = product.getStock() + item.getQuantity();
                product.setStock(newStock);
                productMapper.updateById(product);
                log.info("✅ 商品库存恢复: productId={}, quantity={}, 新库存={}", 
                        product.getId(), item.getQuantity(), newStock);
            }
        }
        
        // 2. ✅ 释放已锁定的优惠券
        if (order.getCouponId() != null) {
            QueryWrapper<UserCoupon> couponWrapper = new QueryWrapper<>();
            couponWrapper.eq("coupon_id", order.getCouponId())
                         .eq("user_id", order.getUserId())
                         .eq("status", 3); // 已锁定
            UserCoupon lockedCoupon = userCouponMapper.selectOne(couponWrapper);
            if (lockedCoupon != null) {
                lockedCoupon.setStatus(0); // 恢复为未使用
                userCouponMapper.updateById(lockedCoupon);
                log.info("✅ 优惠券已释放: userCouponId={}, couponId={}", 
                        lockedCoupon.getId(), order.getCouponId());
            }
        }
        
        // 3. 更新订单状态
        order.setOrderStatus(5); // 已取消
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
        
        log.info("订单取消成功 - orderId: {}", orderId);
    }
    
    @Override
    public MerchantStatsVO getMerchantStats(Long shopId, String startDate, String endDate, String period) {
        // 确定时间范围
        LocalDateTime[] timeRange = parseTimeRange(period, startDate, endDate);
        LocalDateTime start = timeRange[0];
        LocalDateTime end = timeRange[1];
        
        log.info("查询商户统计数据 - shopId: {}, period: {}, start: {}, end: {}", shopId, period, start, end);
        
        MerchantStatsVO vo = new MerchantStatsVO();
        
        // 1. 核心业务指标
        BigDecimal salesAmount = getSalesAmount(shopId, start, end);  // 销售额（包含全额退款订单）
        BigDecimal refundAmount = getRefundAmount(shopId, start, end); // 退款支出
        BigDecimal totalIncome = salesAmount.subtract(refundAmount);   // 总收入 = 销售额 - 退款支出
        Long orderCount = getOrderCount(shopId, start, end);           // 订单数（净）
        
        vo.setSalesAmount(salesAmount);
        vo.setRefundAmount(refundAmount);
        vo.setTotalIncome(totalIncome);
        vo.setOrderCount(orderCount);
        vo.setAvgOrderAmount(calculateAvgOrderAmount(totalIncome, orderCount)); // 客单价基于总收入计算
        
        // 2. 增长指标（环比）
        LocalDateTime[] prevRange = getPrevTimeRange(period, start, end);
        BigDecimal prevSales = getSalesAmount(shopId, prevRange[0], prevRange[1]);
        Long prevOrders = getOrderCount(shopId, prevRange[0], prevRange[1]);
        vo.setSalesGrowth(calculateGrowth(vo.getSalesAmount(), prevSales));
        vo.setOrderGrowth(calculateGrowth(vo.getOrderCount(), prevOrders));
        // 增加具体增长数值
        vo.setSalesGrowthAmount(vo.getSalesAmount().subtract(prevSales));
        vo.setOrderGrowthCount(vo.getOrderCount() - prevOrders);
        
        // 3. 订单分析
        vo.setOrderStats(getOrderStats(shopId, start, end));
        
        // 4. 商品分析
        vo.setProductStats(getProductStats(shopId, start, end));
        
        // 5. 营销数据
        vo.setMarketingStats(getMarketingStats(shopId));
        
        // 6. 顾客分析
        vo.setCustomerStats(getCustomerStats(shopId, start, end));
        
        // 7. 财务概览
        vo.setFinanceStats(getFinanceStats(shopId, start, end));
        
        return vo;
    }
    
    /**
     * 解析时间范围
     */
    private LocalDateTime[] parseTimeRange(String period, String startDate, String endDate) {
        LocalDateTime start, end;
        LocalDateTime now = LocalDateTime.now();
        
        switch (period) {
            case "today":
                start = now.toLocalDate().atStartOfDay();
                end = now;
                break;
            case "week":
                start = now.toLocalDate().minusDays(6).atStartOfDay();
                end = now;
                break;
            case "month":
                start = now.toLocalDate().minusDays(29).atStartOfDay();
                end = now;
                break;
            default:
                if (startDate != null && endDate != null) {
                    start = LocalDateTime.parse(startDate + " 00:00:00", 
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    end = LocalDateTime.parse(endDate + " 23:59:59",
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } else {
                    start = now.toLocalDate().atStartOfDay();
                    end = now;
                }
        }
        
        return new LocalDateTime[]{start, end};
    }
    
    /**
     * 获取上一个时间范围（用于环比）
     */
    private LocalDateTime[] getPrevTimeRange(String period, LocalDateTime start, LocalDateTime end) {
        long days = java.time.Duration.between(start, end).toDays();
        LocalDateTime prevEnd = start.minusSeconds(1);
        LocalDateTime prevStart = prevEnd.minusDays(days);
        return new LocalDateTime[]{prevStart, prevEnd};
    }
    
    /**
     * 获取销售额（订单 + 收银台交易）
     * ✅ 销售额包含所有已支付订单（包括全额退款的订单）
     */
    private BigDecimal getSalesAmount(Long shopId, LocalDateTime start, LocalDateTime end) {
        log.info("📊 查询销售额 - shopId: {}, start: {}, end: {}", shopId, start, end);
        
        // 1. 订单销售额 - 所有已支付订单（包含全额退款的订单，排除已取消的）
        QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
        orderWrapper.eq("shop_id", shopId);
        orderWrapper.eq("pay_status", 1);  // ✅ 已支付
        orderWrapper.ge("create_time", start);
        orderWrapper.le("create_time", end);
        orderWrapper.ne("order_status", 5); // ✅ 排除已取消(5)，保留已退款(6)
        
        List<Order> orders = orderMapper.selectList(orderWrapper);
        log.info("📊 查询到订单数: {}", orders.size());
        
        BigDecimal orderAmount = orders.stream()
            .map(Order::getPayAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        log.info("📊 订单销售额: {}", orderAmount);
        
        // 2. 收银台交易金额
        QueryWrapper<MemberCardTransaction> cashierWrapper = new QueryWrapper<>();
        cashierWrapper.eq("shop_id", shopId);
        cashierWrapper.eq("transaction_type", 2); // 2=消费
        cashierWrapper.ge("created_at", start);
        cashierWrapper.le("created_at", end);
        
        List<MemberCardTransaction> cashierTxns = transactionMapper.selectList(cashierWrapper);
        BigDecimal cashierAmount = cashierTxns.stream()
            .map(MemberCardTransaction::getAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return orderAmount.add(cashierAmount);
    }
    
    /**
     * 获取退款金额
     * ✅ 修正：根据退款时间统计，而不是订单创建时间
     */
    private BigDecimal getRefundAmount(Long shopId, LocalDateTime start, LocalDateTime end) {
        // 查询refund表，根据实际退款时间统计
        QueryWrapper<Refund> refundWrapper = new QueryWrapper<>();
        refundWrapper.inSql("order_id", "SELECT id FROM `order` WHERE shop_id = " + shopId);
        refundWrapper.eq("status", 4); // 4-已退款（只统计已完成的退款）
        refundWrapper.ge("refund_time", start);
        refundWrapper.le("refund_time", end);
        
        List<Refund> refunds = refundMapper.selectList(refundWrapper);
        return refunds.stream()
            .map(Refund::getAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 获取订单数（净）- 剔除全额退款的订单
     */
    private Long getOrderCount(Long shopId, LocalDateTime start, LocalDateTime end) {
        // 1. 订单数 - 剔除全额退款(orderStatus=6)和已取消(orderStatus=5)的订单
        QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
        orderWrapper.eq("shop_id", shopId);
        orderWrapper.eq("pay_status", 1);  // ✅ 已支付
        orderWrapper.ge("create_time", start);
        orderWrapper.le("create_time", end);
        orderWrapper.notIn("order_status", Arrays.asList(5, 6)); // ✅ 排除已取消(5)和全额退款(6)
        
        Long orderCount = orderMapper.selectCount(orderWrapper);
        
        // 2. 收银台交易数
        QueryWrapper<MemberCardTransaction> cashierWrapper = new QueryWrapper<>();
        cashierWrapper.eq("shop_id", shopId);
        cashierWrapper.eq("transaction_type", 2); // 2=消费
        cashierWrapper.ge("created_at", start);
        cashierWrapper.le("created_at", end);
        
        Long cashierCount = transactionMapper.selectCount(cashierWrapper);
        
        return orderCount + cashierCount;
    }
    
    /**
     * 计算客单价
     */
    private BigDecimal calculateAvgOrderAmount(BigDecimal salesAmount, Long orderCount) {
        if (orderCount == 0) return BigDecimal.ZERO;
        return salesAmount.divide(new BigDecimal(orderCount), 2, RoundingMode.HALF_UP);
    }
    
    /**
     * 计算增长率
     */
    private Double calculateGrowth(Number current, Number prev) {
        if (prev == null || prev.doubleValue() == 0) return 0.0;
        double growth = (current.doubleValue() - prev.doubleValue()) / prev.doubleValue() * 100;
        return Math.round(growth * 100.0) / 100.0;
    }
    
    /**
     * 获取订单统计
     * ✅ 使用 pay_status=1 判断已支付，使用 create_time 统计时间范围
     */
    private MerchantStatsVO.OrderStats getOrderStats(Long shopId, LocalDateTime start, LocalDateTime end) {
        MerchantStatsVO.OrderStats stats = new MerchantStatsVO.OrderStats();
        
        // ✅ 查询时间段内已支付且未取消的订单（包含退款订单）
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("shop_id", shopId);
        wrapper.eq("pay_status", 1);  // ✅ 已支付
        wrapper.ge("create_time", start);
        wrapper.le("create_time", end);
        wrapper.ne("order_status", 5); // ✅ 排除已取消(5)，保留退款订单(6)
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        // 待发货：已支付(status=2)且未发货，门店自提订单没有pickupCode，快递订单没有物流号
        stats.setPendingOrders(orders.stream()
            .filter(o -> o.getOrderStatus() == 2 && 
                (o.getPickupCode() == null || o.getPickupCode().isEmpty()) &&
                (o.getTrackingNumber() == null || o.getTrackingNumber().isEmpty()))
            .count());
        
        // 待取货：门店自提订单(deliveryType=2)，已发货但未完成（有pickupCode，status=2或3）
        stats.setPendingPickupOrders(orders.stream()
            .filter(o -> o.getDeliveryType() != null && o.getDeliveryType() == 2 &&
                o.getPickupCode() != null && !o.getPickupCode().isEmpty() &&
                (o.getOrderStatus() == 2 || o.getOrderStatus() == 3))
            .count());
        
        // 已发货：快递订单(deliveryType=1)，有物流号，status=3
        stats.setShippedOrders(orders.stream()
            .filter(o -> o.getOrderStatus() == 3 && 
                (o.getDeliveryType() == null || o.getDeliveryType() == 1))
            .count());
        
        stats.setCompletedOrders(orders.stream().filter(o -> o.getOrderStatus() == 4).count());
        
        // ✅ 退款中：查询时间段内有待审核或已同意退款申请的订单数
        QueryWrapper<Refund> refundingWrapper = new QueryWrapper<>();
        refundingWrapper.inSql("order_id", "SELECT id FROM `order` WHERE shop_id = " + shopId + 
            " AND pay_status = 1 AND create_time >= '" + start + "' AND create_time <= '" + end + "'");
        refundingWrapper.in("status", Arrays.asList(1, 2)); // 1-待审核, 2-已同意
        Long refundingCount = refundMapper.selectCount(refundingWrapper);
        stats.setRefundOrders(refundingCount);
        
        // ✅ 线上订单：已支付的线上订单（包含退款订单）
        // 查询所有线上订单（包括退款的）
        QueryWrapper<Order> onlineWrapper = new QueryWrapper<>();
        onlineWrapper.eq("shop_id", shopId);
        onlineWrapper.eq("pay_status", 1);
        onlineWrapper.ge("create_time", start);
        onlineWrapper.le("create_time", end);
        onlineWrapper.ne("order_status", 5); // 排除已取消
        onlineWrapper.and(w -> w.isNull("order_source").or().eq("order_source", 1));
        Long onlineOrderCount = orderMapper.selectCount(onlineWrapper);
        stats.setOnlineOrders(onlineOrderCount);
        
        // ✅ 线下订单 = 订单表中的店内订单 + 收银台交易
        long offlineOrderCount = orders.stream().filter(o -> o.getOrderSource() != null && o.getOrderSource() == 2).count();
        
        // 收银台交易数
        QueryWrapper<MemberCardTransaction> cashierWrapper = new QueryWrapper<>();
        cashierWrapper.eq("shop_id", shopId);
        cashierWrapper.eq("transaction_type", 2); // 2=消费
        cashierWrapper.ge("created_at", start);
        cashierWrapper.le("created_at", end);
        Long cashierCount = transactionMapper.selectCount(cashierWrapper);
        
        stats.setOfflineOrders(offlineOrderCount + cashierCount);
        
        return stats;
    }
    
    /**
     * 获取商品统计
     * ✅ 使用 pay_status=1 判断已支付，使用 create_time 统计时间范围
     */
    private MerchantStatsVO.ProductStats getProductStats(Long shopId, LocalDateTime start, LocalDateTime end) {
        MerchantStatsVO.ProductStats stats = new MerchantStatsVO.ProductStats();
        
        try {
            // ✅ 查询时间段内已支付且未退款的订单
            QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("shop_id", shopId);
            orderWrapper.eq("pay_status", 1);  // ✅ 已支付
            orderWrapper.ge("create_time", start);
            orderWrapper.le("create_time", end);
            orderWrapper.notIn("order_status", Arrays.asList(5, 6)); // ✅ 排除已取消(5)和已退款(6)
            
            List<Order> orders = orderMapper.selectList(orderWrapper);
            List<Long> orderIds = orders.stream().map(Order::getId).collect(java.util.stream.Collectors.toList());
            
            if (!orderIds.isEmpty()) {
                QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
                itemWrapper.in("order_id", orderIds);
                List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
                
                // 按商品ID分组统计
                Map<Long, MerchantStatsVO.HotProduct> productSalesMap = new HashMap<>();
                
                for (OrderItem item : orderItems) {
                    Long productId = item.getProductId();
                    MerchantStatsVO.HotProduct hotProduct = productSalesMap.computeIfAbsent(productId, 
                        k -> {
                            MerchantStatsVO.HotProduct hp = new MerchantStatsVO.HotProduct();
                            hp.setProductId(productId);
                            hp.setProductName(item.getProductName());
                            hp.setProductImage(item.getProductImage());
                            hp.setSalesCount(0L);
                            hp.setSalesAmount(BigDecimal.ZERO);
                            return hp;
                        });
                    
                    // 累加销量和销售额
                    hotProduct.setSalesCount(hotProduct.getSalesCount() + item.getQuantity());
                    BigDecimal itemSales = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
                    hotProduct.setSalesAmount(hotProduct.getSalesAmount().add(itemSales));
                }
                
                // 按销量排序，取TOP5
                List<MerchantStatsVO.HotProduct> hotProducts = productSalesMap.values().stream()
                    .sorted((a, b) -> Long.compare(b.getSalesCount(), a.getSalesCount()))
                    .limit(5)
                    .collect(java.util.stream.Collectors.toList());
                
                stats.setHotProducts(hotProducts);
            } else {
                stats.setHotProducts(new ArrayList<>());
            }
            
            // 商品总数
            QueryWrapper<Product> productWrapper = new QueryWrapper<>();
            productWrapper.eq("shop_id", shopId);
            productWrapper.eq("deleted", 0);
            stats.setTotalProducts(productMapper.selectCount(productWrapper));
            
            // 低库存商品数（库存小于10）
            QueryWrapper<Product> lowStockWrapper = new QueryWrapper<>();
            lowStockWrapper.eq("shop_id", shopId);
            lowStockWrapper.eq("deleted", 0);
            lowStockWrapper.lt("stock", 10);
            stats.setLowStockCount(productMapper.selectCount(lowStockWrapper));
            
        } catch (Exception e) {
            log.error("查询商品统计失败", e);
            stats.setHotProducts(new ArrayList<>());
            stats.setTotalProducts(0L);
            stats.setLowStockCount(0L);
        }
        
        return stats;
    }
    
    /**
     * 获取营销统计
     */
    private MerchantStatsVO.MarketingStats getMarketingStats(Long shopId) {
        MerchantStatsVO.MarketingStats stats = new MerchantStatsVO.MarketingStats();
        
        // 优惠券统计
        try {
            QueryWrapper<Coupon> couponWrapper = new QueryWrapper<>();
            couponWrapper.eq("shop_id", shopId);
            
            List<Coupon> allCoupons = couponService.list(couponWrapper);
            stats.setTotalCoupons((long) allCoupons.size());
            
            // 已上架的优惠券
            long activeCoupons = allCoupons.stream()
                .filter(c -> c.getStatus() != null && c.getStatus() == 1)
                .count();
            stats.setActiveCoupons(activeCoupons);
            
            // 已领取总数
            long receivedCount = allCoupons.stream()
                .mapToLong(c -> c.getReceivedCount() != null ? c.getReceivedCount() : 0)
                .sum();
            stats.setReceivedCount(receivedCount);
            
            // 已使用总数
            long usedCount = allCoupons.stream()
                .mapToLong(c -> c.getUsedCount() != null ? c.getUsedCount() : 0)
                .sum();
            stats.setUsedCount(usedCount);
            
            // 计算核销率（已使用/已领取 * 100）
            if (receivedCount > 0) {
                double redemptionRate = (double) usedCount / receivedCount * 100;
                stats.setRedemptionRate(Math.round(redemptionRate * 100.0) / 100.0);
            } else {
                stats.setRedemptionRate(0.0);
            }
        } catch (Exception e) {
            log.error("查询优惠券统计失败", e);
            stats.setTotalCoupons(0L);
            stats.setActiveCoupons(0L);
            stats.setReceivedCount(0L);
            stats.setUsedCount(0L);
            stats.setRedemptionRate(0.0);
        }
        
        // 喵街好价统计
        try {
            QueryWrapper<GoodPrice> goodPriceWrapper = new QueryWrapper<>();
            goodPriceWrapper.eq("shop_id", shopId);
            
            List<GoodPrice> allGoodPrices = goodPriceService.list(goodPriceWrapper);
            stats.setTotalGoodPrice((long) allGoodPrices.size());
            
            // 上架中的喵街好价
            long activeGoodPrice = allGoodPrices.stream()
                .filter(gp -> gp.getStatus() != null && gp.getStatus() == 1)
                .count();
            stats.setActiveGoodPrice(activeGoodPrice);
            
            // 总销量
            long soldCount = allGoodPrices.stream()
                .mapToLong(gp -> gp.getTotalSold() != null ? gp.getTotalSold() : 0)
                .sum();
            stats.setSoldCount(soldCount);
            
            // 计算转化率（总销量/总库存 * 100）
            long totalStock = allGoodPrices.stream()
                .mapToLong(gp -> gp.getStock() != null ? gp.getStock() : 0)
                .sum();
            if (totalStock + soldCount > 0) {
                double conversionRate = (double) soldCount / (totalStock + soldCount) * 100;
                stats.setConversionRate(Math.round(conversionRate * 100.0) / 100.0);
            } else {
                stats.setConversionRate(0.0);
            }
        } catch (Exception e) {
            log.error("查询喵街好价统计失败", e);
            stats.setTotalGoodPrice(0L);
            stats.setActiveGoodPrice(0L);
            stats.setSoldCount(0L);
            stats.setConversionRate(0.0);
        }
        
        return stats;
    }
    
    /**
     * 获取顾客统计（订单 + 收银台交易）
     * ✅ 排除全额退款订单，金额显示净金额
     */
    private MerchantStatsVO.CustomerStats getCustomerStats(Long shopId, LocalDateTime start, LocalDateTime end) {
        MerchantStatsVO.CustomerStats stats = new MerchantStatsVO.CustomerStats();
        
        try {
            log.info("👥 开始查询顾客统计 - shopId: {}, start: {}, end: {}", shopId, start, end);
            
            // 1. ✅ 查询时间段内已支付且未退款的订单（排除全额退款）
            QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("shop_id", shopId);
            orderWrapper.eq("pay_status", 1);  // ✅ 已支付
            orderWrapper.ge("create_time", start);
            orderWrapper.le("create_time", end);
            orderWrapper.notIn("order_status", Arrays.asList(5, 6)); // ✅ 排除已取消(5)和全额退款(6)
            
            List<Order> orders = orderMapper.selectList(orderWrapper);
            log.info("📋 查询到有效订单数: {}", orders.size());
            
            // 2. 查询时间段内的收银台交易
            QueryWrapper<MemberCardTransaction> cashierWrapper = new QueryWrapper<>();
            cashierWrapper.eq("shop_id", shopId);
            cashierWrapper.eq("transaction_type", 2); // 消费
            cashierWrapper.ge("created_at", start);
            cashierWrapper.le("created_at", end);
            
            List<MemberCardTransaction> cashierTxns = transactionMapper.selectList(cashierWrapper);
            log.info("💳 查询到收银交易数: {}", cashierTxns.size());
            
            // 3. 合并用户ID（订单 + 收银交易）
            Set<Long> userIds = new HashSet<>();
            
            // 从有效订单获取用户ID（不包含全额退款的）
            userIds.addAll(orders.stream()
                .map(Order::getUserId)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet()));
            
            // 从收银交易获取用户ID
            userIds.addAll(cashierTxns.stream()
                .map(MemberCardTransaction::getUserId)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet()));
            
            log.info("👥 总用户数: {}", userIds.size());
            
            if (userIds.isEmpty()) {
                log.warn("⚠️ 没有找到任何用户数据");
                return stats;
            }
            
            // 统计新客户（本时间段内首次在本店消费，检查订单+收银历史）
            long newCustomers = 0;
            for (Long userId : userIds) {
                // ✅ 检查订单历史（排除全额退款）
                QueryWrapper<Order> orderHistoryWrapper = new QueryWrapper<>();
                orderHistoryWrapper.eq("shop_id", shopId);
                orderHistoryWrapper.eq("user_id", userId);
                orderHistoryWrapper.eq("pay_status", 1);  // ✅ 已支付
                orderHistoryWrapper.lt("create_time", start);  // ✅ 按创建时间
                orderHistoryWrapper.notIn("order_status", Arrays.asList(5, 6)); // 排除已取消和退款
                Long orderHistoryCount = orderMapper.selectCount(orderHistoryWrapper);
                
                // 检查收银历史
                QueryWrapper<MemberCardTransaction> cashierHistoryWrapper = new QueryWrapper<>();
                cashierHistoryWrapper.eq("shop_id", shopId);
                cashierHistoryWrapper.eq("user_id", userId);
                cashierHistoryWrapper.eq("transaction_type", 2);
                cashierHistoryWrapper.lt("created_at", start);
                Long cashierHistoryCount = transactionMapper.selectCount(cashierHistoryWrapper);
                
                if (orderHistoryCount == 0 && cashierHistoryCount == 0) {
                    newCustomers++;
                }
            }
            stats.setNewCustomers(newCustomers);
            log.info("✨ 新客户数: {}", newCustomers);
            
            // 统计复购客户（本时间段内消费2次及以上，含订单+收银，不含退款）
            Map<Long, Long> userTxnCounts = new HashMap<>();
            // 统计有效订单（不含退款）
            for (Order order : orders) {
                if (order.getUserId() != null) {
                    userTxnCounts.merge(order.getUserId(), 1L, Long::sum);
                }
            }
            // 统计收银交易
            for (MemberCardTransaction txn : cashierTxns) {
                if (txn.getUserId() != null) {
                    userTxnCounts.merge(txn.getUserId(), 1L, Long::sum);
                }
            }
            
            long repeatCustomers = userTxnCounts.values().stream()
                .filter(count -> count >= 2)
                .count();
            stats.setRepeatCustomers(repeatCustomers);
            log.info("🔁 复购客户数: {}", repeatCustomers);
            
            // 复购率
            double repeatRate = userIds.size() > 0 ? (double) repeatCustomers / userIds.size() * 100 : 0;
            stats.setRepeatRate(Math.round(repeatRate * 100.0) / 100.0);
            log.info("📊 复购率: {}%", stats.getRepeatRate());
            
            // 会员 vs 非会员统计
            // 所有在member_user表中的用户都是会员
            Set<Long> memberUserIds = new HashSet<>();
            if (!userIds.isEmpty()) {
                QueryWrapper<MemberUser> memberWrapper = new QueryWrapper<>();
                memberWrapper.in("id", userIds);
                
                List<MemberUser> members = userMapper.selectList(memberWrapper);
                memberUserIds = members.stream()
                    .map(MemberUser::getId)
                    .collect(java.util.stream.Collectors.toSet());
            }
            
            // 分组统计会员和非会员（使用有效订单，不含退款）
            long memberOrderCount = 0;
            long nonMemberOrderCount = 0;
            BigDecimal memberSales = BigDecimal.ZERO;
            BigDecimal nonMemberSales = BigDecimal.ZERO;
            
            // 统计有效订单（不含退款）
            for (Order order : orders) {
                if (order.getUserId() != null && memberUserIds.contains(order.getUserId())) {
                    memberOrderCount++;
                    if (order.getPayAmount() != null) {
                        memberSales = memberSales.add(order.getPayAmount());
                    }
                } else {
                    nonMemberOrderCount++;
                    if (order.getPayAmount() != null) {
                        nonMemberSales = nonMemberSales.add(order.getPayAmount());
                    }
                }
            }
            
            // 统计收银台交易（会员卡消费都是会员）
            for (MemberCardTransaction txn : cashierTxns) {
                memberOrderCount++;
                if (txn.getAmount() != null) {
                    memberSales = memberSales.add(txn.getAmount());
                }
            }
            
            long totalTxnCount = memberOrderCount + nonMemberOrderCount;
            
            // 会员统计
            stats.setMemberOrderCount(memberOrderCount);
            stats.setMemberSalesAmount(memberSales);
            stats.setMemberAvgAmount(
                memberOrderCount > 0 
                ? memberSales.divide(new BigDecimal(memberOrderCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO
            );
            
            // 非会员统计
            stats.setNonMemberOrderCount(nonMemberOrderCount);
            stats.setNonMemberSalesAmount(nonMemberSales);
            stats.setNonMemberAvgAmount(
                nonMemberOrderCount > 0
                ? nonMemberSales.divide(new BigDecimal(nonMemberOrderCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO
            );
            
            // 会员订单占比
            double memberRatio = totalTxnCount > 0 
                ? (double) memberOrderCount / totalTxnCount * 100 
                : 0;
            stats.setMemberRatio(Math.round(memberRatio * 100.0) / 100.0);
            
        } catch (Exception e) {
            log.error("⚠️ 查询顾客统计失败", e);
        }
        
        return stats;
    }
    
    /**
     * 获取财务统计
     * ✅ 使用 pay_status=1 判断已支付，使用 create_time 统计时间范围
     */
    private MerchantStatsVO.FinanceStats getFinanceStats(Long shopId, LocalDateTime start, LocalDateTime end) {
        MerchantStatsVO.FinanceStats stats = new MerchantStatsVO.FinanceStats();
        
        try {
            // 1. 查询时间段内已支付的订单（包括已取消/已退款的）
            QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("shop_id", shopId);
            orderWrapper.eq("pay_status", 1);  // ✅ 已支付
            orderWrapper.ge("create_time", start);
            orderWrapper.le("create_time", end);
            // ✅ 不排除已取消订单
            
            List<Order> allOrders = orderMapper.selectList(orderWrapper);
            
            // 订单收入
            BigDecimal orderIncome = allOrders.stream()
                .map(Order::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // 2. 查询收银台交易
            QueryWrapper<MemberCardTransaction> cashierWrapper = new QueryWrapper<>();
            cashierWrapper.eq("shop_id", shopId);
            cashierWrapper.eq("transaction_type", 2); // 2=消费
            cashierWrapper.ge("created_at", start);
            cashierWrapper.le("created_at", end);
            
            List<MemberCardTransaction> cashierTxns = transactionMapper.selectList(cashierWrapper);
            
            BigDecimal cashierIncome = cashierTxns.stream()
                .map(MemberCardTransaction::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // ✅ 总订单数 = 有效订单数（已支付/已发货/已完成）+ 收银交易数
            stats.setTotalOrders((long) allOrders.size() + cashierTxns.size());
            
            // 总收入 = 订单收入 + 收银收入
            BigDecimal totalIncome = orderIncome.add(cashierIncome);
            stats.setTotalIncome(totalIncome);
            
            // 查询退款金额
            QueryWrapper<Refund> refundWrapper = new QueryWrapper<>();
            refundWrapper.inSql("order_id", "SELECT id FROM `order` WHERE shop_id = " + shopId);
            refundWrapper.ge("create_time", start);
            refundWrapper.le("create_time", end);
            refundWrapper.eq("status", 4); // 已退款状态
            
            List<Refund> refunds = refundMapper.selectList(refundWrapper);
            
            // 退款订单数
            stats.setRefundOrders((long) refunds.size());
            
            // 退款金额
            BigDecimal refundAmount = refunds.stream()
                .map(Refund::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.setRefundAmount(refundAmount);
            
            // 净收入 = 总收入 - 退款金额
            BigDecimal netIncome = totalIncome.subtract(refundAmount);
            stats.setNetIncome(netIncome);
            
            // 平台服务费（目前设为0，后期可配置）
            BigDecimal serviceFee = BigDecimal.ZERO;
            stats.setServiceFee(serviceFee);
            
            // 实际到账 = 净收入 - 服务费
            stats.setActualIncome(netIncome.subtract(serviceFee));
            
            // 退款率
            if (stats.getTotalOrders() > 0) {
                double refundRate = (double) stats.getRefundOrders() / stats.getTotalOrders() * 100;
                stats.setRefundRate(Math.round(refundRate * 100.0) / 100.0);
            }
            
        } catch (Exception e) {
            log.error("查询财务统计失败", e);
        }
        
        return stats;
    }
    
    // ==================== 收银相关方法 ====================
    
    @Override
    public Map<String, Object> scanCustomerCard(String code) {
        log.info("扫描顾客会员卡: code={}", code);
        
        try {
            String cardNo = code;
            
            // 尝试解析二维码JSON
            if (code.startsWith("{")) {
                try {
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    Map<String, Object> qrData = mapper.readValue(code, Map.class);
                    cardNo = (String) qrData.get("cardNo");
                } catch (Exception e) {
                    log.warn("解析二维码失败，使用原始code作为卡号");
                }
            }
            
            // 提取卡号（去除时间戳）：格式为 MC202511240054333129_1765872451691
            if (cardNo.contains("_")) {
                String[] parts = cardNo.split("_");
                cardNo = parts[0]; // 只取下划线前的卡号部分
                log.info("提取卡号: {} -> {}", code, cardNo);
            }
            
            // 查询会员卡
            QueryWrapper<MemberCard> wrapper = new QueryWrapper<>();
            wrapper.eq("card_no", cardNo);
            MemberCard card = memberCardMapper.selectOne(wrapper);
            
            if (card == null) {
                throw new RuntimeException("未找到会员卡");
            }
            
            if (card.getStatus() != 1) {
                throw new RuntimeException("会员卡状态异常");
            }
            
            // 查询用户信息
            MemberUser user = userMapper.selectById(card.getUserId());
            
            // 组装返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("userId", card.getUserId());
            result.put("cardNo", card.getCardNo());
            result.put("cardId", card.getId());
            result.put("balance", card.getBalance());
            result.put("cardType", card.getCardType());
            result.put("level", getMemberLevel(card.getCardType()));
            
            if (user != null) {
                result.put("nickname", user.getNickname());
                result.put("avatarUrl", user.getAvatarUrl());
                result.put("phone", user.getPhone());
            }
            
            return result;
        } catch (Exception e) {
            log.error("扫描会员卡失败", e);
            throw new RuntimeException("扫描会员卡失败: " + e.getMessage());
        }
    }
    
    private String getMemberLevel(Integer cardType) {
        if (cardType == null) return "普通会员";
        switch (cardType) {
            case 1: return "普通会员";
            case 2: return "VIP会员";
            case 3: return "钻石会员";
            default: return "普通会员";
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cardPay(Long customerId, BigDecimal amount, Long shopId, String shopName, String remark) {
        log.info("会员卡收款: customerId={}, amount={}, shopId={}", customerId, amount, shopId);
        
        try {
            // 调用会员卡消费接口
            // 确保备注中包含"收银"关键字，便于后台管理系统筛选
            String remarkSuffix = (remark != null && !remark.isEmpty()) ? "-" + remark : "";
            String finalRemark = "店内收银-会员卡-" + shopName + remarkSuffix;
            String transactionNo = memberCardService.consume(customerId, amount, null, finalRemark);
            
            // 更新交易记录的店铺信息
            QueryWrapper<MemberCardTransaction> wrapper = new QueryWrapper<>();
            wrapper.eq("transaction_no", transactionNo);
            MemberCardTransaction transaction = transactionMapper.selectOne(wrapper);
            if (transaction != null) {
                transaction.setShopId(shopId);
                transaction.setShopName(shopName);
                transactionMapper.updateById(transaction);
            }
            
            // ✅ 实时转账给商户
            String wxTransferNo = null;
            try {
                // 获取顾客昵称
                MemberUser customer = userMapper.selectById(customerId);
                String customerNickname = customer != null ? customer.getNickname() : "未知用户";
                
                // 获取商户用户信息（需要openid）
                MemberUser merchantUser = userMapper.selectOne(
                    new QueryWrapper<MemberUser>().eq("shop_id", shopId)
                );
                
                if (merchantUser != null && merchantUser.getOpenid() != null) {
                    // 确保商户有结算账户
                    settlementService.getOrCreateAccount(shopId, merchantUser.getId());
                    
                    // 🔥 立即调用微信商家转账，将收入转到商户微信零钱
                    String outDetailNo = "ST" + transactionNo;  // 使用交易号作为转账唯一标识
                    wxTransferNo = wxTransferService.transferToBalance(
                        outDetailNo, 
                        merchantUser.getOpenid(), 
                        amount, 
                        "店内消费收入-" + shopName
                    );
                    log.info("💰 实时转账成功 - shopId: {}, amount: {}, wxTransferNo: {}", shopId, amount, wxTransferNo);
                    
                    // 记录收入流水
                    settlementService.recordIncome(
                        shopId, 
                        amount, 
                        customerId, 
                        customerNickname, 
                        "CARD", 
                        null,  // orderId
                        transaction != null ? transaction.getId() : null,  // cashierRecordId
                        "实时转账成功-" + wxTransferNo
                    );
                } else {
                    log.warn("⚠️ 商户openid不存在，无法实时转账 - shopId: {}", shopId);
                    // 仍然记录待结算，等待商户绑定openid后手动提现
                    if (merchantUser != null) {
                        settlementService.getOrCreateAccount(shopId, merchantUser.getId());
                        settlementService.recordIncome(
                            shopId, amount, customerId, customerNickname, "CARD", 
                            null, transaction != null ? transaction.getId() : null,
                            "待转账(商户未绑定微信)"
                        );
                    }
                }
            } catch (Exception e) {
                // 转账失败不影响收款本身，记录日志并通知
                log.error("⚠️ 实时转账失败，但收款已成功 - shopId: {}, error: {}", shopId, e.getMessage());
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("transactionNo", transactionNo);
            result.put("amount", amount);
            result.put("paymentMethod", "CARD");
            result.put("message", wxTransferNo != null ? "收款成功，已转入商户零钱" : "会员卡收款成功");
            result.put("transferred", wxTransferNo != null);  // 是否已转账
            result.put("transferNo", wxTransferNo);  // 转账单号
            result.put("time", LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            return result;
        } catch (Exception e) {
            log.error("会员卡收款失败", e);
            throw new RuntimeException("会员卡收款失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cashPay(BigDecimal amount, String paymentMethod, Long shopId, String shopName, String remark) {
        log.info("现金/微信收款: amount={}, paymentMethod={}, shopId={}", amount, paymentMethod, shopId);
        
        try {
            // 生成交易流水号
            String transactionNo = paymentMethod + System.currentTimeMillis() + (int)(Math.random() * 1000);
            
            // 创建交易记录（不关联会员卡，仅记录流水）
            MemberCardTransaction transaction = new MemberCardTransaction();
            transaction.setTransactionNo(transactionNo);
            transaction.setCardId(0L); // 无会员卡
            transaction.setUserId(0L); // 无会员
            transaction.setTransactionType(2); // 消费
            transaction.setAmount(amount);
            transaction.setBalanceBefore(BigDecimal.ZERO);
            transaction.setBalanceAfter(BigDecimal.ZERO);
            transaction.setPaymentMethod(paymentMethod);
            transaction.setShopId(shopId);
            transaction.setShopName(shopName);
            // 确保备注中包含"收银"关键字，便于后台管理系统筛选
            String remarkSuffix = (remark != null && !remark.isEmpty()) ? "-" + remark : "";
            transaction.setRemark("店内收银-" + paymentMethod + "-" + shopName + remarkSuffix);
            transaction.setCreatedAt(LocalDateTime.now());
            
            transactionMapper.insert(transaction);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("transactionNo", transactionNo);
            result.put("amount", amount);
            result.put("paymentMethod", paymentMethod);
            result.put("message", paymentMethod.equals("WECHAT") ? "微信收款成功" : "现金收款成功");
            result.put("time", LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            return result;
        } catch (Exception e) {
            log.error("现金/微信收款失败", e);
            throw new RuntimeException("收款失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getCashierRecords(Long shopId, String startDate, String endDate, Integer page, Integer pageSize) {
        log.info("获取收银记录: shopId={}, startDate={}, endDate={}", shopId, startDate, endDate);
        
        try {
            QueryWrapper<MemberCardTransaction> wrapper = new QueryWrapper<>();
            wrapper.eq("shop_id", shopId);
            wrapper.eq("transaction_type", 2); // 消费类型
            
            // 处理日期查询
            if (startDate != null && !startDate.isEmpty()) {
                LocalDateTime startDateTime = LocalDate.parse(startDate).atStartOfDay();
                wrapper.ge("created_at", startDateTime);
            }
            if (endDate != null && !endDate.isEmpty()) {
                LocalDateTime endDateTime = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
                wrapper.lt("created_at", endDateTime);
            }
            
            wrapper.orderByDesc("created_at");
            
            // 分页查询
            Page<MemberCardTransaction> pageParam = new Page<>(page, pageSize);
            Page<MemberCardTransaction> result = transactionMapper.selectPage(pageParam, wrapper);
            
            // 组装返回数据
            List<Map<String, Object>> records = new ArrayList<>();
            for (MemberCardTransaction trans : result.getRecords()) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", trans.getId());
                record.put("transactionNo", trans.getTransactionNo());
                record.put("amount", trans.getAmount());
                record.put("paymentMethod", trans.getPaymentMethod());
                record.put("remark", trans.getRemark());
                record.put("createdAt", trans.getCreatedAt() != null ? 
                    trans.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
                
                // 如果有关联会员卡，获取卡号
                if (trans.getCardId() != null && trans.getCardId() > 0) {
                    MemberCard card = memberCardMapper.selectById(trans.getCardId());
                    if (card != null) {
                        record.put("cardNo", card.getCardNo());
                    }
                }
                
                // 如果有关联用户，获取用户信息
                if (trans.getUserId() != null && trans.getUserId() > 0) {
                    MemberUser user = userMapper.selectById(trans.getUserId());
                    if (user != null) {
                        record.put("customerName", user.getNickname());
                    }
                }
                
                records.add(record);
            }
            
            // 统计数据
            BigDecimal totalAmount = records.stream()
                .map(r -> (BigDecimal) r.get("amount"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> response = new HashMap<>();
            response.put("records", records);
            response.put("total", result.getTotal());
            response.put("totalAmount", totalAmount);
            
            return response;
        } catch (Exception e) {
            log.error("获取收银记录失败", e);
            throw new RuntimeException("获取收银记录失败: " + e.getMessage());
        }
    }
    
    @Override
    public long countOrdersByShopAndOrderId(Long shopId, Long orderId) {
        if (shopId == null || orderId == null) {
            return 0;
        }
        
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("id", orderId);
        wrapper.eq("shop_id", shopId);
        
        return orderMapper.selectCount(wrapper);
    }
}
