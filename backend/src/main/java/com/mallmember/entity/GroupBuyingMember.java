package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 拼团参与者实体类
 * 对应表：group_buying_member
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("group_buying_member")
public class GroupBuyingMember {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 团ID
     */
    @TableField("group_id")
    private String groupId;

    /**
     * 拼团记录ID
     */
    @TableField("record_id")
    private Long recordId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 头像
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 参团时间
     */
    @TableField(value = "join_time", fill = FieldFill.INSERT)
    private LocalDateTime joinTime;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;
}
