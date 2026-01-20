package com.mallmember.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 订单发货 DTO
 */
@Data
public class DeliverDTO {
    
    @NotBlank(message = "物流公司不能为空")
    private String logisticsCompany;
    
    @NotBlank(message = "物流公司代码不能为空")
    private String logisticsCode;
    
    @NotBlank(message = "物流单号不能为空")
    private String trackingNumber;
}
