package com.mallmember.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 日报表导出DTO
 */
@Data
public class DailyReportExportDTO {

    @ExcelProperty("统计日期")
    @ColumnWidth(15)
    private String date;

    @ExcelProperty("当日总收入")
    @ColumnWidth(15)
    private BigDecimal totalIncome;

    @ExcelProperty("线上订单收入")
    @ColumnWidth(15)
    private BigDecimal onlineIncome;

    @ExcelProperty("线下收银收入")
    @ColumnWidth(15)
    private BigDecimal offlineIncome;

    @ExcelProperty("交易笔数")
    @ColumnWidth(12)
    private Integer transactionCount;

    @ExcelProperty("微信支付金额")
    @ColumnWidth(15)
    private BigDecimal wechatAmount;

    @ExcelProperty("微信支付占比")
    @ColumnWidth(12)
    private String wechatPercent;

    @ExcelProperty("会员卡支付金额")
    @ColumnWidth(15)
    private BigDecimal cardAmount;

    @ExcelProperty("会员卡支付占比")
    @ColumnWidth(12)
    private String cardPercent;

    @ExcelProperty("商品销售额")
    @ColumnWidth(15)
    private BigDecimal productSales;

    @ExcelProperty("会员卡充值")
    @ColumnWidth(15)
    private BigDecimal cardRecharge;

    @ExcelProperty("退款金额")
    @ColumnWidth(15)
    private BigDecimal refundAmount;

    @ExcelProperty("优惠券抵扣")
    @ColumnWidth(15)
    private BigDecimal couponDiscount;
}
