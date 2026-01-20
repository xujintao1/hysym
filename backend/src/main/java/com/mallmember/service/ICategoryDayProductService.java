package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.CategoryDayProduct;

import java.util.List;

/**
 * 品类日活动商品Service接口
 */
public interface ICategoryDayProductService extends IService<CategoryDayProduct> {

    /**
     * 获取品类日活动的商品列表
     */
    List<CategoryDayProduct> listByCategoryDayId(Long categoryDayId);

    /**
     * 分页查询品类日活动商品
     */
    Page<CategoryDayProduct> listProducts(int current, int size, Long categoryDayId, Integer status);

    /**
     * 批量添加商品到品类日活动
     */
    boolean batchAddProducts(Long categoryDayId, List<CategoryDayProduct> products);

    /**
     * 删除品类日活动的所有商品
     */
    boolean deleteByActivityId(Long categoryDayId);
}
