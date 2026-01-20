package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("product")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商品名称
     */
    @TableField("product_name")
    private String productName;

    /**
     * 商品编码
     */
    @TableField("product_code")
    private String productCode;

    /**
     * 分类ID
     */
    @TableField("category_id")
    private Long categoryId;
    
    /**
     * 分类名称（不存在于数据库，仅用于传输）
     */
    @TableField(exist = false)
    private String categoryName;

    /**
     * 品牌ID
     */
    @TableField("brand_id")
    private Long brandId;
    
    /**
     * 品牌名称（不存在于数据库，仅用于传输）
     */
    @TableField(exist = false)
    private String brandName;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 主图
     */
    @TableField("main_image")
    private String mainImage;

    /**
     * 商品图片，JSON格式
     */
    @TableField("images")
    private String images;

    /**
     * 售价
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 原价
     */
    @TableField("original_price")
    private BigDecimal originalPrice;

    /**
     * 活动价（非数据库字段，从good_price表查询填充）
     */
    @TableField(exist = false)
    private BigDecimal activityPrice;

    /**
     * 是否参与活动（非数据库字段）
     */
    @TableField(exist = false)
    private Boolean isOnActivity;

    /**
     * 成本价
     */
    @TableField("cost_price")
    private BigDecimal costPrice;

    /**
     * 库存
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 销量
     */
    @TableField("sales_count")
    private Integer salesCount;

    /**
     * 商品描述
     */
    @TableField("description")
    private String description;

    /**
     * 商品规格，JSON格式
     */
    @TableField("specifications")
    private String specifications;

    /**
     * 重量(kg)
     */
    @TableField("weight")
    private BigDecimal weight;

    /**
     * 状态：0-下架，1-上架
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否推荐：0-否，1-是
     */
    @TableField("is_recommend")
    private Integer isRecommend;

    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 审核状态：0-待审核，1-审核通过，2-审核拒绝
     */
    @TableField("audit_status")
    private Integer auditStatus;

    /**
     * 审核备注（拒绝原因等）
     */
    @TableField("audit_remark")
    private String auditRemark;

    /**
     * 审核时间
     */
    @TableField("audit_time")
    private LocalDateTime auditTime;

    /**
     * 审核人ID
     */
    @TableField("auditor_id")
    private Long auditorId;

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
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    // 别名方法，兼容现有代码
    public String getName() {
        return this.productName;
    }

    public String getImage() {
        return this.mainImage;
    }
}
