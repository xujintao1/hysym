package com.mallmember.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户优惠券VO
 */
@Data
public class UserCouponVO {
    
    private Long id;
    private Long couponId;
    private String couponCode;
    private String couponName;
    private String name;  // ✅ 优惠券名称（前端使用）
    private String couponType;  // 修改为String类型，与Coupon.type一致（CASH/DISCOUNT）
    private String couponCategory;  // 优惠券分类：SHOP/BRAND/CATEGORY/UNIVERSAL
    private BigDecimal amount;  // 优惠券面额
    private BigDecimal discountAmount;
    private BigDecimal minAmount;
    private BigDecimal maxDiscount;
    private String description;  // ✅ 优惠券描述
    
    // ✅ 添加使用范围相关字段
    private Long shopId;           // 店铺ID（店铺券）
    private String shopName;       // 店铺名称（店铺券）
    private String shopAddress;    // 店铺地址（店铺券）
    private String brandName;      // 品牌名称（品牌券）
    private String categoryName;   // 品类名称（品类券）
    
    private Integer status;
    private String statusText;
    private String source;  // 来源：RECEIVE-领取 EXCHANGE-积分兑换 GIFT-赠送
    private LocalDateTime receiveTime;
    private LocalDateTime expireTime;
    private LocalDateTime startTime;  // ✅ 优惠券开始时间
    private LocalDateTime endTime;    // ✅ 优惠券结束时间
    private Boolean canUse;
    private String unusableReason;
}
