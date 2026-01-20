package com.mallmember.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 创建订单DTO
 */
@Data
public class CreateOrderDTO {
    
    /**
     * 收货地址ID（门店自提时可以为空）
     */
    private Long addressId;
    
    /**
     * 购物车商品ID列表（从购物车下单）
     */
    private List<Long> cartIds;
    
    /**
     * 直接购买商品列表（立即购买）
     */
    private List<OrderItemDTO> items;
    
    /**
     * 优惠券ID
     */
    private Long couponId;
    
    /**
     * 买家留言
     */
    private String buyerMessage;
    
    /**
     * 配送方式：1-快递配送，2-到店自提（默认为1）
     */
    private Integer deliveryType;
    
    @Data
    public static class OrderItemDTO {
        private Long productId;
        private Integer quantity;
        private String skuName;  // 商品规格
    }
}
