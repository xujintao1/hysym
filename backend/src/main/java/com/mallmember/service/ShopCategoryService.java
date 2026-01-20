package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.ShopCategory;

import java.util.List;

/**
 * 店铺分类服务接口
 */
public interface ShopCategoryService extends IService<ShopCategory> {

    /**
     * 获取分类树形结构（所有分类）
     */
    List<ShopCategory> getTree();

    /**
     * 获取启用的分类树形结构
     */
    List<ShopCategory> getEnabledTree();

    /**
     * 获取所有分类列表（扁平结构）
     */
    List<ShopCategory> getAllList();

    /**
     * 创建分类
     */
    boolean createCategory(ShopCategory category);

    /**
     * 更新分类
     */
    boolean updateCategory(ShopCategory category);

    /**
     * 删除分类
     */
    boolean deleteCategory(Long id);

    /**
     * 检查分类是否可以删除
     */
    ShopCategoryDeleteCheck checkDelete(Long id);

    /**
     * 获取有店铺的分类列表（只返回至少有一个店铺的分类）
     */
    List<String> getCategoriesWithShops();

    /**
     * 删除检查结果
     */
    class ShopCategoryDeleteCheck {
        private boolean canDelete;
        private boolean hasChildren;
        private int childCount;
        private boolean hasShops;
        private int shopCount;

        public boolean isCanDelete() { return canDelete; }
        public void setCanDelete(boolean canDelete) { this.canDelete = canDelete; }
        public boolean isHasChildren() { return hasChildren; }
        public void setHasChildren(boolean hasChildren) { this.hasChildren = hasChildren; }
        public int getChildCount() { return childCount; }
        public void setChildCount(int childCount) { this.childCount = childCount; }
        public boolean isHasShops() { return hasShops; }
        public void setHasShops(boolean hasShops) { this.hasShops = hasShops; }
        public int getShopCount() { return shopCount; }
        public void setShopCount(int shopCount) { this.shopCount = shopCount; }
    }
}
