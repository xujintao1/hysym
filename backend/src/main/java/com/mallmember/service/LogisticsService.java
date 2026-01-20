package com.mallmember.service;

import com.mallmember.entity.LogisticsCompany;
import com.mallmember.entity.OrderLogistics;

import java.util.List;

/**
 * 物流管理服务接口
 */
public interface LogisticsService {
    
    /**
     * 获取物流公司列表
     */
    List<LogisticsCompany> getLogisticsCompanies();
    
    /**
     * 根据订单号查询物流信息
     */
    OrderLogistics getLogisticsByOrderNo(String orderNo);
    
    /**
     * 创建物流信息
     */
    void createLogistics(OrderLogistics logistics);
    
    /**
     * 保存物流公司
     */
    boolean saveLogisticsCompany(LogisticsCompany company);
    
    /**
     * 更新物流公司
     */
    boolean updateLogisticsCompany(LogisticsCompany company);
    
    /**
     * 删除物流公司
     */
    boolean deleteLogisticsCompany(Long id);
    
    /**
     * 更新物流公司状态
     */
    boolean updateLogisticsStatus(Long id, Integer status);
}
