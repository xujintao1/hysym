package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 主题标签实体类（用于首页潮玩二次元等专题）
 */
@Data
@TableName("theme_tag")
public class ThemeTag implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主题标签ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 标签名称
     */
    @TableField("tag_name")
    private String tagName;

    /**
     * 标签类型（anime_station-次元小站, beauty_lens-美瞳次元站等）
     */
    @TableField("tag_type")
    private String tagType;

    /**
     * 标签图标URL
     */
    @TableField("icon_url")
    private String iconUrl;

    /**
     * 关联品类ID（可选）
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 关键词（用于商品匹配，多个用逗号分隔）
     */
    @TableField("keywords")
    private String keywords;

    /**
     * 跳转链接类型（page-小程序页面, url-外部链接, category-品类页）
     */
    @TableField("link_type")
    private String linkType;

    /**
     * 跳转链接
     */
    @TableField("link_url")
    private String linkUrl;

    /**
     * 排序权重（数字越大越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态（0-禁用, 1-启用）
     */
    @TableField("status")
    private Integer status;

    /**
     * 所属区域（anime-潮玩二次元, lifestyle-生活服务, food-美食等）
     */
    @TableField("section")
    private String section;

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
