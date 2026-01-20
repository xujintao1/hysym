package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员卡退款申请实体类
 */
@Data
@TableName("member_card_refund_application")
public class MemberCardRefundApplication implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 会员卡ID
     */
    private Long cardId;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 退款金额
     */
    private BigDecimal amount;

    /**
     * 退款前余额
     */
    private BigDecimal balanceBefore;

    /**
     * 退款原因
     */
    private String reason;

    /**
     * 用户说明
     */
    private String remark;

    /**
     * 状态：0-待审核 1-已同意 2-已拒绝
     */
    private Integer status;

    /**
     * 审核意见
     */
    private String processRemark;

    /**
     * 审核人ID
     */
    private Long processBy;

    /**
     * 处理时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime processedAt;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedAt;
}
