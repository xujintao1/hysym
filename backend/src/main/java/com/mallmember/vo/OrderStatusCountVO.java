package com.mallmember.vo;

import lombok.Data;

/**
 * 订单状态统计VO
 */
@Data
public class OrderStatusCountVO {
    
    /**
     * 待付款数量
     */
    private Integer pending = 0;
    
    /**
     * 待收货数量
     */
    private Integer shipped = 0;
    
    /**
     * 待提货数量
     */
    private Integer pickup = 0;
    
    /**
     * 退款/售后数量
     */
    private Integer refund = 0;
    
    /**
     * 已完成数量
     */
    private Integer completed = 0;
}
