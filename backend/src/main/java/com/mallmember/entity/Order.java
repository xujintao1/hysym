package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("`order`")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 订单总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 实付金额
     */
    @TableField("pay_amount")
    private BigDecimal payAmount;

    /**
     * 买家留言
     */
    @TableField("buyer_message")
    private String buyerMessage;

    /**
     * 取消原因
     */
    @TableField("cancel_reason")
    private String cancelReason;

    /**
     * 确认收货时间
     */
    @TableField("confirm_time")
    private LocalDateTime confirmTime;

    /**
     * 退款状态
     */
    @TableField("refund_status")
    private Integer refundStatus;

    /**
     * 退款金额
     */
    @TableField("refund_amount")
    private BigDecimal refundAmount;

    /**
     * 运费
     */
    @TableField("freight")
    private BigDecimal freight;

    /**
     * 优惠金额
     */
    @TableField("discount_amount")
    private BigDecimal discountAmount;

    /**
     * 优惠券ID
     */
    @TableField("coupon_id")
    private Long couponId;

    /**
     * 支付方式：1-微信支付，2-余额支付
     */
    @TableField("payment_type")
    private Integer paymentType;

    /**
     * 订单状态：1-待支付，2-已支付，3-已发货，4-已完成，5-已取消，6-已退款
     */
    @TableField("order_status")
    private Integer orderStatus;

    /**
     * 支付状态：0-未支付，1-已支付
     */
    @TableField("pay_status")
    private Integer payStatus;

    /**
     * 支付时间
     */
    @TableField("pay_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime payTime;

    /**
     * 发货时间
     */
    @TableField("delivery_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime deliveryTime;

    /**
     * 完成时间
     */
    @TableField("finish_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime finishTime;

    /**
     * 取消时间
     */
    @TableField("cancel_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime cancelTime;

    /**
     * 收货人姓名
     */
    @TableField("receiver_name")
    private String receiverName;

    /**
     * 收货人电话
     */
    @TableField("receiver_phone")
    private String receiverPhone;

    /**
     * 收货地址
     */
    @TableField("receiver_address")
    private String receiverAddress;

    /**
     * 配送方式：1-快递配送，2-到店自提
     */
    @TableField("delivery_type")
    private Integer deliveryType;

    /**
     * 物流公司
     */
    @TableField("logistics_company")
    private String logisticsCompany;

    /**
     * 快递单号
     */
    @TableField("logistics_no")
    private String trackingNumber;

    /**
     * 核销码
     */
    @TableField("pickup_code")
    private String pickupCode;

    /**
     * 核销有效期
     */
    @TableField("pickup_expire_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime pickupExpireTime;

    /**
     * 订单来源：1-线上订单，2-店内订单
     */
    @TableField("order_source")
    private Integer orderSource;

    /**
     * 订单备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    // 别名方法，兼容现有代码
    public Integer getStatus() {
        return this.orderStatus;
    }

    public void setStatus(Integer status) {
        this.orderStatus = status;
    }

    public BigDecimal getActualAmount() {
        return this.payAmount;
    }

    public void setActualAmount(BigDecimal actualAmount) {
        this.payAmount = actualAmount;
    }

    public BigDecimal getCouponAmount() {
        return this.discountAmount;
    }

    public void setCouponAmount(BigDecimal couponAmount) {
        this.discountAmount = couponAmount;
    }

    public LocalDateTime getPaymentTime() {
        return this.payTime;
    }

    // 物流字段别名方法
    public String getLogisticsNo() {
        return this.trackingNumber;
    }

    public void setLogisticsNo(String logisticsNo) {
        this.trackingNumber = logisticsNo;
    }
}
