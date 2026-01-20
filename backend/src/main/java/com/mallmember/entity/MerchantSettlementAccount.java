package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商户结算账户实体
 */
@Data
@TableName("merchant_settlement_account")
public class MerchantSettlementAccount {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 店铺ID
     */
    private Long shopId;
    
    /**
     * 商户用户ID（用于获取openid转账）
     */
    private Long userId;
    
    /**
     * 可提现余额
     */
    private BigDecimal balance;
    
    /**
     * 冻结金额（提现处理中）
     */
    private BigDecimal frozenBalance;
    
    /**
     * 累计收入
     */
    private BigDecimal totalIncome;
    
    /**
     * 累计已提现
     */
    private BigDecimal totalWithdrawn;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
