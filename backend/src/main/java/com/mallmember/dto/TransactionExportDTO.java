package com.mallmember.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 交易记录导出DTO
 */
@Data
@ContentRowHeight(20)
@HeadRowHeight(25)
public class TransactionExportDTO {
    
    @ExcelProperty(value = "交易ID", index = 0)
    @ColumnWidth(12)
    private Long id;
    
    @ExcelProperty(value = "用户ID", index = 1)
    @ColumnWidth(12)
    private Long userId;
    
    @ExcelProperty(value = "用户名", index = 2)
    @ColumnWidth(15)
    private String userName;
    
    @ExcelProperty(value = "会员卡号", index = 3)
    @ColumnWidth(20)
    private String cardNumber;
    
    @ExcelProperty(value = "交易类型", index = 4)
    @ColumnWidth(12)
    private String transactionTypeName;
    
    @ExcelProperty(value = "交易金额", index = 5)
    @ColumnWidth(15)
    private BigDecimal amount;
    
    @ExcelProperty(value = "交易前余额", index = 6)
    @ColumnWidth(15)
    private BigDecimal balanceBefore;
    
    @ExcelProperty(value = "交易后余额", index = 7)
    @ColumnWidth(15)
    private BigDecimal balanceAfter;
    
    @ExcelProperty(value = "交易流水号", index = 8)
    @ColumnWidth(25)
    private String transactionNo;
    
    @ExcelProperty(value = "支付方式", index = 9)
    @ColumnWidth(12)
    private String paymentMethod;
    
    @ExcelProperty(value = "描述", index = 10)
    @ColumnWidth(30)
    private String description;
    
    @ExcelProperty(value = "交易时间", index = 11)
    @ColumnWidth(20)
    private String createdAt;
}
