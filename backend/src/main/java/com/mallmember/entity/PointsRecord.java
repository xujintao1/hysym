package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 积分记录实体类
 * 对应数据库表：points_record
 */
@Data
@TableName("points_record")
public class PointsRecord {
    /**
     * 记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 积分变化量（正数为增加，负数为减少）
     */
    @TableField("points")
    private Integer points;

    /**
     * 积分类型
     */
    @TableField("type")
    private Integer type;
    
    /**
     * 规则类型：SIGN_IN, CONSUME, SHARE, REVIEW等
     */
    @TableField("rule_type")
    private String ruleType;
    
    /**
     * 来源
     */
    @TableField("source")
    private String source;

    /**
     * 备注说明
     */
    @TableField("remark")
    private String remark;

    /**
     * 关联订单ID（可选）
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
    
    /**
     * 过期时间
     */
    @TableField("expire_time")
    private LocalDateTime expireTime;
    
    /**
     * 状态：0-已过期，1-有效
     */
    @TableField("status")
    private Integer status;
}
