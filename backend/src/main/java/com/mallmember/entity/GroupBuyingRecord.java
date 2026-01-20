package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 拼团记录实体类
 * 对应表：group_buying_record
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("group_buying_record")
public class GroupBuyingRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 团ID（唯一标识）
     */
    @TableField("group_id")
    private String groupId;

    /**
     * 活动ID
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 团长用户ID
     */
    @TableField("leader_user_id")
    private Long leaderUserId;

    /**
     * 团长昵称
     */
    @TableField("leader_nickname")
    private String leaderNickname;

    /**
     * 团长头像
     */
    @TableField("leader_avatar")
    private String leaderAvatar;

    /**
     * 所需人数
     */
    @TableField("required_members")
    private Integer requiredMembers;

    /**
     * 当前人数
     */
    @TableField("current_members")
    private Integer currentMembers;

    /**
     * 状态：forming-组团中, success-成团, failed-失败
     */
    @TableField("status")
    private String status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 过期时间
     */
    @TableField("expire_time")
    private LocalDateTime expireTime;

    /**
     * 成团时间
     */
    @TableField("success_time")
    private LocalDateTime successTime;
}
