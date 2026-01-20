package com.mallmember.dto;

import lombok.Data;

/**
 * 取消订单DTO
 */
@Data
public class CancelOrderDTO {
    
    /**
     * 取消原因
     */
    private String reason;
}
