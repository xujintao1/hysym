package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.service.IPointsStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 积分统计Controller
 * 提供积分数据分析和统计功能
 */
@Tag(name = "积分统计", description = "积分统计分析API")
@RestController
@RequestMapping("/api/points/statistics")
@CrossOrigin
public class PointsStatisticsController {

    @Autowired
    private IPointsStatisticsService statisticsService;

    /**
     * 积分总览统计
     * GET /api/points/statistics/summary
     */
    @Operation(summary = "积分总览统计")
    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary() {
        Map<String, Object> summary = statisticsService.getPointsSummary();
        return Result.success(summary);
    }

    /**
     * 积分趋势分析
     * GET /api/points/statistics/trend?period=month&days=30
     */
    @Operation(summary = "积分趋势分析")
    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrend(
            @Parameter(description = "周期类型：day-日, week-周, month-月")
            @RequestParam(defaultValue = "month") String period,
            @Parameter(description = "查询天数")
            @RequestParam(defaultValue = "30") Integer days
    ) {
        Map<String, Object> trend = statisticsService.getPointsTrend(period, days);
        return Result.success(trend);
    }

    /**
     * 积分排行榜
     * GET /api/points/statistics/ranking?type=total&limit=10
     */
    @Operation(summary = "积分排行榜")
    @GetMapping("/ranking")
    public Result<List<Map<String, Object>>> getRanking(
            @Parameter(description = "排行类型：total-总积分, month-本月, week-本周")
            @RequestParam(defaultValue = "total") String type,
            @Parameter(description = "返回数量")
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        List<Map<String, Object>> ranking = statisticsService.getPointsRanking(type, limit);
        return Result.success(ranking);
    }

    /**
     * 积分来源分析
     * GET /api/points/statistics/source?startDate=2024-11-01&endDate=2024-11-15
     */
    @Operation(summary = "积分来源分析")
    @GetMapping("/source")
    public Result<List<Map<String, Object>>> getSource(
            @Parameter(description = "开始日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate
    ) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        List<Map<String, Object>> sources = statisticsService.getPointsSource(startDate, endDate);
        return Result.success(sources);
    }

    /**
     * 即将过期积分统计
     * GET /api/points/statistics/expiry?days=7
     */
    @Operation(summary = "即将过期积分统计")
    @GetMapping("/expiry")
    public Result<Map<String, Object>> getExpiry(
            @Parameter(description = "预警天数")
            @RequestParam(defaultValue = "7") Integer days
    ) {
        Map<String, Object> expiry = statisticsService.getExpiringPoints(days);
        return Result.success(expiry);
    }

    /**
     * 用户积分详细统计
     * GET /api/points/statistics/user/{userId}
     */
    @Operation(summary = "用户积分详细统计")
    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> getUserStatistics(@PathVariable Long userId) {
        Map<String, Object> stats = statisticsService.getUserPointsStatistics(userId);
        return Result.success(stats);
    }

    /**
     * 积分消费统计
     * GET /api/points/statistics/consumption
     */
    @Operation(summary = "积分消费统计")
    @GetMapping("/consumption")
    public Result<List<Map<String, Object>>> getConsumption(
            @Parameter(description = "开始日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate
    ) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        List<Map<String, Object>> consumption = statisticsService.getPointsConsumption(startDate, endDate);
        return Result.success(consumption);
    }
}
