package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.CategoryDayProduct;
import com.mallmember.mapper.CategoryDayProductMapper;
import com.mallmember.service.ICategoryDayProductService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 品类日活动商品Service实现类
 */
@Service
public class CategoryDayProductServiceImpl extends ServiceImpl<CategoryDayProductMapper, CategoryDayProduct> implements ICategoryDayProductService {

    @Override
    public List<CategoryDayProduct> listByCategoryDayId(Long categoryDayId) {
        LambdaQueryWrapper<CategoryDayProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryDayProduct::getCategoryDayId, categoryDayId)
               .eq(CategoryDayProduct::getStatus, 1)
               .orderByAsc(CategoryDayProduct::getSortOrder)
               .orderByDesc(CategoryDayProduct::getSoldCount);
        return this.list(wrapper);
    }

    @Override
    public Page<CategoryDayProduct> listProducts(int current, int size, Long categoryDayId, Integer status) {
        Page<CategoryDayProduct> page = new Page<>(current, size);
        LambdaQueryWrapper<CategoryDayProduct> wrapper = new LambdaQueryWrapper<>();
        
        if (categoryDayId != null) {
            wrapper.eq(CategoryDayProduct::getCategoryDayId, categoryDayId);
        }
        if (status != null) {
            wrapper.eq(CategoryDayProduct::getStatus, status);
        }
        
        wrapper.orderByAsc(CategoryDayProduct::getSortOrder)
               .orderByDesc(CategoryDayProduct::getSoldCount);
        
        return this.page(page, wrapper);
    }

    @Override
    public boolean batchAddProducts(Long categoryDayId, List<CategoryDayProduct> products) {
        if (products == null || products.isEmpty()) {
            return false;
        }
        
        for (CategoryDayProduct product : products) {
            product.setCategoryDayId(categoryDayId);
            if (product.getSoldCount() == null) {
                product.setSoldCount(0);
            }
            if (product.getStatus() == null) {
                product.setStatus(1);
            }
        }
        
        return this.saveBatch(products);
    }

    @Override
    public boolean deleteByActivityId(Long categoryDayId) {
        LambdaQueryWrapper<CategoryDayProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryDayProduct::getCategoryDayId, categoryDayId);
        return this.remove(wrapper);
    }
}
