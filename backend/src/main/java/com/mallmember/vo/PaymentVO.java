package com.mallmember.vo;

import lombok.Data;

/**
 * 支付VO
 */
@Data
public class PaymentVO {
    
    /**
     * 时间戳
     */
    private String timeStamp;
    
    /**
     * 随机字符串
     */
    private String nonceStr;
    
    /**
     * 预支付交易会话标识
     */
    private String prepayId;
    
    /**
     * 签名方式
     */
    private String signType;
    
    /**
     * 签名
     */
    private String paySign;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 支付流水号
     */
    private String paymentNo;
}
