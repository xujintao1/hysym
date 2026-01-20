package com.mallmember.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 收银支付DTO
 */
@Data
public class CashierPayDTO {
    /**
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付方式：CARD-会员卡，WECHAT-微信支付
     */
    private String paymentMethod;
    
    /**
     * 会员卡号（会员卡支付时必填）
     */
    private String cardNo;
    
    /**
     * 用户ID（会员卡支付时必填）
     */
    private Long userId;
    
    /**
     * 备注
     */
    private String remark;
}
