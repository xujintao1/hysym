package com.mallmember.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 导航 DTO
 */
@Data
public class NavigationDTO {
    
    @NotBlank(message = "导航名称不能为空")
    private String name;
    
    private String icon;
    
    @NotBlank(message = "类型不能为空")
    private String type;
    
    @NotBlank(message = "跳转目标不能为空")
    private String target;
    
    private String badge;
    
    private Integer sortOrder;
    
    @NotNull(message = "状态不能为空")
    private Integer status;
}
