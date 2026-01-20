package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 店铺实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("shop")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public class Shop implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 店铺ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 店铺名称
     */
    @TableField("shop_name")
    private String shopName;

    /**
     * 店铺Logo
     */
    @TableField("shop_logo")
    private String shopLogo;

    /**
     * 营业执照图片URL
     */
    @TableField("business_license")
    private String businessLicense;

    /**
     * 门头照片URL
     */
    @TableField("storefront_image")
    private String storefrontImage;

    /**
     * 负责人姓名
     */
    @TableField("contact_name")
    private String contactName;

    /**
     * 负责人身份证号
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 店铺所有者用户ID
     */
    @TableField("owner_user_id")
    private Long ownerUserId;

    /**
     * 店铺描述
     */
    @TableField("shop_desc")
    private String shopDesc;

    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 店铺地址
     */
    @TableField("address")
    private String address;

    /**
     * 营业时间
     */
    @TableField("business_hours")
    private String businessHours;

    /**
     * 分类（全部、儿童、娱乐、生活、购物、餐饮等）
     */
    @TableField("category")
    private String category;

    /**
     * 分类ID（关联product_category表的id）
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 楼层（如：1F、2F、3F、4F等）
     */
    @TableField("floor")
    private String floor;

    /**
     * 具体位置（如：1F-1065）
     */
    @TableField("location")
    private String location;

    /**
     * 经度（用于导航）
     */
    @TableField("longitude")
    private String longitude;

    /**
     * 纬度（用于导航）
     */
    @TableField("latitude")
    private String latitude;

    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态：0-停业，1-营业
     */
    @TableField("status")
    private Integer status;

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
     * 是否有待审核的资料变更：0-无，1-有
     */
    @TableField("has_pending_changes")
    private Integer hasPendingChanges;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
