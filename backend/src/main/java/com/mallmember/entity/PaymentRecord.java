package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录实体
 */
@Data
@TableName("payment_record")
public class PaymentRecord {
    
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
     * 支付流水号
     */
    private String paymentNo;
    
    /**
     * 第三方交易号
     */
    private String transactionId;
    
    /**
     * 支付方式：1-微信支付 2-余额支付 3-混合支付
     */
    private Integer paymentType;
    
    /**
     * 支付金额
     */
    private BigDecimal paymentAmount;
    
    /**
     * 支付状态：0-待支付 1-支付成功 2-支付失败
     */
    private Integer paymentStatus;
    
    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;
    
    /**
     * 回调时间
     */
    private LocalDateTime notifyTime;
    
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
