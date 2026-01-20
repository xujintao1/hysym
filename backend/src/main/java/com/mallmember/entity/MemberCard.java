package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员卡实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("member_card")
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public class MemberCard implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 会员卡ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 会员卡号（唯一）
     */
    @TableField("card_no")
    private String cardNo;

    /**
     * 卡类型：1-电子卡，2-实体卡
     */
    @TableField("card_type")
    private Integer cardType;

    /**
     * 卡状态：0-已注销，1-正常，2-冻结
     */
    @TableField("status")
    private Integer status;

    /**
     * 卡余额
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 累计充值金额
     */
    @TableField("total_recharge")
    private BigDecimal totalRecharge;

    /**
     * 累计消费金额
     */
    @TableField("total_consumption")
    private BigDecimal totalConsumption;

    /**
     * 开卡时间
     */
    @TableField("opened_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime openedAt;

    /**
     * 有效期至（NULL表示永久有效）
     */
    @TableField("valid_until")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime validUntil;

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
