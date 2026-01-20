package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.entity.LogisticsCompany;
import com.mallmember.entity.OrderLogistics;
import com.mallmember.mapper.LogisticsCompanyMapper;
import com.mallmember.mapper.OrderLogisticsMapper;
import com.mallmember.service.LogisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 物流管理服务实现
 */
@Service
@RequiredArgsConstructor
public class LogisticsServiceImpl implements LogisticsService {
    
    private final LogisticsCompanyMapper companyMapper;
    private final OrderLogisticsMapper logisticsMapper;
    
    @Override
    public List<LogisticsCompany> getLogisticsCompanies() {
        LambdaQueryWrapper<LogisticsCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(LogisticsCompany::getSortOrder);
        return companyMapper.selectList(wrapper);
    }
    
    @Override
    public OrderLogistics getLogisticsByOrderNo(String orderNo) {
        LambdaQueryWrapper<OrderLogistics> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderLogistics::getOrderNo, orderNo);
        return logisticsMapper.selectOne(wrapper);
    }
    
    @Override
    public void createLogistics(OrderLogistics logistics) {
        logisticsMapper.insert(logistics);
    }
    
    @Override
    public boolean saveLogisticsCompany(LogisticsCompany company) {
        return companyMapper.insert(company) > 0;
    }
    
    @Override
    public boolean updateLogisticsCompany(LogisticsCompany company) {
        return companyMapper.updateById(company) > 0;
    }
    
    @Override
    public boolean deleteLogisticsCompany(Long id) {
        return companyMapper.deleteById(id) > 0;
    }
    
    @Override
    public boolean updateLogisticsStatus(Long id, Integer status) {
        LogisticsCompany company = new LogisticsCompany();
        company.setId(id);
        company.setStatus(status);
        return companyMapper.updateById(company) > 0;
    }
}
