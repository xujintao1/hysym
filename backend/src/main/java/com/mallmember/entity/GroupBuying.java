package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("group_buying")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public class GroupBuying {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动名称
     */
    @TableField("activity_name")
    private String activityName;

    @TableField("product_id")
    private Long productId;

    /**
     * 商品名称
     */
    @TableField("product_name")
    private String productName;

    /**
     * 商品图片
     */
    @TableField("product_image")
    private String productImage;

    @TableField("promotion_id")
    private Long promotionId;

    /**
     * 原价
     */
    @TableField("original_price")
    private BigDecimal originalPrice;

    @TableField("group_price")
    private BigDecimal groupPrice;

    /**
     * 库存
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 总销量
     */
    @TableField("total_sold")
    private Integer totalSold;

    @TableField("min_people")
    private Integer minPeople;

    @TableField("max_people")
    private Integer maxPeople;

    @TableField("current_people")
    private Integer currentPeople;

    @TableField("success_count")
    private Integer successCount;

    @TableField("status")
    private Integer status;

    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
