package com.mallmember.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 积分统计服务接口
 */
public interface IPointsStatisticsService {

    /**
     * 获取积分总览统计
     * 包括：总积分、总用户数、活跃用户、今日发放等
     */
    Map<String, Object> getPointsSummary();

    /**
     * 获取积分趋势
     * @param period 周期类型：day/week/month
     * @param days 查询天数
     */
    Map<String, Object> getPointsTrend(String period, Integer days);

    /**
     * 获取积分排行榜
     * @param type 排行类型：total/month/week
     * @param limit 返回数量
     */
    List<Map<String, Object>> getPointsRanking(String type, Integer limit);

    /**
     * 获取积分来源分析
     * @param startDate 开始日期
     * @param endDate 结束日期
     */
    List<Map<String, Object>> getPointsSource(LocalDate startDate, LocalDate endDate);

    /**
     * 获取即将过期的积分统计
     * @param days 预警天数
     */
    Map<String, Object> getExpiringPoints(Integer days);

    /**
     * 获取用户积分统计
     * @param userId 用户ID
     */
    Map<String, Object> getUserPointsStatistics(Long userId);

    /**
     * 获取积分消费统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     */
    List<Map<String, Object>> getPointsConsumption(LocalDate startDate, LocalDate endDate);
}
