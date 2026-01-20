package com.mallmember.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 会员卡充值请求DTO
 */
@Data
public class RechargeRequestDTO {
    
    /**
     * 充值金额
     */
    private BigDecimal amount;
    
    /**
     * 用户openid（可选，从token获取）
     */
    private String openid;
}
