package com.mallmember.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商户统计数据VO
 */
@Data
public class MerchantStatsVO {
    // === 核心业务指标 ===
    private BigDecimal salesAmount = BigDecimal.ZERO;        // 销售额（包含全额退款订单）
    private BigDecimal refundAmount = BigDecimal.ZERO;       // 退款支出
    private BigDecimal totalIncome = BigDecimal.ZERO;        // 总收入（销售额 - 退款支出）
    private Long orderCount = 0L;               // 订单数（净，剔除全额退款）
    private BigDecimal avgOrderAmount = BigDecimal.ZERO;     // 客单价
    
    // === 增长指标 ===
    private Double salesGrowth = 0.0;            // 销售额环比（百分比）
    private Double orderGrowth = 0.0;            // 订单数环比（百分比）
    private BigDecimal salesGrowthAmount = BigDecimal.ZERO;  // 销售额环比增长金额
    private Long orderGrowthCount = 0L;          // 订单数环比增长数量
    
    // === 订单分析 ===
    private OrderStats orderStats;
    
    // === 商品分析 ===
    private ProductStats productStats;
    
    // === 营销数据 ===
    private MarketingStats marketingStats;
    
    // === 顾客分析 ===
    private CustomerStats customerStats;
    
    // === 财务概览 ===
    private FinanceStats financeStats;
    
    // === 趋势数据 ===
    private List<TrendData> salesTrend;
    
    /**
     * 订单统计
     */
    @Data
    public static class OrderStats {
        private Long pendingOrders = 0L;           // 待发货
        private Long pendingPickupOrders = 0L;     // 待取货（门店自提已发货）
        private Long shippedOrders = 0L;           // 已发货（快递配送）
        private Long completedOrders = 0L;         // 已完成
        private Long refundOrders = 0L;            // 退款中
        private Long onlineOrders = 0L;            // 线上订单
        private Long offlineOrders = 0L;           // 店内收银
    }
    
    /**
     * 商品统计
     */
    @Data
    public static class ProductStats {
        private List<HotProduct> hotProducts;  // 热销TOP5
        private Long totalProducts = 0L;            // 商品总数
        private Long lowStockCount = 0L;            // 低库存商品数
    }
    
    /**
     * 热销商品
     */
    @Data
    public static class HotProduct {
        private Long productId;
        private String productName;
        private String productImage;
        private Long salesCount;               // 销量
        private BigDecimal salesAmount;        // 销售额
    }
    
    /**
     * 营销统计
     */
    @Data
    public static class MarketingStats {
        // 优惠券数据
        private Long totalCoupons = 0L;
        private Long activeCoupons = 0L;
        private Long receivedCount = 0L;
        private Long usedCount = 0L;
        private Double redemptionRate = 0.0;      // 优惠券核销率（已使用/已领取 * 100）
        
        // 喵街好价数据
        private Long totalGoodPrice = 0L;
        private Long activeGoodPrice = 0L;
        private Long soldCount = 0L;
        private Double conversionRate = 0.0;      // 喵街好价转化率
    }
    
    /**
     * 顾客统计
     */
    @Data
    public static class CustomerStats {
        private Long newCustomers = 0L;             // 新客户
        private Long repeatCustomers = 0L;          // 复购客户
        private Double repeatRate = 0.0;             // 复购率
        
        // 会员 vs 非会员
        private Long memberOrderCount = 0L;
        private BigDecimal memberSalesAmount = BigDecimal.ZERO;
        private BigDecimal memberAvgAmount = BigDecimal.ZERO;
        private Double memberRatio = 0.0;            // 会员订单占比
        
        private Long nonMemberOrderCount = 0L;
        private BigDecimal nonMemberSalesAmount = BigDecimal.ZERO;
        private BigDecimal nonMemberAvgAmount = BigDecimal.ZERO;
    }
    
    /**
     * 趋势数据
     */
    @Data
    public static class TrendData {
        private String date;                   // 日期
        private BigDecimal amount;             // 销售额
        private Long count;                    // 订单数
    }
    
    /**
     * 财务统计
     */
    @Data
    public static class FinanceStats {
        private BigDecimal totalIncome = BigDecimal.ZERO;      // 总收入（订单实收）
        private BigDecimal refundAmount = BigDecimal.ZERO;     // 退款金额
        private BigDecimal netIncome = BigDecimal.ZERO;        // 净收入（总收入-退款）
        private BigDecimal serviceFee = BigDecimal.ZERO;       // 平台服务费（预留）
        private BigDecimal actualIncome = BigDecimal.ZERO;     // 实际到账（净收入-服务费）
        
        private Long totalOrders = 0L;                          // 总订单数
        private Long refundOrders = 0L;                         // 退款订单数
        private Double refundRate = 0.0;                        // 退款率
    }
}
