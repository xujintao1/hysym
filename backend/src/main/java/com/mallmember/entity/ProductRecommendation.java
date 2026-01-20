package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品推荐实体类（用于首页猜你喜欢等推荐位）
 */
@Data
@TableName("product_recommendation")
public class ProductRecommendation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 推荐ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 推荐位置（home_guess-首页猜你喜欢, home_hot-首页热销, category_hot-分类热销等）
     */
    @TableField("position")
    private String position;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * 商品名称（冗余字段，便于查询）
     */
    @TableField("product_name")
    private String productName;

    /**
     * 商品图片
     */
    @TableField("product_image")
    private String productImage;

    /**
     * 当前价格
     */
    @TableField("price")
    private Double price;

    /**
     * 原价
     */
    @TableField("original_price")
    private Double originalPrice;

    /**
     * 推荐标签（多个用逗号分隔，如：热销,联名款）
     */
    @TableField("tags")
    private String tags;

    /**
     * 所在门店/地点
     */
    @TableField("location")
    private String location;

    /**
     * 排序权重（数字越大越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态（0-禁用, 1-启用）
     */
    @TableField("status")
    private Integer status;

    /**
     * 开始时间（可选，用于限时推荐）
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间（可选）
     */
    @TableField("end_time")
    private LocalDateTime endTime;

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
}
