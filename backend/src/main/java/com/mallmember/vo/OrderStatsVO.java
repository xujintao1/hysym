package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单统计 VO
 */
@Data
public class OrderStatsVO {
    private Integer totalCount;        // 总订单数
    private Integer pendingCount;      // 待支付
    private Integer paidCount;         // 已支付
    private Integer deliveredCount;    // 已发货
    private Integer completedCount;    // 已完成
    private Integer cancelledCount;    // 已取消
    private BigDecimal totalAmount;    // 总金额
}
