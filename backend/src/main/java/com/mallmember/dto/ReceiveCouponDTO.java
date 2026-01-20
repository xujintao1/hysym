package com.mallmember.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 领取优惠券DTO
 */
@Data
public class ReceiveCouponDTO {
    
    @NotNull(message = "优惠券ID不能为空")
    private Long couponId;
}
