package com.mallmember.service.impl;

import com.mallmember.entity.*;
import com.mallmember.mapper.*;
import com.mallmember.service.IPaymentService;
import com.mallmember.util.OrderNoGenerator;
import com.mallmember.vo.PaymentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;

/**
 * 支付服务实现
 */
@Slf4j
@Service
public class PaymentServiceImpl implements IPaymentService {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private PaymentRecordMapper paymentRecordMapper;
    
    @Autowired
    private OrderLogMapper orderLogMapper;
    
    @Value("${spring.profiles.active:dev}")
    private String profile;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentVO unifiedOrder(Long orderId, Long userId) {
        log.info("统一下单: orderId={}, userId={}", orderId, userId);
        
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不允许支付");
        }
        
        // 创建支付记录
        String paymentNo = OrderNoGenerator.generatePaymentNo();
        PaymentRecord record = new PaymentRecord();
        record.setOrderId(orderId);
        record.setUserId(userId);
        record.setPaymentNo(paymentNo);
        record.setPaymentType(1); // 微信支付
        record.setPaymentAmount(order.getActualAmount());
        record.setPaymentStatus(0); // 待支付
        record.setCreateTime(DateTimeUtil.now());
        record.setUpdateTime(DateTimeUtil.now());
        paymentRecordMapper.insert(record);
        
        // 更新订单支付方式（支付流水号已保存在payment_record表中）
        order.setPaymentType(1);
        order.setUpdateTime(DateTimeUtil.now());
        orderMapper.updateById(order);
        
        // 记录日志
        OrderLog orderLog = new OrderLog();
        orderLog.setOrderId(orderId);
        orderLog.setOrderStatus(0);
        orderLog.setOperatorId(userId);
        orderLog.setOperatorType(1);
        orderLog.setOperation("发起支付");
        orderLog.setRemark("用户发起支付，支付流水号：" + paymentNo);
        orderLog.setCreateTime(DateTimeUtil.now());
        orderLogMapper.insert(orderLog);
        
        // 开发环境使用模拟支付
        if ("dev".equals(profile)) {
            log.info("开发环境，使用模拟支付");
            return mockPayment(paymentNo, order.getOrderNo());
        }
        
        // 生产环境调用微信支付
        // TODO: 实现真实微信支付
        log.warn("生产环境支付功能待实现，当前返回模拟数据");
        return mockPayment(paymentNo, order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handlePayNotify(String xmlData) {
        log.info("处理支付回调: {}", xmlData);
        
        // TODO: 解析微信支付回调数据
        // TODO: 验证签名
        // TODO: 更新支付记录
        // TODO: 更新订单状态
        
        // 模拟支付回调处理
        log.info("支付回调处理成功（模拟）");
        return true;
    }

    @Override
    public PaymentRecord queryPayment(String paymentNo) {
        log.info("查询支付状态: paymentNo={}", paymentNo);
        return paymentRecordMapper.selectByPaymentNo(paymentNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean closeOrder(Long orderId) {
        log.info("关闭订单: orderId={}", orderId);
        
        Order order = orderMapper.selectById(orderId);
        if (order != null && order.getStatus() == 0) {
            order.setStatus(4); // 已取消
            order.setUpdateTime(DateTimeUtil.now());
            orderMapper.updateById(order);
            
            // 记录日志
            OrderLog orderLog = new OrderLog();
            orderLog.setOrderId(orderId);
            orderLog.setOrderStatus(4);
            orderLog.setOperatorId(null);
            orderLog.setOperatorType(2); // 系统操作
            orderLog.setOperation("关闭订单");
            orderLog.setRemark("系统自动关闭超时未支付订单");
            orderLog.setCreateTime(DateTimeUtil.now());
            orderLogMapper.insert(orderLog);
            
            return true;
        }
        return false;
    }
    
    /**
     * 模拟支付
     */
    private PaymentVO mockPayment(String paymentNo, String orderNo) {
        PaymentVO vo = new PaymentVO();
        vo.setPaymentNo(paymentNo);
        vo.setOrderNo(orderNo);
        vo.setTimeStamp(String.valueOf(System.currentTimeMillis()));
        vo.setNonceStr("MOCK_PAYMENT_" + System.currentTimeMillis());
        vo.setPrepayId("mock_prepay_id_" + paymentNo);
        vo.setSignType("MD5");
        vo.setPaySign("mock_sign_" + paymentNo.hashCode());
        
        log.info("生成模拟支付参数: {}", vo);
        return vo;
    }
}
