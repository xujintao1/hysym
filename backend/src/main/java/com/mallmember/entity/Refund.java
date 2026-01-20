package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 退款实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("refund")
public class Refund {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 退款单号
     */
    @TableField("refund_no")
    private String refundNo;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 订单号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 店铺ID（关联查询填充）
     */
    @TableField(exist = false)
    private Long shopId;

    /**
     * 店铺名称（关联查询填充）
     */
    @TableField(exist = false)
    private String shopName;

    /**
     * 店铺地址（关联查询填充）
     */
    @TableField(exist = false)
    private String shopAddress;

    /**
     * 支付订单号（关联查询填充，用于微信对账）
     */
    @TableField(exist = false)
    private String paymentNo;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 退款金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 退款原因
     */
    @TableField("reason")
    private String reason;

    /**
     * 退款凭证图片（逗号分隔的URL字符串）
     */
    @TableField("images")
    @JsonIgnore
    private String images;

    /**
     * 退款凭证图片列表（用于前端展示）
     */
    @TableField(exist = false)
    private List<String> refundImages;

    /**
     * 状态：1待审核 2已同意 3已拒绝 4已退款
     */
    @TableField("status")
    private Integer status;

    /**
     * 获取退款凭证图片列表
     */
    public List<String> getRefundImages() {
        if (images == null || images.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(images.split(","));
    }

    /**
     * 设置退款凭证图片列表
     */
    public void setRefundImages(List<String> refundImages) {
        this.refundImages = refundImages;
        if (refundImages != null && !refundImages.isEmpty()) {
            this.images = String.join(",", refundImages);
        }
    }

    /**
     * 退款方式：1原路 2余额
     */
    @TableField("refund_method")
    private Integer refundMethod;

    /**
     * 审核备注
     */
    @TableField("audit_remark")
    private String auditRemark;

    /**
     * 审核人
     */
    @TableField("audit_by")
    private String auditBy;

    /**
     * 审核时间
     */
    @TableField("audit_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime auditTime;

    /**
     * 退款时间
     */
    @TableField("refund_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime refundTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
