package com.mallmember.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 申请退款DTO
 */
@Data
public class ApplyRefundDTO {
    
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    @NotNull(message = "退款金额不能为空")
    private BigDecimal refundAmount;
    
    @NotNull(message = "退款类型不能为空")
    private Integer refundType; // 1-仅退款 2-退货退款
    
    @NotNull(message = "退款原因不能为空")
    private String refundReason;
}
