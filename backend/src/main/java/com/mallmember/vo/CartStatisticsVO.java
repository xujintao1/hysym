package com.mallmember.vo;

import lombok.Data;
import java.util.List;

/**
 * 购物车统计VO
 */
@Data
public class CartStatisticsVO {
    
    /**
     * 当前购物车总数
     */
    private Long totalCarts;
    
    /**
     * 今日新增
     */
    private Long todayAdd;
    
    /**
     * 平均商品数
     */
    private Double avgItems;
    
    /**
     * 转化率
     */
    private Double conversionRate;
    
    /**
     * 热门商品TOP10
     */
    private List<TopProduct> topProducts;
    
    @Data
    public static class TopProduct {
        private String name;
        private Long count;
    }
}
