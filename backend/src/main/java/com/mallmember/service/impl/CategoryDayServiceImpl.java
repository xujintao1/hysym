package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.CategoryDay;
import com.mallmember.mapper.CategoryDayMapper;
import com.mallmember.service.ICategoryDayService;
import org.springframework.stereotype.Service;

/**
 * 品类日活动Service实现类
 */
@Service
public class CategoryDayServiceImpl extends ServiceImpl<CategoryDayMapper, CategoryDay> implements ICategoryDayService {

    @Override
    public Page<CategoryDay> listCategoryDays(int current, int size, Integer status, Long categoryId) {
        Page<CategoryDay> page = new Page<>(current, size);
        LambdaQueryWrapper<CategoryDay> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(CategoryDay::getStatus, status);
        }
        if (categoryId != null) {
            wrapper.eq(CategoryDay::getCategoryId, categoryId);
        }
        
        wrapper.orderByDesc(CategoryDay::getSortOrder)
               .orderByDesc(CategoryDay::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public Page<CategoryDay> listActiveCategoryDays(int current, int size) {
        Page<CategoryDay> page = new Page<>(current, size);
        LambdaQueryWrapper<CategoryDay> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询进行中的活动
        wrapper.eq(CategoryDay::getStatus, 1)
               .orderByDesc(CategoryDay::getSortOrder)
               .orderByDesc(CategoryDay::getViewCount);
        
        return this.page(page, wrapper);
    }

    @Override
    public void increaseViewCount(Long id) {
        CategoryDay categoryDay = this.getById(id);
        if (categoryDay != null) {
            Integer viewCount = categoryDay.getViewCount();
            if (viewCount == null) {
                viewCount = 0;
            }
            categoryDay.setViewCount(viewCount + 1);
            this.updateById(categoryDay);
        }
    }
}
