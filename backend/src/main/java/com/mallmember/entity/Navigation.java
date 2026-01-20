package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 导航管理实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("navigation")
public class Navigation {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 导航名称
     */
    @TableField("name")
    private String name;

    /**
     * 图标URL
     */
    @TableField("icon")
    private String icon;

    /**
     * 类型：page/category/external
     */
    @TableField("type")
    private String type;

    /**
     * 跳转目标
     */
    @TableField("target")
    private String target;

    /**
     * 角标文字
     */
    @TableField("badge")
    private String badge;

    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态：1启用 0禁用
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
