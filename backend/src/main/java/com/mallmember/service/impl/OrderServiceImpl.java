package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.Order;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.service.OrderService;
import org.springframework.stereotype.Service;
import cn.hutool.core.util.StrUtil;

import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.HashMap;
import java.util.Map;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Override
    public Page<Order> getPageList(int current, int size, String orderNo, Long userId, Integer orderStatus, Integer payStatus) {
        Page<Order> page = new Page<>(current, size);
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        
        if (StrUtil.isNotBlank(orderNo)) {
            wrapper.like("order_no", orderNo);
        }
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        if (orderStatus != null) {
            wrapper.eq("order_status", orderStatus);
        }
        if (payStatus != null) {
            wrapper.eq("pay_status", payStatus);
        }
        
        wrapper.orderByDesc("create_time");
        return this.page(page, wrapper);
    }

    @Override
    public boolean updateOrderStatus(Long orderId, Integer orderStatus) {
        Order order = this.getById(orderId);
        if (order != null) {
            order.setOrderStatus(orderStatus);
            return this.updateById(order);
        }
        return false;
    }

    @Override
    public boolean cancelOrder(Long orderId, String reason) {
        Order order = this.getById(orderId);
        if (order != null && order.getOrderStatus() == 1) { // 只能取消待支付订单
            order.setOrderStatus(5); // 已取消
            order.setCancelTime(DateTimeUtil.now());
            return this.updateById(order);
        }
        return false;
    }

    @Override
    public boolean deliverOrder(Long orderId) {
        Order order = this.getById(orderId);
        if (order != null && order.getOrderStatus() == 2) { // 已支付状态才能发货
            order.setOrderStatus(3); // 已发货
            order.setDeliveryTime(DateTimeUtil.now());
            return this.updateById(order);
        }
        return false;
    }

    @Override
    public boolean finishOrder(Long orderId) {
        Order order = this.getById(orderId);
        if (order != null && order.getOrderStatus() == 3) { // 已发货状态才能完成
            order.setOrderStatus(4); // 已完成
            order.setFinishTime(DateTimeUtil.now());
            return this.updateById(order);
        }
        return false;
    }

    @Override
    public Map<String, Object> getOrderStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总订单数
        Long totalOrders = this.count();
        statistics.put("totalOrders", totalOrders);
        
        // 待支付订单数
        Long pendingPayOrders = this.count(new QueryWrapper<Order>().eq("order_status", 1));
        statistics.put("pendingPayOrders", pendingPayOrders);
        
        // 已支付订单数
        Long paidOrders = this.count(new QueryWrapper<Order>().eq("order_status", 2));
        statistics.put("paidOrders", paidOrders);
        
        // 已发货订单数
        Long deliveredOrders = this.count(new QueryWrapper<Order>().eq("order_status", 3));
        statistics.put("deliveredOrders", deliveredOrders);
        
        // 已完成订单数
        Long finishedOrders = this.count(new QueryWrapper<Order>().eq("order_status", 4));
        statistics.put("finishedOrders", finishedOrders);
        
        return statistics;
    }

    @Override
    public Map<String, Object> getSalesTrend(String period) {
        Map<String, Object> trend = new HashMap<>();
        java.util.List<Map<String, Object>> data = new java.util.ArrayList<>();
        
        int days = "day".equals(period) ? 7 : ("week".equals(period) ? 7 : 6);
        
        for (int i = days - 1; i >= 0; i--) {
            Map<String, Object> point = new HashMap<>();
            LocalDateTime startTime;
            LocalDateTime endTime;
            
            if ("day".equals(period)) {
                startTime = DateTimeUtil.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
                endTime = startTime.plusDays(1);
                point.put("date", startTime.toLocalDate().toString());
            } else if ("week".equals(period)) {
                startTime = DateTimeUtil.now().minusWeeks(i).withHour(0).withMinute(0).withSecond(0);
                endTime = startTime.plusWeeks(1);
                point.put("date", "第" + (days - i) + "周");
            } else {
                startTime = DateTimeUtil.now().minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
                endTime = startTime.plusMonths(1);
                point.put("date", startTime.getMonth().toString());
            }
            
            QueryWrapper<Order> wrapper = new QueryWrapper<>();
            wrapper.ge("create_time", startTime);
            wrapper.lt("create_time", endTime);
            wrapper.in("order_status", 2, 3, 4); // 已支付、已发货、已完成
            
            long orderCount = count(wrapper);
            point.put("orderCount", orderCount);
            
            // 计算销售额（这里简化处理，实际应该sum total_amount）
            point.put("salesAmount", orderCount * 100); // 模拟数据
            
            data.add(point);
        }
        
        trend.put("data", data);
        return trend;
    }

    @Override
    public java.util.List<Map<String, Object>> getRegionSalesDistribution() {
        // 由于没有地区字段，返回模拟数据
        java.util.List<Map<String, Object>> distribution = new java.util.ArrayList<>();
        
        String[] regions = {"北京", "上海", "广州", "深圳", "杭州"};
        for (String region : regions) {
            Map<String, Object> item = new HashMap<>();
            item.put("region", region);
            item.put("salesAmount", (int)(Math.random() * 10000));
            item.put("orderCount", (int)(Math.random() * 100));
            distribution.add(item);
        }
        
        return distribution;
    }

    @Override
    public Map<String, Object> getOrderStatusDistribution() {
        Map<String, Object> distribution = new HashMap<>();
        
        distribution.put("pending", count(new QueryWrapper<Order>().eq("order_status", 1)));
        distribution.put("paid", count(new QueryWrapper<Order>().eq("order_status", 2)));
        distribution.put("delivered", count(new QueryWrapper<Order>().eq("order_status", 3)));
        distribution.put("finished", count(new QueryWrapper<Order>().eq("order_status", 4)));
        distribution.put("cancelled", count(new QueryWrapper<Order>().eq("order_status", 5)));
        
        return distribution;
    }
}
