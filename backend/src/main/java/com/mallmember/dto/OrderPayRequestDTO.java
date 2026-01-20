package com.mallmember.dto;

import lombok.Data;

/**
 * 订单支付请求DTO
 */
@Data
public class OrderPayRequestDTO {
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 支付方式: WECHAT-微信支付, BALANCE-会员卡余额
     */
    private String paymentMethod;
    
    /**
     * 用户openid（微信支付时需要）
     */
    private String openid;
}
