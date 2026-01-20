package com.mallmember.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款申请VO - 用于前端显示和Excel导出
 */
@Data
public class RefundApplicationVO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ExcelProperty("申请ID")
    @ColumnWidth(10)
    private Long id;

    /**
     * 用户ID
     */
    @ExcelProperty("用户ID")
    @ColumnWidth(10)
    private Long userId;

    /**
     * 用户名
     */
    @ExcelProperty("用户名")
    @ColumnWidth(15)
    private String userName;

    /**
     * 会员卡ID
     */
    @ExcelIgnore
    private Long cardId;

    /**
     * 卡号
     */
    @ExcelProperty("会员卡号")
    @ColumnWidth(20)
    private String cardNumber;

    /**
     * 退款金额
     */
    @ExcelProperty("退款金额")
    @ColumnWidth(12)
    private BigDecimal refundAmount;

    /**
     * 退款前余额
     */
    @ExcelProperty("退款前余额")
    @ColumnWidth(12)
    private BigDecimal balanceBefore;

    /**
     * 退款原因
     */
    @ExcelProperty("退款原因")
    @ColumnWidth(30)
    private String reason;

    /**
     * 状态：0-待审核 1-已同意 2-已拒绝
     */
    @ExcelIgnore
    private Integer status;
    
    /**
     * 状态文本（用于导出）
     */
    @ExcelProperty("申请状态")
    @ColumnWidth(12)
    private String statusText;

    /**
     * 审核意见
     */
    @ExcelProperty("审核意见")
    @ColumnWidth(30)
    private String processRemark;

    /**
     * 审核人ID
     */
    @ExcelIgnore
    private Long processBy;
    
    /**
     * 审核人名称（用于导出）
     */
    @ExcelProperty("审核人")
    @ColumnWidth(15)
    private String processName;

    /**
     * 处理时间
     */
    @ExcelProperty("处理时间")
    @ColumnWidth(20)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime processedAt;

    /**
     * 创建时间
     */
    @ExcelProperty("申请时间")
    @ColumnWidth(20)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedAt;
    
    /**
     * 获取状态文本
     */
    public String getStatusText() {
        if (statusText != null) {
            return statusText;
        }
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "审核通过";
            case 2: return "审核拒绝";
            case 3: return "已退款";
            default: return "未知";
        }
    }
    
    /**
     * 获取审核人名称
     */
    public String getProcessName() {
        if (processName != null) {
            return processName;
        }
        if (processBy == null) {
            return "";
        }
        return "管理员" + processBy;
    }
}
