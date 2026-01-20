package com.mallmember.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 批量充值请求DTO
 * 用于后台管理系统给中奖用户批量充值
 */
@Data
public class BatchRechargeDTO {
    
    /**
     * 用户ID列表
     */
    private List<Long> userIds;
    
    /**
     * 充值金额（每人）
     */
    private BigDecimal amount;
    
    /**
     * 充值原因/备注
     */
    private String remark;
    
    /**
     * 充值类型：LOTTERY-抽奖奖励, ACTIVITY-活动奖励, COMPENSATION-补偿, OTHER-其他
     */
    private String type;
}
