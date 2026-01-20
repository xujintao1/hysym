package com.mallmember.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易记录VO（包含用户名和卡号）
 */
@Data
public class TransactionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 交易ID
     */
    private Long id;

    /**
     * 会员卡ID
     */
    private Long cardId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名（关联查询）
     */
    private String userName;

    /**
     * 会员卡号（关联查询）
     */
    private String cardNumber;

    /**
     * 交易流水号
     */
    private String transactionNo;

    /**
     * 交易类型：1-充值，2-消费，3-退款
     */
    private Integer transactionType;

    /**
     * 交易金额
     */
    private BigDecimal amount;

    /**
     * 交易前余额
     */
    private BigDecimal balanceBefore;

    /**
     * 交易后余额
     */
    private BigDecimal balanceAfter;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 支付方式：WECHAT-微信，CARD-会员卡
     */
    private String paymentMethod;

    /**
     * 备注
     */
    private String remark;

    /**
     * 交易状态（充值记录用）：0-待支付，1-已支付，2-支付失败
     */
    private Integer status;

    /**
     * 店铺ID
     */
    private Long shopId;

    /**
     * 店铺名称
     */
    private String shopName;

    /**
     * 店铺位置（区域）
     */
    private String shopLocation;

    /**
     * 店铺地址
     */
    private String shopAddress;

    /**
     * 店铺楼层
     */
    private String floor;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;
}
