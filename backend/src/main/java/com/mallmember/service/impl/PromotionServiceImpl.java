package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.Promotion;
import com.mallmember.mapper.PromotionMapper;
import com.mallmember.service.IPromotionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PromotionServiceImpl extends ServiceImpl<PromotionMapper, Promotion> implements IPromotionService {

    @Override
    public Page<Promotion> listPromotions(int current, int size, String title, String type, Integer status) {
        Page<Promotion> page = new Page<>(current, size);
        LambdaQueryWrapper<Promotion> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(title)) {
            wrapper.like(Promotion::getTitle, title);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Promotion::getType, type);
        }
        
        if (status != null) {
            wrapper.eq(Promotion::getStatus, status);
        }
        
        wrapper.orderByDesc(Promotion::getCreatedAt);
        
        return this.page(page, wrapper);
    }
}
