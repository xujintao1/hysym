package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统图标配置实体类
 * 用于管理小程序中各个位置的图标
 */
@Data
@TableName("system_icon")
public class SystemIcon {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 图标唯一标识，如 nav_member, search_icon
     */
    private String iconKey;

    /**
     * 图标名称（显示用）
     */
    private String iconName;

    /**
     * 分组：home_nav(首页导航), home_anime(二次元标签), home_service(门店服务), home_fixed(首页固定)
     */
    private String iconGroup;

    /**
     * 图标URL（上传后的地址）
     */
    private String iconUrl;

    /**
     * 图标类型：svg, png
     */
    private String iconType;

    /**
     * 图标属性配置（颜色、大小、圆角等，JSON格式）
     */
    private String attributes;

    /**
     * 跳转链接URL
     */
    private String linkUrl;

    /**
     * 跳转类型：page-小程序页面, webview-H5, miniprogram-其他小程序
     */
    private String linkType;

    /**
     * 图标版本号
     */
    private String version;

    /**
     * 默认图标（本地路径或默认URL）
     */
    private String defaultIcon;

    /**
     * 排序顺序
     */
    private Integer sortOrder;

    /**
     * 是否启用：1-启用，0-禁用
     */
    private Integer isActive;

    /**
     * 图标描述/用途说明
     */
    private String description;

    /**
     * 页面位置描述
     */
    private String pageLocation;

    /**
     * 草稿图标URL（未发布）
     */
    private String draftIconUrl;

    /**
     * 是否有未发布草稿
     */
    private Integer hasDraft;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
