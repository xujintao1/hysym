package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商户结算明细记录实体
 */
@Data
@TableName("merchant_settlement_record")
public class MerchantSettlementRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 店铺ID
     */
    private Long shopId;
    
    /**
     * 记录类型：INCOME-收入, WITHDRAW-提现, REFUND-退款, ADJUST-调整
     */
    private String recordType;
    
    /**
     * 金额
     */
    private BigDecimal amount;
    
    /**
     * 变动前余额
     */
    private BigDecimal balanceBefore;
    
    /**
     * 变动后余额
     */
    private BigDecimal balanceAfter;
    
    /**
     * 关联订单ID
     */
    private Long orderId;
    
    /**
     * 关联收银记录ID
     */
    private Long cashierRecordId;
    
    /**
     * 顾客用户ID
     */
    private Long customerUserId;
    
    /**
     * 顾客昵称
     */
    private String customerNickname;
    
    /**
     * 支付方式：CARD-会员卡
     */
    private String paymentMethod;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    // 记录类型常量
    public static final String TYPE_INCOME = "INCOME";
    public static final String TYPE_WITHDRAW = "WITHDRAW";
    public static final String TYPE_REFUND = "REFUND";
    public static final String TYPE_ADJUST = "ADJUST";
}
