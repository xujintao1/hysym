package com.mallmember.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 排序 DTO
 */
@Data
public class SortDTO {
    
    @NotNull(message = "ID不能为空")
    private Long id;
    
    @NotNull(message = "排序值不能为空")
    private Integer sortOrder;
}
