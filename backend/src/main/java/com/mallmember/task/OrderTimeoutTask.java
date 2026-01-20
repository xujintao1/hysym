package com.mallmember.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.entity.Order;
import com.mallmember.entity.OrderItem;
import com.mallmember.entity.OrderLog;
import com.mallmember.entity.Product;
import com.mallmember.entity.UserCoupon;
import com.mallmember.mapper.OrderItemMapper;
import com.mallmember.mapper.OrderLogMapper;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.mapper.ProductMapper;
import com.mallmember.mapper.UserCouponMapper;
import com.mallmember.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单超时自动取消定时任务
 * 
 * 功能：
 * 1. 每分钟扫描超时未支付的订单
 * 2. 自动取消超时订单并恢复库存
 * 3. 记录取消日志
 */
@Slf4j
@Component
public class OrderTimeoutTask {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private OrderLogMapper orderLogMapper;
    
    @Autowired
    private UserCouponMapper userCouponMapper;
    
    /**
     * 订单超时时间（分钟），从配置文件读取，默认30分钟
     */
    @Value("${order.auto-cancel-minutes:30}")
    private int autoCancelMinutes;

    /**
     * 每分钟执行一次，检查并取消超时未支付订单
     */
    @Scheduled(fixedRate = 60000) // 每60秒执行一次
    @Transactional(rollbackFor = Exception.class)
    public void cancelTimeoutOrders() {
        log.info("⏰ 开始执行订单超时检查任务...");
        
        try {
            // 计算超时时间点
            LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(autoCancelMinutes);
            
            // 查询超时未支付订单（订单状态=1待支付，创建时间超过指定分钟）
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getOrderStatus, 1)  // 待支付
                   .eq(Order::getPayStatus, 0)     // 未支付
                   .lt(Order::getCreateTime, timeoutTime);  // 创建时间早于超时时间点
            
            List<Order> timeoutOrders = orderMapper.selectList(wrapper);
            
            if (timeoutOrders.isEmpty()) {
                log.info("✅ 没有超时订单需要处理");
                return;
            }
            
            log.info("📋 发现 {} 个超时订单需要取消", timeoutOrders.size());
            
            int successCount = 0;
            int failCount = 0;
            
            for (Order order : timeoutOrders) {
                try {
                    cancelSingleOrder(order);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    log.error("❌ 取消订单失败: orderId={}, orderNo={}, error={}", 
                            order.getId(), order.getOrderNo(), e.getMessage());
                }
            }
            
            log.info("✅ 订单超时检查完成: 成功取消 {} 个，失败 {} 个", successCount, failCount);
            
        } catch (Exception e) {
            log.error("❌ 订单超时检查任务执行失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 取消单个超时订单
     */
    private void cancelSingleOrder(Order order) {
        log.info("🔄 正在取消超时订单: orderId={}, orderNo={}, 创建时间={}", 
                order.getId(), order.getOrderNo(), order.getCreateTime());
        
        // 1. 恢复商品库存
        List<OrderItem> orderItems = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        
        for (OrderItem item : orderItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                int newStock = product.getStock() + item.getQuantity();
                product.setStock(newStock);
                productMapper.updateById(product);
                log.info("   ✅ 库存恢复: 商品={}, 数量+{}, 新库存={}", 
                        product.getName(), item.getQuantity(), newStock);
            }
        }
        
        // 2. 更新订单状态为已取消
        order.setOrderStatus(5); // 已取消
        order.setCancelReason("订单超时未支付，系统自动取消");
        order.setCancelTime(DateTimeUtil.now());
        order.setUpdateTime(DateTimeUtil.now());
        orderMapper.updateById(order);
        
        // 3. ✅ 释放已锁定的优惠券
        if (order.getCouponId() != null) {
            LambdaQueryWrapper<UserCoupon> couponWrapper = new LambdaQueryWrapper<>();
            couponWrapper.eq(UserCoupon::getCouponId, order.getCouponId())
                         .eq(UserCoupon::getUserId, order.getUserId())
                         .eq(UserCoupon::getStatus, 3) // 已锁定
                         .last("LIMIT 1"); // 防止多条记录导致selectOne报错
            UserCoupon lockedCoupon = userCouponMapper.selectOne(couponWrapper);
            if (lockedCoupon != null) {
                lockedCoupon.setStatus(0); // 恢复为未使用
                userCouponMapper.updateById(lockedCoupon);
                log.info("   ✅ 优惠券已释放: userCouponId={}, couponId={}", 
                        lockedCoupon.getId(), order.getCouponId());
            }
        }
        
        // 4. 记录取消日志
        OrderLog orderLog = new OrderLog();
        orderLog.setOrderId(order.getId());
        orderLog.setOrderStatus(5);  // 新状态：已取消
        orderLog.setOperatorId(0L); // 系统操作
        orderLog.setOperatorType(2); // 系统（根据实体定义：1-用户 2-系统 3-管理员）
        orderLog.setOperation("系统自动取消");
        orderLog.setRemark("订单超过" + autoCancelMinutes + "分钟未支付，系统自动取消");
        orderLog.setCreateTime(DateTimeUtil.now());
        orderLogMapper.insert(orderLog);
        
        log.info("   ✅ 订单已取消: orderNo={}", order.getOrderNo());
    }
}
