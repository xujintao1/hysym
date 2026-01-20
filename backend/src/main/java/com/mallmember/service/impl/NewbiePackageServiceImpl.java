package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.NewbiePackage;
import com.mallmember.mapper.NewbiePackageMapper;
import com.mallmember.service.NewbiePackageService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 新人福利礼包服务实现
 */
@Service
public class NewbiePackageServiceImpl extends ServiceImpl<NewbiePackageMapper, NewbiePackage> 
        implements NewbiePackageService {
    
    @Override
    public Page<NewbiePackage> getPackagePage(Integer current, Integer size, Integer status) {
        Page<NewbiePackage> page = new Page<>(current, size);
        QueryWrapper<NewbiePackage> wrapper = new QueryWrapper<>();
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("sort_order", "create_time");
        
        return this.page(page, wrapper);
    }
    
    @Override
    public List<NewbiePackage> getActivePackages() {
        QueryWrapper<NewbiePackage> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1)
               .orderByDesc("sort_order");
        
        return this.list(wrapper);
    }
    
    @Override
    public boolean updateStatus(Long id, Integer status) {
        NewbiePackage pkg = new NewbiePackage();
        pkg.setId(id);
        pkg.setStatus(status);
        
        return this.updateById(pkg);
    }
    
    @Override
    public boolean incrementReceiveCount(Long id) {
        return this.update(
            this.lambdaUpdate()
                .setSql("receive_count = receive_count + 1")
                .eq(NewbiePackage::getId, id)
        );
    }
    
    @Override
    public boolean incrementUseCount(Long id) {
        return this.update(
            this.lambdaUpdate()
                .setSql("use_count = use_count + 1")
                .eq(NewbiePackage::getId, id)
        );
    }
}
