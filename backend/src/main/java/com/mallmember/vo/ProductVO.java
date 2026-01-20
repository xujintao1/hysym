package com.mallmember.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品VO - 用于列表展示
 */
@Data
public class ProductVO {
    
    private Long id;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品编码
     */
    private String productCode;
    
    /**
     * 主图
     */
    private String mainImage;
    
    /**
     * 商品图片列表（JSON格式）
     */
    private String images;
    
    /**
     * 商品规格（JSON格式）
     */
    private String specifications;
    
    /**
     * 售价
     */
    private BigDecimal price;
    
    /**
     * 原价
     */
    private BigDecimal originalPrice;
    
    /**
     * 活动价（从good_price表查询填充）
     */
    private BigDecimal activityPrice;
    
    /**
     * 是否参与活动
     */
    private Boolean isOnActivity;
    
    /**
     * 喵街好价状态：null-未参与, 1-促销中, 2-待生效, 3-已结束
     */
    private Integer goodPriceStatus;
    
    /**
     * 喵街好价状态文本：促销中、待生效、已结束
     */
    private String goodPriceStatusText;
    
    /**
     * 喵街好价ID（如果有）
     */
    private Long goodPriceId;
    
    /**
     * 库存
     */
    private Integer stock;
    
    /**
     * 销量
     */
    private Integer salesCount;
    
    /**
     * 商品描述
     */
    private String description;
    
    /**
     * 状态：0-下架，1-上架
     */
    private Integer status;
    
    /**
     * 是否推荐：0-否，1-是
     */
    private Integer isRecommend;
    
    /**
     * 是否热卖：0-否，1-是
     */
    private Integer isHot;
    
    /**
     * 是否新品：0-否，1-是
     */
    private Integer isNew;
    
    /**
     * 店铺ID
     */
    private Long shopId;
    
    /**
     * 店铺名称
     */
    private String shopName;
    
    /**
     * 店铺Logo
     */
    private String shopLogo;
    
    /**
     * 店铺地址
     */
    private String shopAddress;
    
    /**
     * 分类ID（三级分类）
     */
    private Long categoryId;
    
    /**
     * 分类名称（三级分类）
     */
    private String categoryName;
    
    /**
     * 父分类ID（二级分类）
     */
    private Long parentCategoryId;
    
    /**
     * 父分类名称（二级分类）
     */
    private String parentCategoryName;
    
    /**
     * 品牌ID
     */
    private Long brandId;
    
    /**
     * 品牌名称
     */
    private String brandName;
    
    /**
     * 审核状态：0-待审核，1-审核通过，2-审核拒绝
     */
    private Integer auditStatus;
    
    /**
     * 审核备注（拒绝原因等）
     */
    private String auditRemark;
    
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
