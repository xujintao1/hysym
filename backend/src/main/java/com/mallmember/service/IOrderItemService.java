package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.OrderItem;

import java.util.List;

/**
 * 订单项服务接口
 */
public interface IOrderItemService extends IService<OrderItem> {

    /**
     * 根据订单ID查询订单项列表
     */
    List<OrderItem> getItemsByOrderId(Long orderId);

    /**
     * 批量创建订单项
     */
    boolean batchCreateOrderItems(List<OrderItem> orderItems);

    /**
     * 根据商品ID统计销售数量
     */
    Integer getSaleCountByProductId(Long productId);

    /**
     * 删除订单的所有订单项
     */
    boolean deleteByOrderId(Long orderId);
}
