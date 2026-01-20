package com.mallmember.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 调整积分 DTO
 */
@Data
public class AdjustPointsDTO {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "积分不能为空")
    private Integer points;
    
    @NotNull(message = "类型不能为空")
    private Integer type; // 1增加 2减少
    
    @NotBlank(message = "原因不能为空")
    private String reason;
    
    private String remark;
}
