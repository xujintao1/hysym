package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图标操作日志实体类
 */
@Data
@TableName("system_icon_log")
public class SystemIconLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作类型：upload-上传，update-更新，delete-删除，rollback-回退，publish-发布
     */
    private String operationType;

    /**
     * 图标标识（单个图标操作时）
     */
    private String iconKey;

    /**
     * 图标名称
     */
    private String iconName;

    /**
     * 操作前版本
     */
    private String versionBefore;

    /**
     * 操作后版本
     */
    private String versionAfter;

    /**
     * 操作详情（JSON格式）
     */
    private String detail;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 操作人IP
     */
    private String operatorIp;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
