package com.mallmember.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 店内收银DTO
 */
@Data
public class CashierDTO {
    
    /**
     * 顾客ID（可选，用于会员优惠）
     */
    private Long customerId;
    
    /**
     * 商品列表
     */
    private List<OrderItemDTO> items;
    
    /**
     * 优惠券ID（可选）
     */
    private Long couponId;
    
    /**
     * 积分抵扣（可选）
     */
    private Integer pointsDeduction;
    
    /**
     * 支付方式：1-微信支付，2-会员卡支付，3-现金支付
     */
    private Integer paymentType;
    
    /**
     * 会员卡支付金额（paymentType=2时使用）
     */
    private BigDecimal cardPayAmount;
    
    /**
     * 订单备注
     */
    private String remark;
}
