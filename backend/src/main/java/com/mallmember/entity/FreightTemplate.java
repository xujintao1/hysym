package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运费模板实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("freight_template")
public class FreightTemplate {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模板名称
     */
    @TableField("template_name")
    private String name;

    /**
     * 计费方式：1-按件数 2-按重量 3-按体积
     */
    @TableField("template_type")
    private Integer chargeType;

    /**
     * 是否包邮：1-是 0-否
     */
    @TableField("is_free_shipping")
    private Integer isFreeShipping;

    /**
     * 包邮金额门槛
     */
    @TableField("free_shipping_amount")
    private BigDecimal freeThreshold;

    /**
     * 包邮件数门槛
     */
    @TableField("free_shipping_count")
    private Integer freeShippingCount;

    /**
     * 默认首件/首重
     */
    @TableField("default_first_unit")
    private BigDecimal firstAmount;

    /**
     * 默认首费
     */
    @TableField("default_first_fee")
    private BigDecimal firstFee;

    /**
     * 默认续件/续重
     */
    @TableField("default_continue_unit")
    private BigDecimal continueAmount;

    /**
     * 默认续费
     */
    @TableField("default_continue_fee")
    private BigDecimal continueFee;

    /**
     * 状态：1启用 0禁用
     */
    @TableField("status")
    private Integer status;

    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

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
