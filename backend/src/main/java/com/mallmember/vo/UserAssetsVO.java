package com.mallmember.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 用户资产汇总VO
 */
@Data
public class UserAssetsVO {
    
    /**
     * 余额
     */
    private BigDecimal balance;
    
    /**
     * 积分
     */
    private Integer points;
    
    /**
     * 卡券数量
     */
    private Integer couponCount;
    
    /**
     * 小金库余额
     */
    private BigDecimal warehouse;
    
    /**
     * 消费金
     */
    private BigDecimal consumptionAmount;
    
    /**
     * 累计消费总额
     */
    private BigDecimal totalConsumption;
}
