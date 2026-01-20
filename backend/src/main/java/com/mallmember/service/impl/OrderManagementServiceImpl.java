package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.dto.CreateOrderDTO;
import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import com.mallmember.service.IOrderManagementService;
import com.mallmember.service.IUserCouponService;
import com.mallmember.service.MemberCardService;
import com.mallmember.service.PointsService;
import com.mallmember.util.OrderNoGenerator;
import com.mallmember.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单管理服务实现
 */
@Slf4j
@Service
public class OrderManagementServiceImpl implements IOrderManagementService {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    
    @Autowired
    private RefundMapper refundMapper;
    
    @Autowired
    private UserAddressMapper userAddressMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private UserCouponMapper userCouponMapper;
    
    @Autowired
    private CouponMapper couponMapper;
    
    @Autowired
    private IUserCouponService userCouponService;
    
    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired
    private OrderLogMapper orderLogMapper;
    
    @Autowired
    private ShopMapper shopMapper;
    
    @Autowired
    private PointsService pointsService;
    
    @Autowired
    private MemberUserMapper memberUserMapper;
    
    @Autowired
    private GoodPriceMapper goodPriceMapper;
    
    @Autowired
    private PaymentOrderMapper paymentOrderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(CreateOrderDTO dto, Long userId) {
        log.info("创建订单: userId={}, addressId={}, deliveryType={}", userId, dto.getAddressId(), dto.getDeliveryType());
        
        // 1. 验证收货地址（门店自提不需要地址）
        UserAddress address = null;
        if (dto.getDeliveryType() != null && dto.getDeliveryType() == 1) {
            // 快递配送，需要验证地址
            address = userAddressMapper.selectById(dto.getAddressId());
            if (address == null || !address.getUserId().equals(userId)) {
                throw new RuntimeException("收货地址不存在");
            }
        } else if (dto.getDeliveryType() == null || dto.getDeliveryType() == 2) {
            // 门店自提，不需要地址
            log.info("门店自提订单，无需验证收货地址");
        }
        
        // 2. 获取订单商品
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        if (dto.getCartIds() != null && !dto.getCartIds().isEmpty()) {
            // 从购物车创建订单
            List<ShoppingCart> cartList = shoppingCartMapper.selectBatchIds(dto.getCartIds());
            for (ShoppingCart cart : cartList) {
                if (!cart.getUserId().equals(userId)) {
                    throw new RuntimeException("购物车数据异常");
                }
                
                Product product = productMapper.selectById(cart.getProductId());
                if (product == null || product.getStatus() != 1) {
                    throw new RuntimeException("商品不存在或已下架: " + (product != null ? product.getName() : ""));
                }
                
                if (product.getStock() < cart.getQuantity()) {
                    throw new RuntimeException("商品库存不足: " + product.getName());
                }
                
                OrderItem item = new OrderItem();
                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setProductImage(product.getImage());
                item.setPrice(product.getPrice());
                item.setQuantity(cart.getQuantity());
                item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
                
                orderItems.add(item);
                totalAmount = totalAmount.add(item.getSubtotal());
            }
        } else if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            // 直接购买
            for (CreateOrderDTO.OrderItemDTO itemDTO : dto.getItems()) {
                Product product = productMapper.selectById(itemDTO.getProductId());
                if (product == null || product.getStatus() != 1) {
                    throw new RuntimeException("商品不存在或已下架");
                }
                
                if (product.getStock() < itemDTO.getQuantity()) {
                    throw new RuntimeException("商品库存不足: " + product.getName());
                }
                
                // ✅ 检查是否有喵街好价活动价，优先使用活动价
                BigDecimal actualPrice = getActualPrice(product);
                
                OrderItem item = new OrderItem();
                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setProductImage(product.getImage());
                item.setSkuName(itemDTO.getSkuName());  // 保存规格信息
                item.setPrice(actualPrice);  // ✅ 使用实际价格（活动价或普通价）
                item.setQuantity(itemDTO.getQuantity());
                item.setSubtotal(actualPrice.multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
                
                orderItems.add(item);
                totalAmount = totalAmount.add(item.getSubtotal());
                
                log.info("📦 订单商品: productId={}, productName={}, 原价={}, 实际价格={}, 数量={}", 
                        product.getId(), product.getName(), product.getPrice(), actualPrice, itemDTO.getQuantity());
            }
        } else {
            throw new RuntimeException("订单商品不能为空");
        }
        
        // 3. 应用优惠券
        BigDecimal couponAmount = BigDecimal.ZERO;
        Long actualCouponId = null;  // ✅ 真正的优惠券ID（coupon.id）
        Long userCouponId = null;    // ✅ 用户优惠券ID（user_coupon.id），用于锁定
        if (dto.getCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectById(dto.getCouponId());
            // ✅ 检查优惠券状态：0-未使用 才能使用，3-已锁定 不能重复使用
            if (userCoupon != null && userCoupon.getUserId().equals(userId) && userCoupon.getStatus() == 0) {
                Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
                if (coupon != null && coupon.getStatus() == 1) {
                    actualCouponId = coupon.getId();  // ✅ 保存真正的coupon.id
                    userCouponId = userCoupon.getId(); // ✅ 保存user_coupon.id用于锁定
                    // 检查最低消费
                    if (coupon.getMinAmount() == null || totalAmount.compareTo(coupon.getMinAmount()) >= 0) {
                        if ("CASH".equals(coupon.getType())) {
                            // 代金券
                            couponAmount = coupon.getAmount();
                        } else if ("DISCOUNT".equals(coupon.getType())) {
                            // 折扣券：amount表示折扣率（如0.8表示8折）
                            couponAmount = totalAmount.multiply(BigDecimal.ONE.subtract(coupon.getAmount()));
                            // 折扣券没有maxDiscount字段，直接使用计算结果
                        }
                        
                        // ✅ 锁定优惠券（状态改为3-已锁定，防止重复使用）
                        userCoupon.setStatus(3); // 3-已锁定（预占用）
                        userCouponMapper.updateById(userCoupon);
                        log.info("✅ 优惠券已锁定: userCouponId={}, couponId={}", userCoupon.getId(), coupon.getId());
                    }
                }
            } else if (userCoupon != null && userCoupon.getStatus() == 3) {
                // 优惠券已被其他订单锁定
                log.warn("⚠️ 优惠券已被锁定，无法使用: userCouponId={}", dto.getCouponId());
                throw new RuntimeException("该优惠券已被其他订单占用，请选择其他优惠券或取消之前的订单");
            }
        }
        
        // 4. 计算实付金额
        BigDecimal actualAmount = totalAmount.subtract(couponAmount);
        if (actualAmount.compareTo(BigDecimal.ZERO) < 0) {
            actualAmount = BigDecimal.ZERO;
        }
        
        // 5. 获取店铺ID（从第一个商品获取，假设同一订单商品来自同一店铺）
        Long shopId = 1L; // 默认店铺ID
        if (!orderItems.isEmpty()) {
            Long productId = orderItems.get(0).getProductId();
            Product firstProduct = productMapper.selectById(productId);
            if (firstProduct != null && firstProduct.getShopId() != null) {
                shopId = firstProduct.getShopId();
            }
        }
        
        // 6. 创建订单
        Order order = new Order();
        order.setOrderNo(OrderNoGenerator.generateOrderNo());
        order.setUserId(userId);
        order.setShopId(shopId); // 使用商品的店铺ID
        order.setStatus(1); // 待支付（1=待支付，2=已支付，3=待取货/已发货，4=已完成，5=已取消）
        order.setPayStatus(0); // 未支付（0=未支付，1=已支付）
        order.setDeliveryType(dto.getDeliveryType() != null ? dto.getDeliveryType() : 2); // 配送方式：默认门店自提(2)
        order.setTotalAmount(totalAmount);
        order.setCouponId(actualCouponId);  // ✅ 使用真正的coupon.id，而不是user_coupon.id
        order.setCouponAmount(couponAmount);
        order.setActualAmount(actualAmount);
        order.setBuyerMessage(dto.getBuyerMessage());
        // 设置收货信息（门店自提时为空）
        if (address != null) {
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        } else {
            // 门店自提，无需收货信息
            order.setReceiverName("门店自提");
            order.setReceiverPhone("");
            order.setReceiverAddress("门店自提");
        }
        // 使用北京时间
        order.setCreateTime(LocalDateTime.now(java.time.ZoneId.of("Asia/Shanghai")));
        order.setUpdateTime(LocalDateTime.now(java.time.ZoneId.of("Asia/Shanghai")));
        
        orderMapper.insert(order);
        
        // 6. ✅ 扣减商品库存（下单时）- 同时更新Product和GoodPrice
        for (OrderItem item : orderItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                int newStock = product.getStock() - item.getQuantity();
                if (newStock < 0) {
                    throw new RuntimeException("商品库存不足: " + product.getName());
                }
                product.setStock(newStock);
                productMapper.updateById(product);
                log.info("✅ 商品库存扣减: productId={}, productName={}, quantity={}, 剩余库存={}", 
                        product.getId(), product.getName(), item.getQuantity(), newStock);
                
                // ✅ 同步扣减GoodPrice库存（如果商品参与了喵街好价活动）
                syncGoodPriceStock(item.getProductId(), -item.getQuantity(), 0);
            }
        }
        
