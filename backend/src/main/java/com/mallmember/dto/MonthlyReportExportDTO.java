package com.mallmember.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 月报表导出DTO（每日数据）
 */
@Data
public class MonthlyReportExportDTO {

    @ExcelProperty("日期")
    @ColumnWidth(12)
    private String date;

    @ExcelProperty("当日收入")
    @ColumnWidth(15)
    private BigDecimal income;

    @ExcelProperty("线上收入")
    @ColumnWidth(15)
    private BigDecimal onlineIncome;

    @ExcelProperty("线下收入")
    @ColumnWidth(15)
    private BigDecimal offlineIncome;

    @ExcelProperty("交易笔数")
    @ColumnWidth(12)
    private Integer transactionCount;

    @ExcelProperty("活跃用户数")
    @ColumnWidth(12)
    private Integer activeUsers;
}
