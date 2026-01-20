package com.mallmember.service;

import com.mallmember.entity.MerchantSettlementAccount;
import com.mallmember.entity.MerchantWithdrawRecord;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 商户结算服务接口
 */
public interface MerchantSettlementService {
    
    /**
     * 获取或创建商户结算账户
     */
    MerchantSettlementAccount getOrCreateAccount(Long shopId, Long userId);
    
    /**
     * 获取商户结算账户信息
     */
    MerchantSettlementAccount getAccountByShopId(Long shopId);
    
    /**
     * 记录收入（店内收银时调用）
     * @param shopId 店铺ID
     * @param amount 金额
     * @param customerId 顾客ID
     * @param customerNickname 顾客昵称
     * @param paymentMethod 支付方式
     * @param orderId 订单ID（可选）
     * @param cashierRecordId 收银记录ID（可选）
     * @param remark 备注
     */
    void recordIncome(Long shopId, BigDecimal amount, Long customerId, String customerNickname,
                      String paymentMethod, Long orderId, Long cashierRecordId, String remark);
    
    /**
     * 记录退款扣减
     */
    void recordRefund(Long shopId, BigDecimal amount, Long orderId, String remark);
    
    /**
     * 申请提现
     * @param shopId 店铺ID
     * @param userId 用户ID
     * @param amount 提现金额
     * @param openid 收款人openid
     * @return 提现记录
     */
    MerchantWithdrawRecord applyWithdraw(Long shopId, Long userId, BigDecimal amount, String openid);
    
    /**
     * 处理提现成功
     */
    void handleWithdrawSuccess(String withdrawNo, String wxTransferNo);
    
    /**
     * 处理提现失败
     */
    void handleWithdrawFailed(String withdrawNo, String failReason);
    
    /**
     * 获取结算统计数据
     */
    Map<String, Object> getSettlementStats(Long shopId);
    
    /**
     * 获取结算明细列表
     */
    Map<String, Object> getSettlementRecords(Long shopId, String recordType, 
                                              String startDate, String endDate, 
                                              int page, int pageSize);
    
    /**
     * 获取提现记录列表
     */
    Map<String, Object> getWithdrawRecords(Long shopId, Integer status, int page, int pageSize);
}
