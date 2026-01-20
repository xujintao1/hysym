package com.mallmember.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 统计分析服务接口
 */
public interface IStatisticsService {

    /**
     * 获取核心指标数据
     */
    Map<String, Object> getCoreMetrics();

    /**
     * 获取销售趋势数据
     * @param period 时间周期：day-日，week-周，month-月
     * @param startDate 开始日期
     * @param endDate 结束日期
     */
    Map<String, Object> getSalesTrend(String period, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取订单状态分布
     */
    Map<String, Object> getOrderStatusDistribution();

    /**
     * 获取商品销量排行
     * @param limit 排行数量
     */
    List<Map<String, Object>> getProductRanking(Integer limit);

    /**
     * 获取用户增长趋势
     * @param period 时间周期
     * @param limit 数据条数
     */
    Map<String, Object> getUserGrowthTrend(String period, Integer limit);

    /**
     * 获取地区销售分布
     */
    List<Map<String, Object>> getRegionSalesDistribution();

    /**
     * 获取热销商品明细
     * @param limit 商品数量
     */
    List<Map<String, Object>> getHotProductsDetail(Integer limit);

    /**
     * 获取用户活跃度统计
     */
    Map<String, Object> getUserActivityStats();

    /**
     * 导出统计数据为Excel
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return Excel文件字节数组
     */
    byte[] exportStatisticsToExcel(LocalDateTime startDate, LocalDateTime endDate);
}
