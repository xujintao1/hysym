package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动报名记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("activity_signup_record")
public class ActivitySignupRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动ID
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 扣减的积分数
     */
    @TableField("points_deducted")
    private Integer pointsDeducted;

    /**
     * 报名状态：pending-待审核，approved-已通过，rejected-已拒绝，completed-已完成，cancelled-已取消
     */
    @TableField("signup_status")
    private String signupStatus;

    /**
     * 资格券码
     */
    @TableField("voucher_code")
    private String voucherCode;

    /**
     * 是否已核销：0-未核销，1-已核销
     */
    @TableField("is_checked_in")
    private Boolean isCheckedIn;

    /**
     * 核销时间
     */
    @TableField("check_in_time")
    private LocalDateTime checkInTime;
    
    /**
     * 核销人ID
     */
    @TableField("checked_by")
    private Long checkedBy;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 报名时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // ========== 非数据库字段（关联查询用） ==========
    
    /**
     * 活动标题
     */
    @TableField(exist = false)
    private String activityTitle;
    
    /**
     * 用户昵称
     */
    @TableField(exist = false)
    private String userName;
    
    /**
     * 用户手机号
     */
    @TableField(exist = false)
    private String userPhone;
    
    /**
     * 核销员昵称
     */
    @TableField(exist = false)
    private String verifierName;
}
