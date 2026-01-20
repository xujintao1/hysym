package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Order;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {
    
    /**
     * 分页查询订单
     */
    Page<Order> getPageList(int current, int size, String orderNo, Long userId, Integer orderStatus, Integer payStatus);
    
    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(Long orderId, Integer orderStatus);
    
    /**
     * 取消订单
     */
    boolean cancelOrder(Long orderId, String reason);
    
    /**
     * 订单发货
     */
    boolean deliverOrder(Long orderId);
    
    /**
     * 完成订单
     */
    boolean finishOrder(Long orderId);
    
    /**
     * 获取订单统计数据
     */
    java.util.Map<String, Object> getOrderStatistics();

    /**
     * 获取销售趋势
     */
    java.util.Map<String, Object> getSalesTrend(String period);

    /**
     * 获取地区销售分布
     */
    java.util.List<java.util.Map<String, Object>> getRegionSalesDistribution();

    /**
     * 获取订单状态分布
     */
    java.util.Map<String, Object> getOrderStatusDistribution();
}
