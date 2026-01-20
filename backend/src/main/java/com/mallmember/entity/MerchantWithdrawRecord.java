package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商户提现记录实体
 */
@Data
@TableName("merchant_withdraw_record")
public class MerchantWithdrawRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 提现单号
     */
    private String withdrawNo;
    
    /**
     * 店铺ID
     */
    private Long shopId;
    
    /**
     * 商户用户ID
     */
    private Long userId;
    
    /**
     * 收款人微信openid
     */
    private String openid;
    
    /**
     * 提现金额
     */
    private BigDecimal amount;
    
    /**
     * 手续费
     */
    private BigDecimal fee;
    
    /**
     * 实际到账金额
     */
    private BigDecimal actualAmount;
    
    /**
     * 状态：0-待处理，1-处理中，2-成功，3-失败
     */
    private Integer status;
    
    /**
     * 微信转账单号
     */
    private String wxTransferNo;
    
    /**
     * 微信批次号
     */
    private String wxBatchNo;
    
    /**
     * 失败原因
     */
    private String failReason;
    
    /**
     * 申请时间
     */
    private LocalDateTime applyTime;
    
    /**
     * 处理时间
     */
    private LocalDateTime processTime;
    
    /**
     * 完成时间
     */
    private LocalDateTime completeTime;
    
    /**
     * 操作人ID
     */
    private Long operatorId;
    
    /**
     * 备注
     */
    private String remark;
    
    // 状态常量
    public static final int STATUS_PENDING = 0;      // 待处理
    public static final int STATUS_PROCESSING = 1;   // 处理中
    public static final int STATUS_SUCCESS = 2;      // 成功
    public static final int STATUS_FAILED = 3;       // 失败
}
