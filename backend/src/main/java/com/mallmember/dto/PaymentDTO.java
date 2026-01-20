package com.mallmember.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 支付请求DTO
 */
@Data
public class PaymentDTO {
    
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    /**
     * 支付方式：1-微信支付 2-余额支付
     */
    @NotNull(message = "支付方式不能为空")
    private Integer paymentType;
}
