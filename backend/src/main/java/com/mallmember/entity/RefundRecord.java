package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款记录实体
 */
@Data
@TableName("refund_record")
public class RefundRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 退款流水号
     */
    private String refundNo;
    
    /**
     * 第三方退款单号
     */
    private String refundId;
    
    /**
     * 退款金额
     */
    private BigDecimal refundAmount;
    
    /**
     * 退款原因
     */
    private String refundReason;
    
    /**
     * 退款状态：0-待审核 1-审核通过 2-退款中 3-退款成功 4-退款失败 5-已拒绝
     */
    private Integer refundStatus;
    
    /**
     * 退款类型：1-仅退款 2-退货退款
     */
    private Integer refundType;
    
    /**
     * 申请时间
     */
    private LocalDateTime applyTime;
    
    /**
     * 审核时间
     */
    private LocalDateTime approveTime;
    
    /**
     * 退款时间
     */
    private LocalDateTime refundTime;
    
    /**
     * 审核人
     */
    private Long approveUser;
    
    /**
     * 审核备注
     */
    private String approveRemark;
    
    /**
     * 回调数据
     */
    private String notifyData;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
