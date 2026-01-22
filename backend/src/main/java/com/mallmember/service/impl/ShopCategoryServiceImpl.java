package com.mallmember.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.ShopCategory;
import com.mallmember.mapper.ShopCategoryMapper;
import com.mallmember.service.ShopCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 店铺分类服务实现
 */
@Service
public class ShopCategoryServiceImpl extends ServiceImpl<ShopCategoryMapper, ShopCategory> implements ShopCategoryService {

    @Override
    public List<ShopCategory> getTree() {
        List<ShopCategory> allList = baseMapper.selectAll();
        return buildTree(allList);
    }

    @Override
    public List<ShopCategory> getEnabledTree() {
        List<ShopCategory> allList = baseMapper.selectAllEnabled();
        return buildTree(allList);
    }

    @Override
    public List<ShopCategory> getAllList() {
        return baseMapper.selectAll();
    }

    @Override
    @Transactional
    public boolean createCategory(ShopCategory category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setDeleted(0);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        return save(category);
    }

    @Override
    @Transactional
    public boolean updateCategory(ShopCategory category) {
        category.setUpdateTime(LocalDateTime.now());
        return updateById(category);
    }

    @Override
    @Transactional
    public boolean deleteCategory(Long id) {
        // 同时删除所有子分类
        List<Long> idsToDelete = new ArrayList<>();
        idsToDelete.add(id);
        collectChildIds(id, idsToDelete);
        
        return removeByIds(idsToDelete);
    }

    @Override
    public ShopCategoryDeleteCheck checkDelete(Long id) {
        ShopCategoryDeleteCheck check = new ShopCategoryDeleteCheck();
        
        // 检查子分类
        List<ShopCategory> children = baseMapper.selectByParentId(id);
        check.setHasChildren(!children.isEmpty());
        check.setChildCount(children.size());
        
        // 检查关联店铺
        Integer shopCount = baseMapper.countShopsByCategoryId(id);
        check.setHasShops(shopCount > 0);
        check.setShopCount(shopCount);
        
        // 如果有子分类或关联店铺，则不能删除
        check.setCanDelete(!check.isHasChildren() && !check.isHasShops());
        
        return check;
    }

    @Override
    public List<String> getCategoriesWithShops() {
        // 获取所有有店铺的分类名称（去重）
        return baseMapper.selectCategoriesWithShops();
    }

    /**
     * 构建树形结构
     */
    private List<ShopCategory> buildTree(List<ShopCategory> allList) {
        // 按父ID分组
        Map<Long, List<ShopCategory>> parentMap = allList.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));
        
        // 获取顶级分类
        List<ShopCategory> roots = parentMap.getOrDefault(0L, new ArrayList<>());
        
        // 递归设置子分类并统计店铺数量
        for (ShopCategory root : roots) {
            setChildren(root, parentMap);
            // 统计当前分类及所有子分类下的店铺数量
            root.setShopCount(countShopsIncludingChildren(root));
        }
        
        return roots;
    }

    /**
     * 递归设置子分类
     */
    private void setChildren(ShopCategory parent, Map<Long, List<ShopCategory>> parentMap) {
        List<ShopCategory> children = parentMap.getOrDefault(parent.getId(), new ArrayList<>());
        parent.setChildren(children);
        
        for (ShopCategory child : children) {
            setChildren(child, parentMap);
            // 统计当前分类及所有子分类下的店铺数量
            child.setShopCount(countShopsIncludingChildren(child));
        }
    }
    
    /**
     * 统计分类及其所有子分类下的店铺总数
     */
    private int countShopsIncludingChildren(ShopCategory category) {
        List<Long> allIds = new ArrayList<>();
        allIds.add(category.getId());
        collectAllChildIds(category, allIds);
        
        if (allIds.isEmpty()) {
            return 0;
        }
        Integer count = baseMapper.countShopsByCategoryIds(allIds);
        return count != null ? count : 0;
    }
    
    /**
     * 递归收集所有子分类ID（从已构建的树结构中）
     */
    private void collectAllChildIds(ShopCategory parent, List<Long> ids) {
        List<ShopCategory> children = parent.getChildren();
        if (children != null && !children.isEmpty()) {
            for (ShopCategory child : children) {
                ids.add(child.getId());
                collectAllChildIds(child, ids);
            }
        }
    }

    /**
     * 收集所有子分类ID
     */
    private void collectChildIds(Long parentId, List<Long> ids) {
        List<ShopCategory> children = baseMapper.selectByParentId(parentId);
        for (ShopCategory child : children) {
            ids.add(child.getId());
            collectChildIds(child.getId(), ids);
        }
    }
}
