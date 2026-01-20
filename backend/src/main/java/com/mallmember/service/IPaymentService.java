package com.mallmember.service;

import com.mallmember.entity.PaymentRecord;
import com.mallmember.vo.PaymentVO;

/**
 * 支付服务接口
 */
public interface IPaymentService {
    
    /**
     * 统一下单
     */
    PaymentVO unifiedOrder(Long orderId, Long userId);
    
    /**
     * 处理支付回调
     */
    boolean handlePayNotify(String xmlData);
    
    /**
     * 查询支付状态
     */
    PaymentRecord queryPayment(String paymentNo);
    
    /**
     * 关闭订单
     */
    boolean closeOrder(Long orderId);
}
