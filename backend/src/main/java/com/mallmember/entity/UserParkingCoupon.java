package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户停车优惠券实体类
 */
@Data
@TableName("user_parking_coupon")
public class UserParkingCoupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long couponId;
    
    private String couponName;
    
    private Integer discountType;
    
    private BigDecimal discountValue;
    
    private Integer status;
    
    private LocalDateTime receivedAt;
    
    private LocalDateTime usedAt;
    
    private LocalDateTime expiredAt;
    
    private Long parkingRecordId;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
