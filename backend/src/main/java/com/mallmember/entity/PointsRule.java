package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 积分规则实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("points_rule")
public class PointsRule {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 规则名称
     */
    @TableField("rule_name")
    private String ruleName;

    /**
     * 规则类型：SIGN_IN/CONSUME/SHARE/REVIEW/INVITE/BIRTHDAY/REGISTER
     */
    @TableField("rule_type")
    private String ruleType;

    /**
     * 积分数量
     */
    @TableField("points")
    private Integer points;

    /**
     * 有效期（天）0表示永久
     */
    @TableField("valid_days")
    private Integer validDays;

    /**
     * 规则说明
     */
    @TableField("description")
    private String description;

    /**
     * 状态：1启用 0禁用
     */
    @TableField("status")
    private Integer status;

    /**
     * 扩展配置（JSON格式）
     */
    @TableField("extra")
    private String extra;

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