        // 7. 创建订单明细
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setCreateTime(DateTimeUtil.now());
            orderItemMapper.insert(item);
        }
        
        // 8. 清空购物车
        if (dto.getCartIds() != null && !dto.getCartIds().isEmpty()) {
            shoppingCartMapper.deleteBatchIds(dto.getCartIds());
        }
        
        // 8. 记录日志
        logOrder(order.getId(), 0, userId, 1, "创建订单", "用户创建订单");
        
        // 9. 构建返回结果
        return buildOrderVO(order, orderItems);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, Long userId, String reason) {
        log.info("用户申请取消订单: orderId={}, userId={}", orderId, userId);
        
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        // 只能取消待支付或已支付订单
        if (order.getOrderStatus() != 1 && order.getOrderStatus() != 2) {
            throw new RuntimeException("当前订单状态不允许取消");
        }
        
        // 待支付订单(status=1)：直接取消，无需审核，无需退款
        if (order.getOrderStatus() == 1) {
            log.info("⚡ 待支付订单直接取消: orderId={}, orderNo={}", orderId, order.getOrderNo());
            
            // 1. ✅ 恢复商品库存（取消订单时）- 同时更新Product和GoodPrice
            List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
            );
            for (OrderItem item : orderItems) {
                Product product = productMapper.selectById(item.getProductId());
                if (product != null) {
                    int newStock = product.getStock() + item.getQuantity();
                    product.setStock(newStock);
                    productMapper.updateById(product);
                    log.info("✅ 商品库存恢复: productId={}, productName={}, quantity={}, 新库存={}", 
                            product.getId(), product.getName(), item.getQuantity(), newStock);
                    
                    // ✅ 同步恢复GoodPrice库存（如果商品参与了喵街好价活动）
                    syncGoodPriceStock(item.getProductId(), item.getQuantity(), 0);
                }
            }
            
            // 2. 更新订单状态为已取消
            order.setOrderStatus(5); // 已取消
            order.setCancelReason(reason);
            order.setCancelTime(DateTimeUtil.now());
            order.setUpdateTime(DateTimeUtil.now());
            orderMapper.updateById(order);
            
            // 3. ✅ 待支付订单取消时，释放已锁定的优惠券
            if (order.getCouponId() != null) {
                // 查找该订单锁定的用户优惠券（状态为3-已锁定，只取一条）
                LambdaQueryWrapper<UserCoupon> couponWrapper = new LambdaQueryWrapper<>();
                couponWrapper.eq(UserCoupon::getCouponId, order.getCouponId())
                             .eq(UserCoupon::getUserId, userId)
                             .eq(UserCoupon::getStatus, 3) // 已锁定
                             .last("LIMIT 1"); // 防止多条记录导致selectOne报错
                UserCoupon lockedCoupon = userCouponMapper.selectOne(couponWrapper);
                if (lockedCoupon != null) {
                    lockedCoupon.setStatus(0); // 恢复为未使用
                    userCouponMapper.updateById(lockedCoupon);
                    log.info("✅ 优惠券已释放: userCouponId={}, couponId={}", 
                            lockedCoupon.getId(), order.getCouponId());
                }
            }
            
            // 4. 记录日志
            logOrder(orderId, 5, userId, 1, "取消订单", "待支付订单直接取消: " + reason);
            
            log.info("✅ 待支付订单取消成功: orderId={}, 库存已恢复", orderId);
            return true;
        }
        
        // 已支付订单(status=2)：需要创建退款申请，等待管理员审核
        log.info("💰 已支付订单申请退款: orderId={}, orderNo={}, amount={}", 
                orderId, order.getOrderNo(), order.getActualAmount());
        
        // 检查是否已有待审核的退款申请
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Refund::getOrderId, orderId);
        wrapper.in(Refund::getStatus, 1, 2, 4); // 待审核、已同意、已退款
        long count = refundMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RuntimeException("该订单已有退款申请，请勿重复申请");
        }
        
        // 创建退款申请(状态=1待审核),等待管理员审核
        Refund refund = new Refund();
        refund.setRefundNo(OrderNoGenerator.generateRefundNo());
        refund.setOrderId(orderId);
        refund.setOrderNo(order.getOrderNo());
        refund.setUserId(userId);
        refund.setAmount(order.getActualAmount() != null ? order.getActualAmount() : BigDecimal.ZERO);
        refund.setReason("用户申请取消订单: " + reason);
        refund.setStatus(1); // 待审核
        refund.setCreateTime(DateTimeUtil.now());
        refund.setUpdateTime(DateTimeUtil.now());
        refundMapper.insert(refund);
        
        log.info("✅ 创建退款申请成功: refundNo={}, orderId={}, 等待管理员审核", 
                refund.getRefundNo(), orderId);
        
        // 记录日志
        logOrder(orderId, order.getOrderStatus(), userId, 1, "申请退款", reason);
        
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long orderId, Long userId, Integer paymentType, BigDecimal cardPayAmount) {
        log.info("订单支付: orderId={}, userId={}, paymentType={}, cardPayAmount={}", orderId, userId, paymentType, cardPayAmount);
        
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        // 只能支付待支付订单(状态=1)
        if (order.getOrderStatus() != 1) {
            throw new RuntimeException("订单状态不允许支付");
        }
        
        // ✅ 1. 如果使用会员卡支付，扣除会员卡余额
        if (cardPayAmount != null && cardPayAmount.compareTo(BigDecimal.ZERO) > 0) {
            try {
                memberCardService.consume(userId, cardPayAmount, orderId, "订单支付");
                log.info("💳 会员卡扣款成功 - 订单ID：{}，扣款：{}", orderId, cardPayAmount);
            } catch (Exception e) {
                log.error("❌ 会员卡扣款失败: orderId={}, error={}", orderId, e.getMessage());
                throw new RuntimeException("会员卡扣款失败: " + e.getMessage());
            }
        }
        
        // 2. 更新订单状态并生成核销码
        order.setOrderStatus(2); // 待核销
        order.setPayStatus(1);   // 支付状态：已支付
        order.setPaymentType(paymentType);
        order.setPayTime(DateTimeUtil.now());  // 支付时间
        order.setUpdateTime(DateTimeUtil.now());
        
        // 自动生成核销码和有效期（1个月）
        if (order.getPickupCode() == null || order.getPickupCode().isEmpty()) {
            String pickupCode = generatePickupCode(order.getOrderNo());
            order.setPickupCode(pickupCode);
            order.setPickupExpireTime(LocalDateTime.now().plusMonths(1));
            log.info("✅ 自动生成核销码: orderId={}, pickupCode={}, expireTime={}", 
                    orderId, pickupCode, order.getPickupExpireTime());
        }
        
        orderMapper.updateById(order);
        
        // 3. 🎫 使用优惠券（支付成功后才真正使用优惠券）
        if (order.getCouponId() != null) {
            // ✅ 根据couponId和userId查找对应的用户优惠券（状态为3-已锁定，因为创建订单时已锁定）
            LambdaQueryWrapper<UserCoupon> couponWrapper = new LambdaQueryWrapper<>();
            couponWrapper.eq(UserCoupon::getUserId, userId);
            couponWrapper.eq(UserCoupon::getCouponId, order.getCouponId());
            couponWrapper.eq(UserCoupon::getStatus, 3); // ✅ 已锁定（创建订单时锁定的）
            couponWrapper.orderByDesc(UserCoupon::getReceiveTime);
            couponWrapper.last("LIMIT 1");
            UserCoupon userCoupon = userCouponMapper.selectOne(couponWrapper);
            
            if (userCoupon != null) {
                // ✅ 直接将状态从3（已锁定）改为1（已使用）
                userCoupon.setStatus(1); // 已使用
                userCoupon.setUseTime(DateTimeUtil.now());
                userCoupon.setOrderId(orderId);
                userCouponMapper.updateById(userCoupon);
                log.info("✅ 优惠券已使用: orderId={}, userCouponId={}, couponId={}", 
                        orderId, userCoupon.getId(), order.getCouponId());
            } else {
                log.warn("⚠️ 未找到已锁定的用户优惠券: userId={}, couponId={}", userId, order.getCouponId());
                // 找不到已锁定的优惠券，可能是订单创建时未正确锁定
                throw new RuntimeException("优惠券不可用，请重新下单");
            }
        }
        
        // 4. ✅ 增加商品销量（支付成功后）- 同时更新Product和GoodPrice
        List<OrderItem> orderItems = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
        );
        for (OrderItem item : orderItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                int newSalesCount = (product.getSalesCount() != null ? product.getSalesCount() : 0) + item.getQuantity();
                product.setSalesCount(newSalesCount);
                productMapper.updateById(product);
                log.info("✅ 商品销量增加: productId={}, productName={}, quantity={}, 新销量={}", 
                        product.getId(), product.getName(), item.getQuantity(), newSalesCount);
                
                // ✅ 同步增加GoodPrice已售（如果商品参与了喵街好价活动）
                syncGoodPriceStock(item.getProductId(), 0, item.getQuantity());
            }
        }
        
        // 5. 记录日志
        String paymentMethod = paymentType == 1 ? "微信支付" : (paymentType == 2 ? "余额支付" : "混合支付");
        logOrder(orderId, 2, userId, 1, "支付订单", 
                "支付方式: " + paymentMethod + (cardPayAmount != null && cardPayAmount.compareTo(BigDecimal.ZERO) > 0 ? "，会员卡支付: " + cardPayAmount : ""));
        
        // 6. ✅ 订单支付成功后返积分
        try {
            // 计算返还积分：实付金额向下取整（1元=1积分）
            Integer earnedPoints = order.getPayAmount().intValue();
            
            if (earnedPoints > 0) {
                // 调用积分服务增加积分
                pointsService.earnPointsFromOrder(
                    userId, 
                    orderId, 
                    order.getPayAmount().doubleValue()
                );
                
                log.info("✅ 订单支付返积分成功: orderId={}, userId={}, points={}", 
                        orderId, userId, earnedPoints);
            }
        } catch (Exception e) {
            // 积分返还失败不影响订单支付成功（降级处理）
            log.error("⚠️ 订单支付返积分失败: orderId={}, userId={}, error={}", 
                    orderId, userId, e.getMessage(), e);
        }
        
        log.info("订单支付成功: orderId={}, 新状态=已支付, 销量已更新", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmOrder(Long orderId, Long userId) {
        log.info("确认收货: orderId={}, userId={}", orderId, userId);
        
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 如果不是管理员(userId=1)，则需要验证订单归属
        if (userId != null && userId != 1 && !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        // 订单状态必须是已支付(2)或已发货(3)才能确认收货/提货
        // status=2: 门店自提订单（待提货）
        // status=3: 快递配送订单（已发货，待收货）
        if (order.getOrderStatus() != 2 && order.getOrderStatus() != 3) {
            throw new RuntimeException("订单状态不允许确认，当前状态：" + getStatusText(order.getOrderStatus()));
        }
        
        order.setOrderStatus(4); // 已完成（修改为4）
        order.setConfirmTime(DateTimeUtil.now());
        order.setFinishTime(DateTimeUtil.now());
        order.setUpdateTime(DateTimeUtil.now());
        orderMapper.updateById(order);
        
        // 记录日志
        logOrder(orderId, 3, userId, 1, "确认收货", "用户确认收货");
        
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deliverOrder(Long orderId, String logisticsCompany, String trackingNumber, 
                                String pickupCode, Integer deliveryType) {
        log.info("订单发货: orderId={}, deliveryType={}, logisticsCompany={}, trackingNumber={}, pickupCode={}", 
            orderId, deliveryType, logisticsCompany, trackingNumber, pickupCode);
        
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getOrderStatus() != 2) {
            throw new RuntimeException("订单状态不正确，无法发货。当前状态：" + order.getOrderStatus());
        }
        
        // 门店自提模式：发货后订单状态保持为2（待提货），等待用户到店提货后才变成4（已完成）
        // 快递配送模式：发货后订单状态变为3（已发货）
        // 由于当前系统只支持门店自提，所以发货后状态保持为2
        order.setDeliveryTime(DateTimeUtil.now());
        order.setUpdateTime(DateTimeUtil.now());
        
        // 保存物流信息或核销码
        if (deliveryType != null && deliveryType == 2) {
            // 自提模式：保存核销码
            // 验证核销码唯一性
            if (pickupCode != null && !pickupCode.isEmpty()) {
                LambdaQueryWrapper<Order> pickupCodeWrapper = new LambdaQueryWrapper<>();
                pickupCodeWrapper.eq(Order::getPickupCode, pickupCode)
                                 .ne(Order::getId, orderId); // 排除当前订单
                Long count = orderMapper.selectCount(pickupCodeWrapper);
                if (count > 0) {
                    throw new RuntimeException("核销码已存在，请重新生成");
                }
            }
            order.setPickupCode(pickupCode);
            order.setDeliveryType(2);
        } else {
            // 快递配送：保存物流信息
            order.setLogisticsCompany(logisticsCompany);
            order.setTrackingNumber(trackingNumber);
            order.setDeliveryType(1);
        }
        
        orderMapper.updateById(order);
        
        // 记录日志
        String operation = deliveryType != null && deliveryType == 2 ? "生成核销码" : "订单发货（快递）";
        String remark = deliveryType != null && deliveryType == 2 ? 
            "核销码：" + pickupCode + "，等待用户到店提货" : 
            "物流公司：" + logisticsCompany + "，快递单号：" + trackingNumber;
        // 门店自提模式状态保持为2（待提货），快递模式变为3（已发货）
        int logStatus = deliveryType != null && deliveryType == 2 ? 2 : 3;
        logOrder(orderId, logStatus, null, 2, operation, remark);
        
        log.info("订单发货成功: orderId={}", orderId);
        return true;
    }

    @Override
    public OrderVO getOrderDetail(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(wrapper);
        
        return buildOrderVO(order, items);
    }

    @Override
    public OrderVO getOrderDetailById(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(wrapper);
        
        return buildOrderVO(order, items);
    }
    
    @Override
    public OrderVO getOrderDetailByNo(String orderNo) {
        log.info("根据订单号查询订单: orderNo={}", orderNo);
        
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        
        if (order == null) {
            throw new RuntimeException("订单不存在：" + orderNo);
        }
        
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        
        return buildOrderVO(order, items);
    }
    
    @Override
    public OrderVO getOrderByPaymentNo(String paymentNo, Long userId) {
        log.info("根据支付订单号查询订单: paymentNo={}, userId={}", paymentNo, userId);
        
        // 先通过支付订单号查询PaymentOrder获取业务ID（订单ID）
        LambdaQueryWrapper<PaymentOrder> paymentWrapper = new LambdaQueryWrapper<>();
        paymentWrapper.eq(PaymentOrder::getPaymentNo, paymentNo);
        paymentWrapper.eq(PaymentOrder::getBusinessType, PaymentOrder.TYPE_ORDER); // 只查订单类型
        PaymentOrder paymentOrder = paymentOrderMapper.selectOne(paymentWrapper);
        
        if (paymentOrder == null) {
            log.warn("支付订单不存在: paymentNo={}", paymentNo);
            return null;
        }
        
        // 通过业务ID（订单ID）查询订单
        Long orderId = paymentOrder.getBusinessId();
        Order order = orderMapper.selectById(orderId);
        
        if (order == null) {
            log.warn("订单不存在: orderId={}", orderId);
            return null;
        }
        
        // 验证用户权限（可选，如果需要的话）
        if (userId != null && !order.getUserId().equals(userId)) {
            log.warn("用户无权查看此订单: userId={}, orderUserId={}", userId, order.getUserId());
            return null;
        }
        
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        
        return buildOrderVO(order, items);
    }

    @Override
    public List<OrderVO> getUserOrders(Long userId, List<Integer> statuses, Integer deliveryType) {
        try {
            log.info("📋 获取用户订单列表: userId={}, statuses={}, deliveryType={}", userId, statuses, deliveryType);
            
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getUserId, userId);
            if (statuses != null && !statuses.isEmpty()) {
                wrapper.in(Order::getOrderStatus, statuses);
            }
            if (deliveryType != null) {
                wrapper.eq(Order::getDeliveryType, deliveryType);
            }
            wrapper.orderByDesc(Order::getCreateTime);
            
            List<Order> orders = orderMapper.selectList(wrapper);
            log.info("📋 查询到{}个订单", orders.size());
            
            return orders.stream().map(order -> {
                try {
                    LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
                    itemWrapper.eq(OrderItem::getOrderId, order.getId());
                    List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
                    log.debug("订单{}包含{}个商品", order.getId(), items.size());
                    return buildOrderVO(order, items);
                } catch (Exception e) {
                    log.error("构建订单VO失败: orderId={}, error={}", order.getId(), e.getMessage(), e);
                    throw new RuntimeException("构建订单详情失败: " + e.getMessage(), e);
                }
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("❌ 获取用户订单列表失败: userId={}, statuses={}, error={}", userId, statuses, e.getMessage(), e);
            throw new RuntimeException("获取订单列表失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<OrderVO> getAllOrders(Long shopId, String orderNo, Integer orderStatus, Integer payStatus) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        // 店铺筛选
        if (shopId != null) {
            wrapper.eq(Order::getShopId, shopId);
        }
        
        // 订单号筛选
        if (orderNo != null && !orderNo.trim().isEmpty()) {
            wrapper.like(Order::getOrderNo, orderNo);
        }
        
        // 订单状态筛选
        if (orderStatus != null) {
            wrapper.eq(Order::getOrderStatus, orderStatus);
        }
        
        // 支付状态筛选
        if (payStatus != null) {
            wrapper.eq(Order::getPayStatus, payStatus);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Order::getCreateTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        return orders.stream().map(order -> {
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
            return buildOrderVO(order, items);
        }).collect(Collectors.toList());
    }

    @Override
    public void logOrder(Long orderId, Integer orderStatus, Long operatorId, Integer operatorType, String operation, String remark) {
        OrderLog log = new OrderLog();
        log.setOrderId(orderId);
        log.setOrderStatus(orderStatus);
        log.setOperatorId(operatorId);
        log.setOperatorType(operatorType);
        log.setOperation(operation);
        log.setRemark(remark);
        log.setCreateTime(DateTimeUtil.now());
        orderLogMapper.insert(log);
    }

    private OrderVO buildOrderVO(Order order, List<OrderItem> items) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        
        // 手动设置关键字段（确保数据正确传递）
        vo.setOrderStatus(order.getOrderStatus());  // 订单状态
        vo.setStatus(order.getOrderStatus());  // 兼容旧字段
        vo.setPayStatus(order.getPayStatus());  // 支付状态
        
        // ✅ 手动设置收货信息（确保数据正确传递）
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setReceiverAddress(order.getReceiverAddress());
        
        // 手动设置物流信息（字段名不匹配，需要手动复制）
        vo.setLogisticsNo(order.getTrackingNumber());  // trackingNumber -> logisticsNo
        vo.setLogisticsCompany(order.getLogisticsCompany());
        vo.setPickupCode(order.getPickupCode());
        vo.setDeliveryType(order.getDeliveryType());
        vo.setDeliveryTime(order.getDeliveryTime());
        
        // 查询店铺名称和地址（包括已删除的店铺，用于历史订单查看）
        if (order.getShopId() != null) {
            Shop shop = shopMapper.selectByIdIncludeDeleted(order.getShopId());
            if (shop != null) {
                vo.setShopName(shop.getShopName());
                vo.setShopAddress(shop.getAddress());  // ✅ 设置店铺地址
                vo.setShopLocation(shop.getLocation()); // ✅ 设置店铺位置（如：1F-1065）
            }
        }
        
        // ✅ 查询用户信息
        if (order.getUserId() != null) {
            MemberUser user = memberUserMapper.selectById(order.getUserId());
            if (user != null) {
                vo.setUserName(user.getNickname() != null ? user.getNickname() : "用户" + order.getUserId());
                vo.setUserPhone(user.getPhone());
            }
        }
        
        // ✅ 查询优惠券信息
        if (order.getCouponId() != null) {
            Coupon coupon = couponMapper.selectById(order.getCouponId());
            if (coupon != null) {
                vo.setCouponId(coupon.getId());
                // ✅ 格式化优惠券名称显示
                String displayName = formatCouponName(coupon);
                vo.setCouponName(displayName);
                vo.setCouponCode(coupon.getCouponCode());
                log.debug("订单{}使用了优惠券: {}", order.getId(), displayName);
            }
        }
        
        // 状态文本
        vo.setStatusText(getStatusText(order.getOrderStatus()));
        
        // 检查是否有待审核的退款申请
        LambdaQueryWrapper<Refund> refundWrapper = new LambdaQueryWrapper<>();
        refundWrapper.eq(Refund::getOrderId, order.getId());
        refundWrapper.eq(Refund::getStatus, 1); // 待审核
        long pendingRefundCount = refundMapper.selectCount(refundWrapper);
        vo.setHasPendingRefund(pendingRefundCount > 0);
        
        // ✅ 如果退款被拒绝，获取拒绝原因
        if (order.getRefundStatus() != null && order.getRefundStatus() == 3) {
            LambdaQueryWrapper<Refund> rejectedWrapper = new LambdaQueryWrapper<>();
            rejectedWrapper.eq(Refund::getOrderId, order.getId());
            rejectedWrapper.eq(Refund::getStatus, 3); // 已拒绝
            rejectedWrapper.orderByDesc(Refund::getCreateTime);
            rejectedWrapper.last("LIMIT 1");
            Refund rejectedRefund = refundMapper.selectOne(rejectedWrapper);
            if (rejectedRefund != null) {
                vo.setRefundAuditRemark(rejectedRefund.getAuditRemark());
                log.debug("订单{}的退款被拒绝，原因: {}", order.getId(), rejectedRefund.getAuditRemark());
            }
        }
        
        // 订单明细
        List<OrderVO.OrderItemVO> itemVOs = items.stream().map(item -> {
            OrderVO.OrderItemVO itemVO = new OrderVO.OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            // 设置规格字段（兼容多个字段名）
            itemVO.setSpecs(item.getSkuName());
            return itemVO;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);
        
        // ✅ 查询支付订单号（用于微信对账）
        try {
            LambdaQueryWrapper<PaymentOrder> paymentWrapper = new LambdaQueryWrapper<>();
            paymentWrapper.eq(PaymentOrder::getBusinessId, order.getId());
            paymentWrapper.eq(PaymentOrder::getBusinessType, PaymentOrder.TYPE_ORDER);
            paymentWrapper.eq(PaymentOrder::getPaymentStatus, PaymentOrder.STATUS_PAID);
            paymentWrapper.orderByDesc(PaymentOrder::getPaymentTime);
            paymentWrapper.last("LIMIT 1");
            PaymentOrder paymentOrder = paymentOrderMapper.selectOne(paymentWrapper);
            if (paymentOrder != null) {
                vo.setPaymentNo(paymentOrder.getPaymentNo());
            }
        } catch (Exception e) {
            log.warn("查询支付订单号失败: orderId={}, error={}", order.getId(), e.getMessage());
        }
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteOrders(List<Long> ids) {
        log.info("批量物理删除订单，订单ID列表: {}", ids);
        
        for (Long orderId : ids) {
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，跳过删除: orderId={}", orderId);
                continue;
            }
            
            // 先删除订单项
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, orderId);
            orderItemMapper.delete(itemWrapper);
            log.info("删除订单项: orderId={}", orderId);
            
            // 物理删除订单（使用自定义方法绕过@TableLogic）
            int deleted = orderMapper.deleteByIdPhysically(orderId);
            if (deleted > 0) {
                log.info("订单物理删除成功: orderId={}, deleted={}", orderId, deleted);
            } else {
                log.warn("订单物理删除失败或订单不存在: orderId={}", orderId);
            }
            
            // 记录日志
            logOrder(orderId, order.getOrderStatus(), 0L, 2, "物理删除订单", "管理员物理删除订单及关联数据");
            
            log.info("订单物理删除成功: orderId={}", orderId);
        }
        
        log.info("批量物理删除订单完成，成功删除{}个订单", ids.size());
    }

    @Override
    public OrderVO getOrderByPickupCode(String pickupCode) {
        log.info("通过核销码查询订单: pickupCode={}", pickupCode);
        
        if (pickupCode == null || pickupCode.trim().isEmpty()) {
            log.warn("核销码为空");
            return null;
        }
        
        try {
            // 通过核销码查询订单
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getPickupCode, pickupCode.trim())
                   .orderByDesc(Order::getCreateTime)
                   .last("LIMIT 1");
            
            Order order = orderMapper.selectOne(wrapper);
            
            if (order == null) {
                log.warn("核销码对应的订单不存在: pickupCode={}", pickupCode);
                return null;
            }
            
            // 转换为OrderVO
            OrderVO orderVO = new OrderVO();
            orderVO.setId(order.getId());
            orderVO.setOrderNo(order.getOrderNo());
            orderVO.setUserId(order.getUserId());
            orderVO.setShopId(order.getShopId());
            orderVO.setStatus(order.getOrderStatus());
            orderVO.setPayStatus(order.getPayStatus());
            orderVO.setDeliveryType(order.getDeliveryType());
            orderVO.setTotalAmount(order.getTotalAmount());
            orderVO.setActualAmount(order.getActualAmount());
            orderVO.setCouponAmount(order.getCouponAmount());
            orderVO.setReceiverName(order.getReceiverName());
            orderVO.setReceiverPhone(order.getReceiverPhone());
            orderVO.setReceiverAddress(order.getReceiverAddress());
            orderVO.setPickupCode(order.getPickupCode());
            orderVO.setCreateTime(order.getCreateTime());
            // orderVO.setUpdateTime(order.getUpdateTime()); // OrderVO没有此方法
            orderVO.setPayTime(order.getPayTime());
            orderVO.setDeliveryTime(order.getDeliveryTime());
            
            // 查询商品项并转换为OrderItemVO
            List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
            );
            if (items != null && !items.isEmpty()) {
                List<OrderVO.OrderItemVO> itemVOs = items.stream().map(item -> {
                    OrderVO.OrderItemVO itemVO = new OrderVO.OrderItemVO();
                    itemVO.setProductId(item.getProductId());
                    itemVO.setProductName(item.getProductName());
                    itemVO.setProductImage(item.getProductImage()); // ✅ 添加商品图片
                    itemVO.setSkuName(item.getSkuName()); // ✅ 添加规格名称
                    itemVO.setQuantity(item.getQuantity());
                    itemVO.setPrice(item.getPrice());
                    return itemVO;
                }).collect(java.util.stream.Collectors.toList());
                orderVO.setItems(itemVOs);
            }
            
            // 查询店铺信息（包括已删除的店铺）
            if (order.getShopId() != null) {
                Shop shop = shopMapper.selectByIdIncludeDeleted(order.getShopId());
                if (shop != null) {
                    orderVO.setShopName(shop.getShopName());
                    orderVO.setShopAddress(shop.getAddress());
                    orderVO.setShopLocation(shop.getLocation());
                }
            }
            
            log.info("查询到订单: orderId={}, orderNo={}, status={}", 
                    order.getId(), order.getOrderNo(), order.getOrderStatus());
            
            return orderVO;
        } catch (Exception e) {
            log.error("通过核销码查询订单失败: pickupCode={}", pickupCode, e);
            throw new RuntimeException("查询订单失败: " + e.getMessage());
        }
    }

    /**
     * 格式化优惠券名称显示
     * 根据优惠券类型和金额生成简洁的显示名称
     */
    private String formatCouponName(Coupon coupon) {
        if (coupon == null) {
            return "优惠券";
        }
        
        StringBuilder displayName = new StringBuilder();
        
        // 根据优惠券分类添加前缀
        String category = coupon.getCouponCategory();
        if ("BRAND".equals(category) && coupon.getBrandName() != null) {
            // 品牌券：【品牌名】
            displayName.append("【").append(coupon.getBrandName()).append("】");
        } else if ("SHOP".equals(category) && coupon.getShopName() != null) {
            // 店铺券：【店铺名】
            displayName.append("【").append(coupon.getShopName()).append("】");
        } else if ("CATEGORY".equals(category) && coupon.getCategoryName() != null) {
            // 品类券：【品类名】
            displayName.append("【").append(coupon.getCategoryName()).append("】");
        }
        
        // 添加金额描述
        if (coupon.getAmount() != null && coupon.getMinAmount() != null) {
            // 满减券：满XX减XX
            displayName.append("满").append(coupon.getMinAmount().intValue())
                      .append("减").append(coupon.getAmount().intValue());
        } else if (coupon.getAmount() != null) {
            // 无门槛：减XX
            displayName.append("减").append(coupon.getAmount().intValue());
        }
        
        // 如果没有生成任何内容，使用原始名称
        if (displayName.length() == 0) {
            return coupon.getName() != null ? coupon.getName() : "优惠券";
        }
        
        return displayName.toString();
    }

    private String getStatusText(Integer status) {
        switch (status) {
            case 0: return "待支付";
            case 1: return "待发货";
            case 2: return "待收货";
            case 3: return "待收货";  // 兼容旧状态
            case 4: return "已完成";  // ✅ 修复：4=已完成
            case 5: return "已取消";  // ✅ 修复：5=已取消
            case 6: return "已退款";  // 保留
            default: return "未知";
        }
    }
    
    /**
     * 获取商品的实际价格（优先使用喵街好价活动价）
     * @param product 商品
     * @return 实际价格（活动价或普通价）
     */
    private BigDecimal getActualPrice(Product product) {
        if (product == null) {
            return BigDecimal.ZERO;
        }
        
        // 查询该商品是否有正在进行的喵街好价活动
        LocalDateTime now = DateTimeUtil.now();
        LambdaQueryWrapper<GoodPrice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodPrice::getProductId, product.getId())
               .eq(GoodPrice::getStatus, 1) // 上架状态
               .le(GoodPrice::getStartTime, now) // 活动已开始
               .ge(GoodPrice::getEndTime, now); // 活动未结束
        
        GoodPrice goodPrice = goodPriceMapper.selectOne(wrapper);
        
        if (goodPrice != null && goodPrice.getCurrentPrice() != null) {
            log.info("🔥 使用喵街好价价格: productId={}, 活动价={}, 原价={}", 
                    product.getId(), goodPrice.getCurrentPrice(), product.getPrice());
            return goodPrice.getCurrentPrice();
        }
        
        // 没有活动，使用普通价格
        return product.getPrice();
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

    /**
     * 同步更新喵街好价的库存和已售数量
     * @param productId 商品ID
     * @param stockDelta 库存变化量（负数表示扣减，正数表示恢复）
     * @param soldDelta 已售变化量（正数表示增加，负数表示减少）
     */
    private void syncGoodPriceStock(Long productId, int stockDelta, int soldDelta) {
        if (productId == null) {
            return;
        }
        
        // 查询该商品关联的喵街好价记录（上架状态的）
        LambdaQueryWrapper<GoodPrice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodPrice::getProductId, productId)
               .eq(GoodPrice::getStatus, 1); // 上架状态
        
        List<GoodPrice> goodPriceList = goodPriceMapper.selectList(wrapper);
        
        for (GoodPrice goodPrice : goodPriceList) {
            boolean updated = false;
            
            // 更新库存
            if (stockDelta != 0) {
                int currentStock = goodPrice.getStock() != null ? goodPrice.getStock() : 0;
                int newStock = Math.max(0, currentStock + stockDelta);
                goodPrice.setStock(newStock);
                updated = true;
                log.info("✅ 喵街好价库存同步: goodPriceId={}, productId={}, stockDelta={}, 新库存={}", 
                        goodPrice.getId(), productId, stockDelta, newStock);
            }
            
            // 更新已售
            if (soldDelta != 0) {
                int currentSold = goodPrice.getTotalSold() != null ? goodPrice.getTotalSold() : 0;
                int newSold = Math.max(0, currentSold + soldDelta);
                goodPrice.setTotalSold(newSold);
                updated = true;
                log.info("✅ 喵街好价已售同步: goodPriceId={}, productId={}, soldDelta={}, 新已售={}", 
                        goodPrice.getId(), productId, soldDelta, newSold);
            }
            
            if (updated) {
                goodPriceMapper.updateById(goodPrice);
            }
        }
    }
}
