package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 统计数据控制器
 */
@Tag(name = "统计数据", description = "统计分析相关API")
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private IStatisticsService statisticsService;

    @Operation(summary = "获取统计概览")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> overview = statisticsService.getCoreMetrics();
        return Result.success(overview);
    }

    @Operation(summary = "获取核心指标数据")
    @GetMapping("/core-metrics")
    public Result<Map<String, Object>> getCoreMetrics() {
        Map<String, Object> metrics = statisticsService.getCoreMetrics();
        return Result.success(metrics);
    }

    @Operation(summary = "获取销售趋势数据")
    @GetMapping("/sales-trend")
    public Result<Map<String, Object>> getSalesTrend(
            @Parameter(description = "时间周期：day-日，week-周，month-月") 
            @RequestParam(defaultValue = "month") String period,
            @Parameter(description = "开始日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate
    ) {
        Map<String, Object> trend = statisticsService.getSalesTrend(period, startDate, endDate);
        return Result.success(trend);
    }

    @Operation(summary = "获取用户增长趋势")
    @GetMapping("/user-growth-trend")
    public Result<Map<String, Object>> getUserGrowthTrend(
            @Parameter(description = "时间周期") @RequestParam(defaultValue = "month") String period,
            @Parameter(description = "数据条数") @RequestParam(defaultValue = "6") Integer limit
    ) {
        Map<String, Object> trend = statisticsService.getUserGrowthTrend(period, limit);
        return Result.success(trend);
    }

    @Operation(summary = "获取商品排行")
    @GetMapping("/product-ranking")
    public Result<List<Map<String, Object>>> getProductRanking(
            @Parameter(description = "排行数量") @RequestParam(defaultValue = "10") Integer limit
    ) {
        List<Map<String, Object>> ranking = statisticsService.getProductRanking(limit);
        return Result.success(ranking);
    }

    @Operation(summary = "获取地区销售分布")
    @GetMapping("/region-sales-distribution")
    public Result<List<Map<String, Object>>> getRegionSalesDistribution() {
        List<Map<String, Object>> distribution = statisticsService.getRegionSalesDistribution();
        return Result.success(distribution);
    }

    @Operation(summary = "获取订单状态分布")
    @GetMapping("/order-status-distribution")
    public Result<Map<String, Object>> getOrderStatusDistribution() {
        Map<String, Object> distribution = statisticsService.getOrderStatusDistribution();
        return Result.success(distribution);
    }

    @Operation(summary = "获取热销商品明细")
    @GetMapping("/hot-products-detail")
    public Result<List<Map<String, Object>>> getHotProductsDetail(
            @Parameter(description = "商品数量") @RequestParam(defaultValue = "5") Integer limit
    ) {
        List<Map<String, Object>> products = statisticsService.getHotProductsDetail(limit);
        return Result.success(products);
    }

    @Operation(summary = "获取用户活跃度统计")
    @GetMapping("/user-activity-stats")
    public Result<Map<String, Object>> getUserActivityStats() {
        Map<String, Object> stats = statisticsService.getUserActivityStats();
        return Result.success(stats);
    }

    @Operation(summary = "获取用户统计数据")
    @GetMapping("/users")
    public Result<Map<String, Object>> getUserStatistics() {
        // 复用现有的用户活跃度统计方法
        Map<String, Object> stats = statisticsService.getUserActivityStats();
        return Result.success(stats);
    }

    @Operation(summary = "导出统计数据为Excel")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportStatistics(
            @Parameter(description = "开始日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate
    ) {
        byte[] excelData = statisticsService.exportStatisticsToExcel(startDate, endDate);
        
        String filename = "statistics_" + DateTimeUtil.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }
}
