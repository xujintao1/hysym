package com.mallmember.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 对账单导出DTO
 */
@Data
public class ReconciliationExportDTO {

    @ExcelProperty("对账日期")
    @ColumnWidth(15)
    private String date;

    @ExcelProperty("对账类型")
    @ColumnWidth(12)
    private String type;

    @ExcelProperty("系统记录金额")
    @ColumnWidth(15)
    private BigDecimal systemAmount;

    @ExcelProperty("实际收款金额")
    @ColumnWidth(15)
    private BigDecimal actualAmount;

    @ExcelProperty("差异金额")
    @ColumnWidth(15)
    private BigDecimal difference;

    @ExcelProperty("对账状态")
    @ColumnWidth(12)
    private String status;

    @ExcelProperty("备注")
    @ColumnWidth(30)
    private String remark;
}
