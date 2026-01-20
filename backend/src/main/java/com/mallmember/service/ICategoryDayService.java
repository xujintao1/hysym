package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.CategoryDay;

/**
 * 品类日活动Service接口
 */
public interface ICategoryDayService extends IService<CategoryDay> {

    /**
     * 分页查询品类日活动列表
     */
    Page<CategoryDay> listCategoryDays(int current, int size, Integer status, Long categoryId);

    /**
     * 获取进行中的品类日活动（小程序用）
     */
    Page<CategoryDay> listActiveCategoryDays(int current, int size);

    /**
     * 增加浏览次数
     */
    void increaseViewCount(Long id);
}
