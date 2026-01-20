package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 导航点击日志实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("navigation_click_log")
public class NavigationClickLog implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("navigation_id")
    private Long navigationId;

    @TableField("user_id")
    private Long userId;

    @TableField(value = "click_time", fill = FieldFill.INSERT)
    private LocalDateTime clickTime;

    @TableField("ip_address")
    private String ipAddress;

    @TableField("user_agent")
    private String userAgent;
}
