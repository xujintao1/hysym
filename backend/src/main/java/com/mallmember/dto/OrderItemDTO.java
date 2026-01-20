package com.mallmember.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单商品项DTO
 */
@Data
public class OrderItemDTO {
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * SKU ID（可选）
     */
    private Long skuId;
    
    /**
     * 商品数量
     */
    private Integer quantity;
    
    /**
     * 商品单价
     */
    private BigDecimal price;
    
    /**
     * 商品名称（可选，用于显示）
     */
    private String productName;
}
