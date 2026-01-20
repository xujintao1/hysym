package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.StoreService;
import com.mallmember.mapper.StoreServiceMapper;
import com.mallmember.service.StoreServiceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 门店服务服务实现
 */
@Service
public class StoreServiceServiceImpl extends ServiceImpl<StoreServiceMapper, StoreService> 
        implements StoreServiceService {
    
    @Override
    public Page<StoreService> getServicePage(Integer current, Integer size, Integer status) {
        Page<StoreService> page = new Page<>(current, size);
        QueryWrapper<StoreService> wrapper = new QueryWrapper<>();
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByAsc("sort_order")
               .orderByDesc("create_time");
        
        return this.page(page, wrapper);
    }
    
    @Override
    public List<StoreService> getActiveServices() {
        QueryWrapper<StoreService> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1)
               .orderByAsc("sort_order");
        
        return this.list(wrapper);
    }
    
    @Override
    public boolean updateStatus(Long id, Integer status) {
        StoreService service = new StoreService();
        service.setId(id);
        service.setStatus(status);
        
        return this.updateById(service);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSortBatch(List<StoreService> services) {
        return this.updateBatchById(services);
    }
    
    @Override
    public boolean incrementClickCount(Long id) {
        return this.update(
            this.lambdaUpdate()
                .setSql("click_count = click_count + 1")
                .eq(StoreService::getId, id)
        );
    }
}
