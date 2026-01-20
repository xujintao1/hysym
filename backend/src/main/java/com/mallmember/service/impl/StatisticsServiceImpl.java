package com.mallmember.service.impl;

import com.mallmember.service.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 统计分析服务实现类
 */
@Service
public class StatisticsServiceImpl implements IStatisticsService {

    @Autowired
    private IUserService userService;

    @Autowired
    private IProductService productService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private IBrandService brandService;

    @Override
    public Map<String, Object> getCoreMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        try {
            // 用户统计
            Map<String, Object> userStats = userService.getUserStatistics();
            metrics.put("totalUsers", userStats != null ? userStats.getOrDefault("totalUsers", 0) : 0);
            metrics.put("activeUsers", userStats != null ? userStats.getOrDefault("activeUsers", 0) : 0);
        } catch (Exception e) {
            metrics.put("totalUsers", 0);
            metrics.put("activeUsers", 0);
        }

        try {
            // 订单统计
            Map<String, Object> orderStats = orderService.getOrderStatistics();
            metrics.put("totalOrders", orderStats != null ? orderStats.getOrDefault("totalOrders", 0) : 0);
            metrics.put("todayOrders", orderStats != null ? orderStats.getOrDefault("todayOrders", 0) : 0);
        } catch (Exception e) {
            metrics.put("totalOrders", 0);
            metrics.put("todayOrders", 0);
        }

        try {
            // 商品统计
            long totalProducts = productService.count();
            metrics.put("totalProducts", totalProducts);
        } catch (Exception e) {
            metrics.put("totalProducts", 0);
        }

        try {
            // 分类和品牌统计
            long totalCategories = categoryService.count();
            long totalBrands = brandService.count();
            metrics.put("totalCategories", totalCategories);
            metrics.put("totalBrands", totalBrands);
        } catch (Exception e) {
            metrics.put("totalCategories", 0);
            metrics.put("totalBrands", 0);
        }

        // 计算总销售额（模拟数据，实际应从订单表计算）
        metrics.put("totalRevenue", 1234567);

