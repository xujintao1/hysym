package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.Category;
import com.mallmember.mapper.CategoryMapper;
import com.mallmember.service.ICategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements ICategoryService {

    @Override
    public IPage<Category> getCategoryPage(Page<Category> page, String name, Integer status) {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like("name", name);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByAsc("sort_order");
        return page(page, queryWrapper);
    }

    @Override
    public List<Map<String, Object>> getCategoryTree() {
        // 获取顶级分类
        QueryWrapper<Category> topQuery = new QueryWrapper<>();
        topQuery.eq("parent_id", 0).orderByAsc("sort_order");
        List<Category> topCategories = list(topQuery);
        
        // 递归构建树形结构
        List<Map<String, Object>> tree = new ArrayList<>();
        for (Category category : topCategories) {
            tree.add(buildCategoryTreeNode(category));
        }
        
        return tree;
    }
    
    /**
     * 递归构建分类树节点（支持无限层级）
     */
    private Map<String, Object> buildCategoryTreeNode(Category category) {
        Map<String, Object> node = buildCategoryNode(category);
        
        // 递归获取所有子分类
        List<Category> children = getChildCategories(category.getId());
        if (!children.isEmpty()) {
            List<Map<String, Object>> childNodes = new ArrayList<>();
            for (Category child : children) {
                childNodes.add(buildCategoryTreeNode(child)); // 递归调用
            }
            node.put("children", childNodes);
            node.put("hasChildren", true);
        } else {
            node.put("hasChildren", false);
        }
        
        return node;
    }

    private Map<String, Object> buildCategoryNode(Category category) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", category.getId());
        node.put("name", category.getName());
        node.put("parentId", category.getParentId());
        node.put("icon", category.getIcon());
        node.put("image", category.getImage());
        node.put("sortOrder", category.getSortOrder());
        node.put("status", category.getStatus());
        node.put("createdAt", category.getCreatedAt());
        node.put("updatedAt", category.getUpdatedAt());
        return node;
    }

    @Override
    public List<Category> getFirstLevelCategories() {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", 0)
               .eq("status", 1)  // 只返回启用的分类
               .orderByAsc("sort_order");
        return list(wrapper);
    }

    @Override
    public List<Category> getChildCategories(Long parentId) {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", parentId).orderByAsc("sort_order");
        return list(wrapper);
    }

    @Override
    public boolean updateSort(Long id, Integer sortOrder) {
        Category category = getById(id);
        if (category == null) {
            return false;
        }
        category.setSortOrder(sortOrder);
        return updateById(category);
    }

    @Override
    public Map<String, Object> checkBeforeDelete(Long id) {
        Map<String, Object> result = new HashMap<>();
        
        // 检查子分类
        int childCount = baseMapper.countChildren(id);
        result.put("hasChildren", childCount > 0);
        result.put("childCount", childCount);
        
        // 检查关联商品
        int productCount = baseMapper.countRelatedProducts(id);
        result.put("hasProducts", productCount > 0);
        result.put("productCount", productCount);
        
        // 是否可以删除
        result.put("canDelete", childCount == 0 && productCount == 0);
        
        return result;
    }

    @Override
    public boolean deleteCategory(Long id) {
        Map<String, Object> checkResult = checkBeforeDelete(id);
        if (!(Boolean) checkResult.get("canDelete")) {
            return false;
        }
        return removeById(id);
    }

    @Override
    public List<Category> getNavCategories() {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByAsc("sort_order")
                   .last("LIMIT 15");
        return list(queryWrapper);
    }

    @Override
    public List<Category> getSceneCategories() {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByAsc("sort_order")
                   .last("LIMIT 5");
        return list(queryWrapper);
    }
    
    @Override
    public List<Long> getCategoryIdsWithChildren(Long categoryId) {
        List<Long> ids = new ArrayList<>();
        if (categoryId == null) {
            return ids;
        }
        
        // 添加当前分类ID
        ids.add(categoryId);
        
        // 递归添加所有子分类ID
        collectChildCategoryIds(categoryId, ids);
        
        return ids;
    }
    
    /**
     * 递归收集所有子分类ID
     */
    private void collectChildCategoryIds(Long parentId, List<Long> ids) {
        List<Category> children = getChildCategories(parentId);
        for (Category child : children) {
            ids.add(child.getId());
            // 递归获取子分类的子分类
            collectChildCategoryIds(child.getId(), ids);
        }
    }
}
