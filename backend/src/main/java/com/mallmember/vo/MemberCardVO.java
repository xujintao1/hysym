package com.mallmember.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 会员卡VO（收银台用）
 */
@Data
public class MemberCardVO {
    /**
     * 会员卡ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 卡号
     */
    private String cardNo;
    
    /**
     * 卡片类型：1-普通会员，2-VIP会员，3-钻石会员
     */
    private Integer cardType;
    
    /**
     * 余额
     */
    private BigDecimal balance;
    
    /**
     * 累计充值
     */
    private BigDecimal totalRecharge;
    
    /**
     * 累计消费
     */
    private BigDecimal totalConsumption;
    
    /**
     * 状态：1-正常，0-冻结
     */
    private Integer status;
}
