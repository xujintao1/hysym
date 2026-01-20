package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.dto.AuditRefundDTO;
import com.mallmember.dto.ProcessRefundDTO;
import com.mallmember.entity.Refund;
import com.mallmember.vo.RefundStatsVO;

import java.math.BigDecimal;

/**
 * 退款管理服务接口（新版）
 */
public interface RefundManagementService extends IService<Refund> {
    
    /**
     * 分页查询退款列表
     */
    Page<Refund> getRefundList(Integer current, Integer size, String refundNo, 
                                String orderNo, Integer status, 
                                String startDate, String endDate);
    
    /**
     * 审核退款
     */
    void auditRefund(Long id, AuditRefundDTO dto);
    
    /**
     * 处理退款（退款到账）
     */
    void processRefund(Long id, ProcessRefundDTO dto);
    
    /**
     * 获取退款统计
     */
    RefundStatsVO getRefundStatistics();
    
    /**
     * 用户申请退款
     */
    Refund applyRefund(Long userId, Long orderId, BigDecimal amount, String reason, String images);
    
    /**
     * 获取用户退款列表
     */
    Page<Refund> getUserRefundList(Long userId, Integer current, Integer size, Integer status);
    
    /**
     * 根据订单号获取退款信息（推荐使用，避免ID重复问题）
     */
    Refund getRefundByOrderNo(String orderNo);
    
    /**
     * 获取订单退款信息（已废弃，使用getRefundByOrderNo代替）
     * @deprecated 使用getRefundByOrderNo避免ID重复问题
     */
    @Deprecated
    Refund getRefundByOrderId(Long orderId);
    
    /**
     * 管理员手动创建退款（无需用户申请，直接退款）
     * 注意：退款方式由系统根据订单原始支付方式自动判断，不允许手动选择
     * - 会员卡支付 → 原路退回会员卡余额
     * - 微信支付 → 原路退回微信
     * 
     * @param orderNo 订单号
     * @param userId 用户ID
     * @param amount 退款金额
     * @param reason 退款原因
     * @param auditRemark 审核备注
     */
    void createManualRefund(String orderNo, Long userId, BigDecimal amount, 
                           String reason, String auditRemark);
    
    /**
     * 批量删除退款记录（物理删除）
     * @param ids 退款ID列表
     */
    void batchDeleteRefunds(java.util.List<Long> ids);
}
