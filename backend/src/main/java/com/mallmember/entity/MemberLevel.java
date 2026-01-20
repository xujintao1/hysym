package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员等级实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("member_levels")
public class MemberLevel {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;
    
    @TableField("icon")
    private String icon;
    
    @TableField("level")
    private Integer level;

    @TableField("min_points")
    private Integer minPoints;
    
    @TableField("required_points")
    private Integer requiredPoints;

    @TableField("discount")
    private BigDecimal discount;
    
    @TableField("free_parking")
    private Boolean freeParking;
    
    @TableField("points_multiplier")
    private BigDecimal pointsMultiplier;
    
    @TableField("birthday_gift")
    private Boolean birthdayGift;
    
    @TableField("priority_service")
    private Boolean priorityService;
    
    @TableField("exclusive_coupon")
    private Boolean exclusiveCoupon;

    @TableField("description")
    private String description;

    @TableField("status")
    private Integer status;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
