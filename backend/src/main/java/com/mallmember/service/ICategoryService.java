package com.mallmember.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Category;

import java.util.List;
import java.util.Map;

/**
 * 分类服务接口
 */
public interface ICategoryService extends IService<Category> {

    /**
     * 分页查询分类列表
     */
    IPage<Category> getCategoryPage(Page<Category> page, String name, Integer status);

    /**
     * 获取分类树形结构
     */
    List<Map<String, Object>> getCategoryTree();

    /**
     * 获取所有一级分类（parentId=0）
     */
    List<Category> getFirstLevelCategories();

    /**
     * 根据父分类ID获取子分类
     */
    List<Category> getChildCategories(Long parentId);

    /**
     * 更新分类排序
     */
    boolean updateSort(Long id, Integer sortOrder);

    /**
     * 检查是否可以删除（检查子分类和关联商品）
     */
    Map<String, Object> checkBeforeDelete(Long id);

    /**
     * 删除分类（带关联检查）
     */
    boolean deleteCategory(Long id);

    /**
     * 获取导航分类列表（用于小程序首页）
     */
    List<Category> getNavCategories();

    /**
     * 获取场景服务分类列表（用于小程序首页）
     */
    List<Category> getSceneCategories();
    
    /**
     * 获取某个分类及其所有子孙分类的ID列表（递归）
     * 用于查询某个分类下的所有商品
     */
    List<Long> getCategoryIdsWithChildren(Long categoryId);
}
