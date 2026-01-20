package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.dto.AuditRefundDTO;
import com.mallmember.dto.ProcessRefundDTO;
import com.mallmember.entity.Refund;
import com.mallmember.vo.RefundStatsVO;

/**
 * 退款管理服务接口
 */
public interface RefundService extends IService<Refund> {
    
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
}
