package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 喵街好价商品实体类
 */
@Data
@TableName("good_price")
public class GoodPrice {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 店铺名称（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private String shopName;
    
    /**
     * 店铺位置（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private String shopLocation;

    /**
     * 店铺地址（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private String shopAddress;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * 商品名称
     */
    @TableField("product_name")
    private String productName;

    /**
     * 商品图片URL
     */
    @TableField("product_image")
    private String productImage;

    /**
     * 原价
     */
    @TableField("original_price")
    private BigDecimal originalPrice;

    /**
     * 现价
     */
    @TableField("current_price")
    private BigDecimal currentPrice;

    /**
     * 折扣率（如0.5表示5折）
     */
    @TableField("discount_rate")
    private BigDecimal discountRate;

    /**
     * 促销类型：normal-普通特价, flash-秒杀, group-拼团, discount-折扣
     */
    @TableField("promotion_type")
    private String promotionType;

    /**
     * 促销标签（如：限时特惠、新品上市）
     */
    @TableField("promotion_label")
    private String promotionLabel;

    /**
     * 库存数量
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 已售数量
     */
    @TableField("total_sold")
    private Integer totalSold;

    /**
     * 排序（数字越小越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 是否推荐 0-否 1-是
     */
    @TableField("is_recommend")
    private Integer isRecommend;

    /**
     * 是否热卖 0-否 1-是
     */
    @TableField("is_hot")
    private Integer isHot;

    /**
     * 是否新品 0-否 1-是
     */
    @TableField("is_new")
    private Integer isNew;

    /**
     * 开始时间
     */
    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    /**
     * 状态 0-下架 1-上架
     */
    @TableField("status")
    private Integer status;

    /**
     * 关联活动ID（如拼团ID、秒杀ID等）
     */
    @TableField("related_id")
    private Long relatedId;

    /**
     * 关联类型（group_buying, flash_sale等）
     */
    @TableField("related_type")
    private String relatedType;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 是否删除 0-否 1-是
     */
    @TableField("deleted")
    @TableLogic
    private Integer deleted;
}
