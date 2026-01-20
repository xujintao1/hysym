package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;

/**
 * 优惠券实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("coupon")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public class Coupon {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 优惠券名称
     */
    @TableField("name")
    private String name;

    /**
     * 优惠券编码
     */
    @TableField("coupon_code")
    private String couponCode;

    /**
     * 优惠券分类：CATEGORY-品类券 / BRAND-品牌券
     */
    @TableField("coupon_category")
    private String couponCategory;

    /**
     * 品类ID（品类券使用）
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 品类名称
     */
    @TableField("category_name")
    private String categoryName;

    /**
     * 品牌ID（品牌券使用）
     */
    @TableField("brand_id")
    private Long brandId;

    /**
     * 品牌名称
     */
    @TableField("brand_name")
    private String brandName;

    /**
     * 店铺ID（店铺券专用）
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 店铺名称（冗余存储）
     */
    @TableField("shop_name")
    private String shopName;

    /**
     * 店铺位置（冗余存储）
     */
    @TableField("shop_location")
    private String shopLocation;

    /**
     * 店铺地址（关联查询填充）
     */
    @TableField(exist = false)
    private String shopAddress;

    /**
     * 详细描述
     */
    @TableField("description")
    private String description;

    /**
     * 品牌Logo
     */
    @TableField("brand_logo")
    private String brandLogo;

    /**
     * 封面图片
     */
    @TableField("cover_image")
    private String coverImage;

    /**
     * 类型：CASH-代金券 / DISCOUNT-折扣券
     */
    @TableField("type")
    private String type;

    /**
     * 面额/折扣值
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 最低消费金额
     */
    @TableField("min_amount")
    private BigDecimal minAmount;

    /**
     * 发行总数
     */
    @TableField("total_count")
    private Integer totalCount;

    /**
     * 已领取数量
     */
    @TableField("received_count")
    private Integer receivedCount;

    /**
     * 已使用数量
     */
    @TableField("used_count")
    private Integer usedCount;

    /**
     * 每人限领数量
     */
    @TableField("limit_per_user")
    private Integer limitPerUser;

    /**
     * 有效期类型：FIXED-固定日期 / RELATIVE-相对天数
     */
    @TableField("validity_type")
    private String validityType;

    /**
     * 有效天数（相对天数）
     */
    @TableField("valid_days")
    private Integer validDays;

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
     * 使用范围描述
     */
    @TableField("scope")
    private String scope;

    /**
     * 使用规则（JSON格式）
     */
    @TableField("rules")
    private String rules;

    /**
     * 状态：0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否在领券中心展示
     */
    @TableField("is_shown")
    private Integer isShown;


    /**
     * 优先级（数字越大优先级越高）
     */
    @TableField("priority")
    private Integer priority;

    /**
     * 排序（数字越小越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;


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
     * 删除标记
     */
    @TableField("deleted")
    private Integer deleted;

    /**
     * 获取优惠金额（用于订单计算）
     * 对于代金券，返回面额
     * 对于折扣券，需要根据原价计算
     */
    public BigDecimal getDiscountAmount() {
        if ("CASH".equals(this.type)) {
            return this.amount;
        }
        return BigDecimal.ZERO;
    }

    /**
     * 计算折扣后金额
     * @param originalAmount 原始金额
     * @return 折扣后金额
     */
    public BigDecimal calculateDiscountedAmount(BigDecimal originalAmount) {
        if (originalAmount == null) {
            return BigDecimal.ZERO;
        }
        
        if ("CASH".equals(this.type)) {
            // 代金券：直接减去面额
            BigDecimal result = originalAmount.subtract(this.amount);
            return result.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : result;
        } else if ("DISCOUNT".equals(this.type)) {
            // 折扣券：按折扣比例计算，amount表示折扣率（如0.8表示8折）
            return originalAmount.multiply(this.amount).setScale(2, java.math.RoundingMode.HALF_UP);
        }
        
        return originalAmount;
    }

    /**
     * 判断是否可用
     * @return true-可用，false-不可用
     */
    public boolean isAvailable() {
        if (this.status == null || this.status != 1) {
            return false;
        }
        
        LocalDateTime now = DateTimeUtil.now();
        if (this.startTime != null && now.isBefore(this.startTime)) {
            return false;
        }
        
        if (this.endTime != null && now.isAfter(this.endTime)) {
            return false;
        }
        
        // 检查库存
        if (this.totalCount != null && this.receivedCount != null) {
            return this.receivedCount < this.totalCount;
        }
        
        return true;
    }

    /**
     * 获取剩余数量
     */
    public Integer getRemainingCount() {
        if (this.totalCount == null || this.receivedCount == null) {
            return 0;
        }
        return Math.max(0, this.totalCount - this.receivedCount);
    }

}
