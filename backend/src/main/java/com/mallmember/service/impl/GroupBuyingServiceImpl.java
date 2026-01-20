package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.GroupBuying;
import com.mallmember.mapper.GroupBuyingMapper;
import com.mallmember.service.IGroupBuyingService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;

@Service
public class GroupBuyingServiceImpl extends ServiceImpl<GroupBuyingMapper, GroupBuying> implements IGroupBuyingService {

    @Override
    public Page<GroupBuying> listGroupBuyings(int current, int size, Long productId, Integer status) {
        Page<GroupBuying> page = new Page<>(current, size);
        LambdaQueryWrapper<GroupBuying> wrapper = new LambdaQueryWrapper<>();
        
        if (productId != null) {
            wrapper.eq(GroupBuying::getProductId, productId);
        }
        
        if (status != null) {
            wrapper.eq(GroupBuying::getStatus, status);
        }
        
        wrapper.orderByDesc(GroupBuying::getCreatedAt);
        
        return this.page(page, wrapper);
    }

    @Override
    public Page<GroupBuying> listActiveGroupBuying(int current, int size) {
        Page<GroupBuying> page = new Page<>(current, size);
        LambdaQueryWrapper<GroupBuying> wrapper = new LambdaQueryWrapper<>();
        
        LocalDateTime now = DateTimeUtil.now();
        
        // 只返回状态为进行中、在时间范围内、有库存的活动
        wrapper.eq(GroupBuying::getStatus, 1)
               .le(GroupBuying::getStartTime, now)
               .ge(GroupBuying::getEndTime, now)
               .gt(GroupBuying::getStock, 0)
               .orderByDesc(GroupBuying::getTotalSold);  // 按销量排序
        
        return this.page(page, wrapper);
    }
}
