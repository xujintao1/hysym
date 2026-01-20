package com.mallmember.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审核退款 DTO
 */
@Data
public class AuditRefundDTO {
    
    @NotNull(message = "状态不能为空")
    private Integer status; // 2同意 3拒绝
    
    private String auditRemark; // 审核备注
    
    // 注意：退款方式由系统根据订单原始支付方式自动判断，不允许手动选择
    // - 会员卡支付 → 原路退回会员卡余额
    // - 微信支付 → 原路退回微信
}