        return metrics;
    }

    @Override
    public Map<String, Object> getSalesTrend(String period, LocalDateTime startDate, LocalDateTime endDate) {
        // 如果没有指定日期范围，使用默认范围
        if (startDate == null || endDate == null) {
            endDate = DateTimeUtil.now();
            switch (period) {
                case "day":
                    startDate = endDate.minusDays(7);
                    break;
                case "week":
                    startDate = endDate.minusWeeks(7);
                    break;
                default:
                    startDate = endDate.minusMonths(6);
                    break;
            }
        }

        Map<String, Object> trend = orderService.getSalesTrend(period);
        trend.put("startDate", startDate);
        trend.put("endDate", endDate);

        return trend;
    }

    @Override
    public Map<String, Object> getOrderStatusDistribution() {
        return orderService.getOrderStatusDistribution();
    }

    @Override
    public List<Map<String, Object>> getProductRanking(Integer limit) {
        return productService.getProductRanking(limit);
    }

    @Override
    public Map<String, Object> getUserGrowthTrend(String period, Integer limit) {
        return userService.getUserGrowthTrend(period, limit);
    }

    @Override
    public List<Map<String, Object>> getRegionSalesDistribution() {
        return orderService.getRegionSalesDistribution();
    }

    @Override
    public List<Map<String, Object>> getHotProductsDetail(Integer limit) {
        return productService.getHotProductsDetail(limit);
    }

    @Override
    public Map<String, Object> getUserActivityStats() {
        return userService.getUserActivityStats();
    }

    @Override
    public byte[] exportStatisticsToExcel(LocalDateTime startDate, LocalDateTime endDate) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // 创建样式
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // 1. 核心指标表
            createCoreMetricsSheet(workbook, headerStyle, dataStyle);

            // 2. 订单状态分布表
            createOrderStatusSheet(workbook, headerStyle, dataStyle);

            // 3. 热销商品排行表
            createProductRankingSheet(workbook, headerStyle, dataStyle);

            // 4. 用户活跃度统计表
            createUserActivitySheet(workbook, headerStyle, dataStyle);

            workbook.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    /**
     * 创建表头样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);

        return style;
    }

    /**
     * 创建数据样式
     */
    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    /**
     * 创建核心指标表
     */
    private void createCoreMetricsSheet(Workbook workbook, CellStyle headerStyle, CellStyle dataStyle) {
        Sheet sheet = workbook.createSheet("核心指标");
        Map<String, Object> metrics = getCoreMetrics();

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"指标名称", "数值"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 填充数据
        String[][] data = {
                {"总用户数", String.valueOf(metrics.get("totalUsers"))},
                {"活跃用户数", String.valueOf(metrics.get("activeUsers"))},
                {"总订单数", String.valueOf(metrics.get("totalOrders"))},
                {"今日订单数", String.valueOf(metrics.get("todayOrders"))},
                {"商品总数", String.valueOf(metrics.get("totalProducts"))},
                {"分类总数", String.valueOf(metrics.get("totalCategories"))},
                {"品牌总数", String.valueOf(metrics.get("totalBrands"))},
                {"总销售额", String.valueOf(metrics.get("totalRevenue"))}
        };

        for (int i = 0; i < data.length; i++) {
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < data[i].length; j++) {
                Cell cell = row.createCell(j);
                cell.setCellValue(data[i][j]);
                cell.setCellStyle(dataStyle);
            }
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 2000);
        }
    }

    /**
     * 创建订单状态分布表
     */
    private void createOrderStatusSheet(Workbook workbook, CellStyle headerStyle, CellStyle dataStyle) {
        Sheet sheet = workbook.createSheet("订单状态分布");
        Map<String, Object> distribution = getOrderStatusDistribution();

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"订单状态", "数量"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 填充数据
        String[][] data = {
                {"待支付", String.valueOf(distribution.get("pending"))},
                {"已支付", String.valueOf(distribution.get("paid"))},
                {"已发货", String.valueOf(distribution.get("delivered"))},
                {"已完成", String.valueOf(distribution.get("finished"))},
                {"已取消", String.valueOf(distribution.get("cancelled"))}
        };

        for (int i = 0; i < data.length; i++) {
            Row row = sheet.createRow(i + 1);
            for (int j = 0; j < data[i].length; j++) {
                Cell cell = row.createCell(j);
                cell.setCellValue(data[i][j]);
                cell.setCellStyle(dataStyle);
            }
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 2000);
        }
    }

    /**
     * 创建商品排行表
     */
    private void createProductRankingSheet(Workbook workbook, CellStyle headerStyle, CellStyle dataStyle) {
        Sheet sheet = workbook.createSheet("热销商品排行");
        List<Map<String, Object>> ranking = getProductRanking(10);

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"排名", "商品名称", "销量", "销售额"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 填充数据
        for (int i = 0; i < ranking.size(); i++) {
            Map<String, Object> item = ranking.get(i);
            Row row = sheet.createRow(i + 1);

            Cell cell0 = row.createCell(0);
            cell0.setCellValue(i + 1);
            cell0.setCellStyle(dataStyle);

            Cell cell1 = row.createCell(1);
            cell1.setCellValue(String.valueOf(item.getOrDefault("productName", "")));
            cell1.setCellStyle(dataStyle);

            Cell cell2 = row.createCell(2);
            cell2.setCellValue(String.valueOf(item.getOrDefault("sales", 0)));
            cell2.setCellStyle(dataStyle);

            Cell cell3 = row.createCell(3);
            cell3.setCellValue(String.valueOf(item.getOrDefault("revenue", 0)));
            cell3.setCellStyle(dataStyle);
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 2000);
        }
    }

    /**
     * 创建用户活跃度统计表
     */
    private void createUserActivitySheet(Workbook workbook, CellStyle headerStyle, CellStyle dataStyle) {
        Sheet sheet = workbook.createSheet("用户活跃度统计");
        Map<String, Object> activityStats = getUserActivityStats();
        List<Map<String, Object>> data = (List<Map<String, Object>>) activityStats.getOrDefault("data", new ArrayList<>());

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"会员等级", "用户数", "占比(%)", "平均消费"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 填充数据
        for (int i = 0; i < data.size(); i++) {
            Map<String, Object> item = data.get(i);
            Row row = sheet.createRow(i + 1);

            Cell cell0 = row.createCell(0);
            cell0.setCellValue(String.valueOf(item.getOrDefault("level", "")));
            cell0.setCellStyle(dataStyle);

            Cell cell1 = row.createCell(1);
            cell1.setCellValue(String.valueOf(item.getOrDefault("count", 0)));
            cell1.setCellStyle(dataStyle);

            Cell cell2 = row.createCell(2);
            cell2.setCellValue(String.valueOf(item.getOrDefault("percentage", 0)));
            cell2.setCellStyle(dataStyle);

            Cell cell3 = row.createCell(3);
            cell3.setCellValue(String.valueOf(item.getOrDefault("avgConsumption", 0)));
            cell3.setCellStyle(dataStyle);
        }

        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 2000);
        }
    }
}
