package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户优惠券实体
 */
@Data
@TableName("user_coupon")
public class UserCoupon {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 优惠券ID
     */
    private Long couponId;
    
    /**
     * 状态：0-未使用 1-已使用 2-已过期
     */
    private Integer status;
    
    /**
     * 领取时间
     */
    private LocalDateTime receiveTime;
    
    /**
     * 使用时间
     */
    private LocalDateTime useTime;
    
    /**
     * 使用订单ID
     */
    private Long orderId;
    
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 来源：RECEIVE-领取 EXCHANGE-积分兑换 GIFT-赠送
     */
    private String source;
    
    /**
     * 核销时间
     */
    private LocalDateTime verifyTime;
    
    /**
     * 核销商户ID
     */
    private Long verifyShopId;
    
    /**
     * 核销人ID
     */
    private Long verifyUserId;
    
    // 来源常量
    public static final String SOURCE_RECEIVE = "RECEIVE";
    public static final String SOURCE_EXCHANGE = "EXCHANGE";
    public static final String SOURCE_GIFT = "GIFT";
    public static final String SOURCE_LOTTERY = "LOTTERY";
}
