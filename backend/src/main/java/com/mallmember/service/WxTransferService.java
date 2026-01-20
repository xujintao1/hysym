package com.mallmember.service;

import java.math.BigDecimal;

/**
 * 微信商家转账服务接口
 * 用于将商户收入实时转账到商户的微信零钱
 */
public interface WxTransferService {
    
    /**
     * 发起单笔转账到零钱
     * @param outDetailNo 商户系统内部的唯一编号
     * @param openid 收款人微信openid
     * @param amount 转账金额（元）
     * @param remark 转账备注
     * @return 微信转账单号（成功时返回），失败时抛出异常
     */
    String transferToBalance(String outDetailNo, String openid, BigDecimal amount, String remark);
    
    /**
     * 查询转账状态
     * @param outDetailNo 商户系统内部的唯一编号
     * @return 转账状态：SUCCESS-成功，PROCESSING-处理中，FAIL-失败
     */
    String queryTransferStatus(String outDetailNo);
}
