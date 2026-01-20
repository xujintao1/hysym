package com.mallmember.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 调整余额 DTO
 */
@Data
public class AdjustBalanceDTO {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "金额不能为空")
    private BigDecimal amount;
    
    @NotNull(message = "类型不能为空")
    private Integer type; // 1增加 2减少
    
    @NotBlank(message = "原因不能为空")
    private String reason;
    
    private String remark;
}
