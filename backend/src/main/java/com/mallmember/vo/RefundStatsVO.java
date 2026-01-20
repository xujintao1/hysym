package com.mallmember.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 退款统计 VO
 */
@Data
public class RefundStatsVO {
    private Integer totalCount;        // 总数
    private Integer pendingCount;      // 待审核
    private Integer agreedCount;       // 已同意
    private Integer refusedCount;      // 已拒绝
    private Integer completedCount;    // 已退款
    private BigDecimal totalAmount;    // 总金额
}
