package com.mallmember.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 拼团统计数据DTO
 */
@Data
public class GroupBuyingStatsDTO {
    
    /**
     * 进行中的活动数量
     */
    private Integer totalActivities;
    
    /**
     * 总参团人数
     */
    private Integer totalPeople;
    
    /**
     * 成功订单数
     */
    private Integer successOrders;
    
    /**
     * 总销售额
     */
    private BigDecimal totalRevenue;
    
    /**
     * 总拼团数
     */
    private Integer totalGroups;
    
    /**
     * 成功拼团数
     */
    private Integer successGroups;
}
