package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图标资源库实体类
 */
@Data
@TableName("system_icon_resource")
public class SystemIconResource {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 图标名称
     */
    private String iconName;

    /**
     * 所属分类
     */
    private String category;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 文件类型：svg, png
     */
    private String fileType;

    /**
     * 文件大小（字节）
     */
    private Integer fileSize;

    /**
     * 原始文件名
     */
    private String originalName;

    /**
     * 标签（逗号分隔）
     */
    private String tags;

    /**
     * 备注
     */
    private String remark;

    /**
     * 状态：0-未启用，1-已启用
     */
    private Integer status;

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
