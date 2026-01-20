package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 导航图标库实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("navigation_icon")
public class NavigationIcon {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 图标名称
     */
    @TableField("name")
    private String name;

    /**
     * 图标URL
     */
    @TableField("url")
    private String url;

    /**
     * 分类
     */
    @TableField("category")
    private String category;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
