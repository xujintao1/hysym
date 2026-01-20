package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单日志实体
 */
@Data
@TableName("order_log")
public class OrderLog {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 订单状态
     */
    private Integer orderStatus;
    
    /**
     * 操作人ID
     */
    private Long operatorId;
    
    /**
     * 操作人类型：1-用户 2-系统 3-管理员
     */
    private Integer operatorType;
    
    /**
     * 操作类型
     */
    private String operation;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
