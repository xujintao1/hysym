package com.mallmember.service;

import com.mallmember.dto.ApplyRefundDTO;
import com.mallmember.entity.RefundRecord;

import java.util.List;

/**
 * 退款服务接口
 */
public interface IRefundService {
    
    /**
     * 申请退款
     */
    RefundRecord applyRefund(ApplyRefundDTO dto, Long userId);
    
    /**
     * 审核退款
     */
    boolean approveRefund(Long refundId, boolean approved, String remark, Long approveUser);
    
    /**
     * 处理退款回调
     */
    boolean handleRefundNotify(String xmlData);
    
    /**
     * 查询退款记录
     */
    List<RefundRecord> getRefundList(Long orderId);
}
