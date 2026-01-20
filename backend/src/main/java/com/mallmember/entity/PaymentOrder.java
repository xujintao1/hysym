package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付订单实体
 * 用于记录所有支付交易，包括会员卡充值、商品订单支付等
 */
@Data
@TableName("payment_record")
public class PaymentOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联订单ID（兼容旧字段）
     */
    private Long orderId;

    /**
     * 支付订单号（系统生成，唯一）
     */
    private String paymentNo;

    /**
     * 微信支付订单号（微信返回）
     */
    private String transactionId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 业务类型: RECHARGE-会员卡充值, ORDER-商品订单支付
     */
    private String businessType;

    /**
     * 关联业务ID（会员卡ID或订单ID）
     */
    private Long businessId;

    /**
     * 关联业务订单号（订单编号）
     */
    private String businessNo;

    /**
     * 支付金额（单位：元）
     */
    @TableField("payment_amount")
    private BigDecimal amount;

    /**
     * 支付类型: 1-微信支付, 2-余额支付
     */
    private Integer paymentType;

    /**
     * 支付状态: 0-待支付, 1-已支付, 2-支付失败, 3-已退款, 4-已关闭
     */
    private Integer paymentStatus;

    /**
     * 支付描述
     */
    private String description;

    /**
     * 用户openid
     */
    private String openid;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 退款时间
     */
    private LocalDateTime refundTime;

    /**
     * 退款原因
     */
    private String refundReason;

    /**
     * 微信退款单号
     */
    private String refundId;

    /**
     * 备注
     */
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    // 业务类型常量
    public static final String TYPE_RECHARGE = "RECHARGE";
    public static final String TYPE_ORDER = "ORDER";

    // 支付类型常量
    public static final Integer PAY_TYPE_WECHAT = 1;
    public static final Integer PAY_TYPE_BALANCE = 2;

    // 状态常量
    public static final Integer STATUS_PENDING = 0;
    public static final Integer STATUS_PAID = 1;
    public static final Integer STATUS_FAILED = 2;
    public static final Integer STATUS_REFUNDED = 3;
    public static final Integer STATUS_CLOSED = 4;
}
