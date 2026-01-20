package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.MemberService;
import com.mallmember.mapper.MemberServiceMapper;
import com.mallmember.service.MemberServiceService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会员服务Service实现
 */
@Service
public class MemberServiceServiceImpl extends ServiceImpl<MemberServiceMapper, MemberService> 
        implements MemberServiceService {
    
    @Override
    public Page<MemberService> getPage(Integer current, Integer size, String category, Integer status) {
        Page<MemberService> page = new Page<>(current, size);
        LambdaQueryWrapper<MemberService> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(category)) {
            wrapper.eq(MemberService::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(MemberService::getStatus, status);
        }
        
        wrapper.orderByAsc(MemberService::getSortOrder)
               .orderByDesc(MemberService::getCreateTime);
        
        return this.page(page, wrapper);
    }
    
    @Override
    public Map<String, List<MemberService>> getServicesByCategory() {
        List<MemberService> allServices = this.list(
            new LambdaQueryWrapper<MemberService>()
                .eq(MemberService::getStatus, 1)
                .orderByAsc(MemberService::getSortOrder)
        );
        
        return allServices.stream()
            .collect(Collectors.groupingBy(MemberService::getCategory));
    }
    
    @Override
    public List<MemberService> getActiveServices(String category) {
        LambdaQueryWrapper<MemberService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberService::getStatus, 1);
        
        if (StringUtils.hasText(category)) {
            wrapper.eq(MemberService::getCategory, category);
        }
        
        wrapper.orderByAsc(MemberService::getSortOrder);
        
        return this.list(wrapper);
    }
    
    @Override
    public boolean updateStatus(Long id, Integer status) {
        MemberService service = new MemberService();
        service.setId(id);
        service.setStatus(status);
        return this.updateById(service);
    }
    
    @Override
    public boolean incrementUsageCount(Long id) {
        try {
            // 先获取服务，如果usage_count为null则设置为0
            MemberService service = this.getById(id);
            if (service != null) {
                if (service.getUsageCount() == null) {
                    service.setUsageCount(0);
                }
                service.setUsageCount(service.getUsageCount() + 1);
                return this.updateById(service);
            }
            return false;
        } catch (Exception e) {
            // 如果更新失败，尝试使用SQL方式（兼容处理）
            return this.update(
                this.lambdaUpdate()
                    .setSql("usage_count = COALESCE(usage_count, 0) + 1")
                    .eq(MemberService::getId, id)
            );
        }
    }
    
    @Override
    public boolean updateSortOrder(List<Map<String, Object>> sortData) {
        for (Map<String, Object> item : sortData) {
            Long id = Long.valueOf(item.get("id").toString());
            Integer sortOrder = Integer.valueOf(item.get("sortOrder").toString());
            
            MemberService service = new MemberService();
            service.setId(id);
            service.setSortOrder(sortOrder);
            this.updateById(service);
        }
        return true;
    }
}
