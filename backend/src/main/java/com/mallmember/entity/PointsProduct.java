package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分商品实体类
 */
@Data
@TableName("points_product")
public class PointsProduct implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 商品描述
     */
    private String description;

    /**
     * 商品图片URL
     */
    private String image;

    /**
     * 所需积分
     */
    private Integer pointsPrice;

    /**
     * 原价（市场价，仅展示用）
     */
    private BigDecimal originalPrice;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * 已兑换数量
     */
    private Integer exchangedCount;

    /**
     * 分类：GENERAL-通用/COUPON-优惠券/GIFT-礼品/VIRTUAL-虚拟商品
     */
    private String category;

    /**
     * 关联优惠券ID（当category=COUPON时）
     */
    private Long couponId;

    /**
     * 状态：0-下架 1-上架
     */
    private Integer status;

    /**
     * 排序（越大越靠前）
     */
    private Integer sortOrder;

    /**
     * 每人限兑数量（0表示不限）
     */
    private Integer limitPerUser;

    /**
     * 兑换开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    /**
     * 兑换结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedAt;

    // 分类常量
    public static final String CATEGORY_GENERAL = "GENERAL";
    public static final String CATEGORY_COUPON = "COUPON";
    public static final String CATEGORY_GIFT = "GIFT";
    public static final String CATEGORY_VIRTUAL = "VIRTUAL";

    // 状态常量
    public static final int STATUS_OFF = 0;
    public static final int STATUS_ON = 1;
    
    /**
     * 有效期说明
     */
    private String validPeriod;
    
    /**
     * 使用时间说明
     */
    private String useTime;
    
    /**
     * 使用须知（多条，JSON数组格式存储）
     */
    private String useNotice;
    
    /**
     * 关联优惠券的实时剩余库存（非数据库字段）
     */
    @TableField(exist = false)
    private Integer couponRemainingStock;
}
