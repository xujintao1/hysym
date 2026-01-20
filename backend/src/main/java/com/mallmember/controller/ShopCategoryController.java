package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.entity.ShopCategory;
import com.mallmember.service.ShopCategoryService;
import com.mallmember.service.ShopCategoryService.ShopCategoryDeleteCheck;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 店铺分类管理控制器
 */
@Tag(name = "店铺分类管理", description = "店铺分类的增删改查接口")
@RestController
@RequestMapping("/api/shop-categories")
public class ShopCategoryController {

    @Autowired
    private ShopCategoryService shopCategoryService;

    /**
     * 获取店铺分类树形结构（所有分类）
     */
    @Operation(summary = "获取分类树", description = "获取店铺分类的树形结构，包含所有分类")
    @GetMapping("/tree")
    public Result<List<ShopCategory>> getTree() {
        List<ShopCategory> tree = shopCategoryService.getTree();
        return Result.success(tree);
    }

    /**
     * 获取启用的店铺分类树形结构
     */
    @Operation(summary = "获取启用的分类树", description = "获取状态为启用的店铺分类树形结构")
    @GetMapping("/enabled-tree")
    public Result<List<ShopCategory>> getEnabledTree() {
        List<ShopCategory> tree = shopCategoryService.getEnabledTree();
        return Result.success(tree);
    }

    /**
     * 获取所有分类列表（扁平结构）
     */
    @Operation(summary = "获取分类列表", description = "获取所有店铺分类的扁平列表")
    @GetMapping("/list")
    public Result<List<ShopCategory>> getList() {
        List<ShopCategory> list = shopCategoryService.getAllList();
        return Result.success(list);
    }

    /**
     * 获取分类详情
     */
    @Operation(summary = "获取分类详情", description = "根据ID获取分类详情")
    @GetMapping("/{id}")
    public Result<ShopCategory> getById(@PathVariable Long id) {
        ShopCategory category = shopCategoryService.getById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }

    /**
     * 创建分类
     */
    @Operation(summary = "创建分类", description = "创建新的店铺分类")
    @PostMapping
    public Result<ShopCategory> create(@RequestBody ShopCategory category) {
        boolean success = shopCategoryService.createCategory(category);
        if (success) {
            return Result.success(category);
        }
        return Result.error("创建失败");
    }

    /**
     * 更新分类
     */
    @Operation(summary = "更新分类", description = "更新店铺分类信息")
    @PutMapping
    public Result<Void> update(@RequestBody ShopCategory category) {
        if (category.getId() == null) {
            return Result.error("分类ID不能为空");
        }
        boolean success = shopCategoryService.updateCategory(category);
        if (success) {
            return Result.success();
        }
        return Result.error("更新失败");
    }

    /**
     * 删除分类
     */
    @Operation(summary = "删除分类", description = "删除店铺分类（同时删除子分类）")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        // 先检查是否可以删除
        ShopCategoryDeleteCheck check = shopCategoryService.checkDelete(id);
        if (!check.isCanDelete()) {
            String msg = "无法删除：";
            if (check.isHasChildren()) {
                msg += "存在" + check.getChildCount() + "个子分类；";
            }
            if (check.isHasShops()) {
                msg += "关联了" + check.getShopCount() + "个店铺";
            }
            return Result.error(msg);
        }
        
        boolean success = shopCategoryService.deleteCategory(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 检查分类是否可删除
     */
    @Operation(summary = "检查可删除性", description = "检查分类是否可以被删除")
    @GetMapping("/{id}/check-delete")
    public Result<ShopCategoryDeleteCheck> checkDelete(@PathVariable Long id) {
        ShopCategoryDeleteCheck check = shopCategoryService.checkDelete(id);
        return Result.success(check);
    }

    /**
     * 更新分类状态
     */
    @Operation(summary = "更新状态", description = "启用或禁用分类")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        ShopCategory category = new ShopCategory();
        category.setId(id);
        category.setStatus(status);
        boolean success = shopCategoryService.updateCategory(category);
        if (success) {
            return Result.success();
        }
        return Result.error("状态更新失败");
    }

    /**
     * 获取有店铺的分类列表
     */
    @Operation(summary = "获取有店铺的分类", description = "只返回至少有一个营业中店铺的分类名称列表")
    @GetMapping("/with-shops")
    public Result<List<String>> getCategoriesWithShops() {
        List<String> categories = shopCategoryService.getCategoriesWithShops();
        return Result.success(categories);
    }

    /**
     * 批量导入店铺分类
     */
    @Operation(summary = "批量导入分类", description = "批量导入店铺分类数据")
    @PostMapping("/batch-import")
    public Result<java.util.Map<String, Object>> batchImport(@RequestBody List<ShopCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return Result.error("导入数据不能为空");
        }
        
        int successCount = 0;
        int failCount = 0;
        java.util.List<String> errors = new java.util.ArrayList<>();
        
        for (int i = 0; i < categories.size(); i++) {
            ShopCategory category = categories.get(i);
            try {
                // 验证必填字段
                if (category.getName() == null || category.getName().trim().isEmpty()) {
                    errors.add("第" + (i + 1) + "行：分类名称不能为空");
                    failCount++;
                    continue;
                }
                
                // 设置默认值
                if (category.getSortOrder() == null) {
                    category.setSortOrder(0);
                }
                if (category.getStatus() == null) {
                    category.setStatus(1);
                }
                if (category.getParentId() == null) {
                    category.setParentId(0L);
                }
                
                boolean success = shopCategoryService.createCategory(category);
                if (success) {
                    successCount++;
                } else {
                    errors.add("第" + (i + 1) + "行：" + category.getName() + " 导入失败");
                    failCount++;
                }
            } catch (Exception e) {
                errors.add("第" + (i + 1) + "行：" + e.getMessage());
                failCount++;
            }
        }
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);
        result.put("total", categories.size());
        
        if (failCount == 0) {
            return Result.success(result);
        } else if (successCount > 0) {
            return Result.success(result);  // 部分成功
        } else {
            return Result.error("导入失败");
        }
    }
}
