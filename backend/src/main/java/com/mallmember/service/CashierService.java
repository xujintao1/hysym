package com.mallmember.service;

import com.mallmember.dto.CashierPayDTO;
import com.mallmember.vo.MemberCardVO;

import java.util.Map;

/**
 * 收银台服务接口
 */
public interface CashierService {
    
    /**
     * 扫描会员卡
     * @param code 卡号或二维码内容
     * @return 会员卡信息
     */
    MemberCardVO scanMemberCard(String code);
    
    /**
     * 收银台支付
     * @param payDTO 支付信息
     * @return 支付结果
     */
    Map<String, Object> cashierPay(CashierPayDTO payDTO);
    
    /**
     * 核销核销码
     * @param pickupCode 核销码
     * @return 核销结果
     */
    Map<String, Object> verifyPickupCode(String pickupCode);
    
    /**
     * 获取今日收银统计
     * @return 统计数据
     */
    Map<String, Object> getTodayStatistics();
    
    /**
     * 获取收银记录
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param paymentMethod 支付方式
     * @param page 页码
     * @param size 每页数量
     * @return 收银记录
     */
    Map<String, Object> getCashierRecords(String startDate, String endDate, 
                                          String paymentMethod, Integer page, Integer size);
}
