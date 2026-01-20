package com.mallmember.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 积分规则 DTO
 */
@Data
public class PointsRuleDTO {
    
    @NotBlank(message = "规则名称不能为空")
    private String ruleName;
    
    @NotBlank(message = "规则类型不能为空")
    private String ruleType;
    
    @NotNull(message = "积分数量不能为空")
    private Integer points;
    
    private Integer validDays;
    
    private String description;
    
    @NotNull(message = "状态不能为空")
    private Integer status;
    
    private JsonNode extra;  // 改为JsonNode以支持对象和字符串
}
