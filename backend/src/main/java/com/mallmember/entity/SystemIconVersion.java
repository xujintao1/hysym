package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图标配置版本记录实体类
 */
@Data
@TableName("system_icon_version")
public class SystemIconVersion {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 版本号，如v1.0.1
     */
    private String version;

    /**
     * 更新内容描述
     */
    private String updateContent;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 图标配置快照（JSON格式）
     */
    @TableField("icon_snapshot")
    private String iconSnapshot;

    /**
     * 是否当前生效版本：1-是，0-否
     */
    @TableField("is_current")
    private Integer isCurrent;

    /**
     * 操作类型：update-更新，rollback-回退
     */
    @TableField("operation_type")
    private String operationType;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
