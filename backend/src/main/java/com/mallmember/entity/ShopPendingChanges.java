package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商户待审核资料变更实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("shop_pending_changes")
public class ShopPendingChanges implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 关联的审核日志ID
     */
    @TableField("audit_log_id")
    private Long auditLogId;

    /**
     * 待审核-店铺名称
     */
    @TableField("shop_name")
    private String shopName;

    /**
     * 待审核-店铺Logo
     */
    @TableField("shop_logo")
    private String shopLogo;

    /**
     * 待审核-店铺描述
     */
    @TableField("shop_desc")
    private String shopDesc;

    /**
     * 待审核-联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 待审核-店铺地址
     */
    @TableField("address")
    private String address;

    /**
     * 待审核-楼层
     */
    @TableField("floor")
    private String floor;

    /**
     * 待审核-详细位置
     */
    @TableField("location")
    private String location;

    /**
     * 待审核-营业时间
     */
    @TableField("business_hours")
    private String businessHours;

    /**
     * 待审核-店铺分类
     */
    @TableField("category")
    private String category;

    /**
     * 待审核-负责人姓名
     */
    @TableField("contact_name")
    private String contactName;

    /**
     * 待审核-负责人身份证号
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 待审核-门头照片URL
     */
    @TableField("storefront_image")
    private String storefrontImage;

    /**
     * 待审核-营业执照图片URL
     */
    @TableField("business_license")
    private String businessLicense;

    /**
     * 审核状态：0-待审核，1-已通过，2-已拒绝
     */
    @TableField("status")
    private Integer status;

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
