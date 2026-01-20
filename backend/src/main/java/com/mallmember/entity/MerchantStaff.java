package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商户员工实体类
 * 用于支持一个店铺多个员工登录
 */
@Data
@TableName("merchant_staff")
public class MerchantStaff {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 用户ID（微信用户）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 角色：owner-店主, manager-管理员, staff-店员
     */
    @TableField("role")
    private String role;

    /**
     * 员工在店铺内的昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 联系电话
     */
    @TableField("phone")
    private String phone;

    /**
     * 状态：0-禁用, 1-正常
     */
    @TableField("status")
    private Integer status;

    /**
     * 邀请码
     */
    @TableField("invite_code")
    private String inviteCode;

    /**
     * 加入时间
     */
    @TableField("joined_at")
    private LocalDateTime joinedAt;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    /**
     * 用户信息（非数据库字段，用于关联查询）
     */
    @TableField(exist = false)
    private MemberUser userInfo;
}
