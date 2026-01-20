package com.mallmember.service.impl;

import com.mallmember.dto.ApplyRefundDTO;
import com.mallmember.entity.Order;
import com.mallmember.entity.OrderLog;
import com.mallmember.entity.RefundRecord;
import com.mallmember.mapper.OrderLogMapper;
import com.mallmember.mapper.OrderMapper;
import com.mallmember.mapper.RefundRecordMapper;
import com.mallmember.service.IRefundService;
import com.mallmember.util.OrderNoGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.List;

/**
 * 退款服务实现
 */
@Slf4j
@Service
public class RefundServiceImpl implements IRefundService {
    
    @Autowired
    private RefundRecordMapper refundRecordMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderLogMapper orderLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundRecord applyRefund(ApplyRefundDTO dto, Long userId) {
        log.info("申请退款: orderId={}, userId={}, amount={}", dto.getOrderId(), userId, dto.getRefundAmount());
        
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new RuntimeException("订单状态不允许退款");
        }
        
        // 检查退款金额
        if (dto.getRefundAmount().compareTo(order.getActualAmount()) > 0) {
            throw new RuntimeException("退款金额不能大于实付金额");
        }
        
        // 创建退款记录
        RefundRecord record = new RefundRecord();
        record.setOrderId(dto.getOrderId());
        record.setUserId(userId);
        record.setRefundNo(OrderNoGenerator.generateRefundNo());
        record.setRefundAmount(dto.getRefundAmount());
        record.setRefundReason(dto.getRefundReason());
        record.setRefundType(dto.getRefundType());
        record.setRefundStatus(0); // 待审核
        record.setApplyTime(DateTimeUtil.now());
        record.setCreateTime(DateTimeUtil.now());
        record.setUpdateTime(DateTimeUtil.now());
        refundRecordMapper.insert(record);
        
        // 更新订单状态
        order.setStatus(5); // 退款中
        order.setRefundStatus(1); // 部分退款
        order.setUpdateTime(DateTimeUtil.now());
        orderMapper.updateById(order);
        
        // 记录日志
        OrderLog orderLog = new OrderLog();
        orderLog.setOrderId(dto.getOrderId());
        orderLog.setOrderStatus(5);
        orderLog.setOperatorId(userId);
        orderLog.setOperatorType(1); // 用户操作
        orderLog.setOperation("申请退款");
        orderLog.setRemark("用户申请退款，退款金额：" + dto.getRefundAmount() + "，原因：" + dto.getRefundReason());
        orderLog.setCreateTime(DateTimeUtil.now());
        orderLogMapper.insert(orderLog);
        
        log.info("退款申请成功: refundNo={}", record.getRefundNo());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveRefund(Long refundId, boolean approved, String remark, Long approveUser) {
        log.info("审核退款: refundId={}, approved={}, approveUser={}", refundId, approved, approveUser);
        
        RefundRecord record = refundRecordMapper.selectById(refundId);
        if (record == null) {
            throw new RuntimeException("退款记录不存在");
        }
        
        if (record.getRefundStatus() != 0) {
            throw new RuntimeException("退款记录状态不允许审核");
        }
        
        if (approved) {
            // 审核通过
            record.setRefundStatus(1); // 审核通过
            
            // TODO: 调用微信退款接口
            // 这里模拟退款成功
            record.setRefundStatus(3); // 退款成功
            record.setRefundTime(DateTimeUtil.now());
            
            // 更新订单状态
            Order order = orderMapper.selectById(record.getOrderId());
            if (order != null) {
                order.setStatus(6); // 已退款
                order.setRefundStatus(2); // 全部退款
                order.setRefundAmount(record.getRefundAmount());
                order.setUpdateTime(DateTimeUtil.now());
                orderMapper.updateById(order);
                
                // 记录日志
                OrderLog orderLog = new OrderLog();
                orderLog.setOrderId(record.getOrderId());
                orderLog.setOrderStatus(6);
                orderLog.setOperatorId(approveUser);
                orderLog.setOperatorType(3); // 管理员操作
                orderLog.setOperation("退款成功");
                orderLog.setRemark("退款审核通过并退款成功，退款金额：" + record.getRefundAmount());
                orderLog.setCreateTime(DateTimeUtil.now());
                orderLogMapper.insert(orderLog);
            }
        } else {
            // 审核拒绝
            record.setRefundStatus(5); // 已拒绝
            
            // 恢复订单状态
            Order order = orderMapper.selectById(record.getOrderId());
            if (order != null) {
                order.setStatus(order.getPaymentTime() != null ? 1 : 0); // 恢复到支付后的状态
                order.setRefundStatus(0); // 无退款
                order.setUpdateTime(DateTimeUtil.now());
                orderMapper.updateById(order);
                
                // 记录日志
                OrderLog orderLog = new OrderLog();
                orderLog.setOrderId(record.getOrderId());
                orderLog.setOrderStatus(order.getStatus());
                orderLog.setOperatorId(approveUser);
                orderLog.setOperatorType(3); // 管理员操作
                orderLog.setOperation("退款拒绝");
                orderLog.setRemark("退款申请被拒绝，原因：" + remark);
                orderLog.setCreateTime(DateTimeUtil.now());
                orderLogMapper.insert(orderLog);
            }
        }
        
        record.setApproveUser(approveUser);
        record.setApproveRemark(remark);
        record.setApproveTime(DateTimeUtil.now());
        record.setUpdateTime(DateTimeUtil.now());
        refundRecordMapper.updateById(record);
        
        log.info("退款审核完成: refundId={}, approved={}", refundId, approved);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleRefundNotify(String xmlData) {
        log.info("处理退款回调: {}", xmlData);
        
        // TODO: 解析微信退款回调数据
        // TODO: 验证签名
        // TODO: 更新退款记录
        // TODO: 更新订单状态
        
        log.info("退款回调处理成功（模拟）");
        return true;
    }

    @Override
    public List<RefundRecord> getRefundList(Long orderId) {
        log.info("查询退款记录列表: orderId={}", orderId);
        return refundRecordMapper.selectByOrderId(orderId);
    }
}
