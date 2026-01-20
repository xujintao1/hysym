package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商户资料审核日志实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("shop_audit_log")
public class ShopAuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日志ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 审核类型：CREATE-新建，UPDATE-修改
     */
    @TableField("audit_type")
    private String auditType;

    /**
     * 变更前的数据（JSON格式）
     */
    @TableField("old_data")
    private String oldData;

    /**
     * 变更后的数据（JSON格式）
     */
    @TableField("new_data")
    private String newData;

    /**
     * 变更的字段列表（逗号分隔）
     */
    @TableField("changed_fields")
    private String changedFields;

    /**
     * 审核状态：0-待审核，1-审核通过，2-审核拒绝
     */
    @TableField("audit_status")
    private Integer auditStatus;

    /**
     * 审核备注
     */
    @TableField("audit_remark")
    private String auditRemark;

    /**
     * 提交时间
     */
    @TableField(value = "submit_time", fill = FieldFill.INSERT)
    private LocalDateTime submitTime;

    /**
     * 审核时间
     */
    @TableField("audit_time")
    private LocalDateTime auditTime;

    /**
     * 提交人ID（商户用户ID）
     */
    @TableField("submitter_id")
    private Long submitterId;

    /**
     * 审核人ID
     */
    @TableField("auditor_id")
    private Long auditorId;

    // 非数据库字段，用于前端显示
    @TableField(exist = false)
    private String shopName;

    @TableField(exist = false)
    private String submitterName;

    @TableField(exist = false)
    private String auditorName;
}
