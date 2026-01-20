package com.mallmember.dto;

import lombok.Data;

/**
 * 处理退款 DTO
 */
@Data
public class ProcessRefundDTO {
    
    private String remark; // 处理备注
    
    // 注意：退款方式由系统根据订单原始支付方式自动判断，不允许手动选择
    // - 会员卡支付 → 原路退回会员卡余额
    // - 微信支付 → 原路退回微信
}
