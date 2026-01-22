package com.mallmember.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.Category;
import com.mallmember.service.ICategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 分类管理控制器
 */
@Tag(name = "分类管理", description = "商品分类管理相关API")
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private ICategoryService categoryService;

    @Operation(summary = "分页查询分类列表")
    @GetMapping("/list")
    public Result<IPage<Category>> getCategoryList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<Category> page = new Page<>(current, size);
        IPage<Category> result = categoryService.getCategoryPage(page, name, status);
        return Result.success(result);
    }

    @Operation(summary = "获取分类树形结构")
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> getCategoryTree() {
        List<Map<String, Object>> tree = categoryService.getCategoryTree();
        return Result.success(tree);
    }

    @Operation(summary = "获取一级分类列表")
    @GetMapping("/first-level")
    public Result<List<Category>> getFirstLevelCategories() {
        List<Category> categories = categoryService.getFirstLevelCategories();
        return Result.success(categories);
    }

    @Operation(summary = "获取子分类列表")
    @GetMapping("/children")
    public Result<List<Category>> getChildrenCategories(@RequestParam(required = false) Long parentId) {
        if (parentId == null) {
            // 如果没有传parentId，返回一级分类
            List<Category> categories = categoryService.getFirstLevelCategories();
            return Result.success(categories);
        }
        List<Category> children = categoryService.getChildCategories(parentId);
        return Result.success(children);
    }

    @Operation(summary = "获取分类详情")
    @GetMapping(value = "/{id:\\d+}")  // 限制id只能是数字
    public Result<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }

    @Operation(summary = "创建分类")
    @PostMapping
    public Result<Long> createCategory(@RequestBody Category category) {
        // 设置默认值
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        
        // 验证分类名称
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return Result.error("分类名称不能为空");
        }
        
        System.out.println("创建分类 - 接收到的数据: " + category);
        System.out.println("分类名称: " + category.getName());
        
        boolean success = categoryService.save(category);
        if (success) {
            // 返回新创建的分类ID
            return Result.success(category.getId());
        } else {
            return Result.error("创建失败");
        }
    }

    @Operation(summary = "更新分类")
    @PutMapping
    public Result<String> updateCategory(@RequestBody Category category) {
        if (category.getId() == null) {
            return Result.error("分类ID不能为空");
        }
        boolean success = categoryService.updateById(category);
        return success ? Result.success("分类更新成功") : Result.error("更新失败");
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<String> deleteCategory(@PathVariable Long id) {
        // 检查是否可以删除
        Map<String, Object> checkResult = categoryService.checkBeforeDelete(id);
        
        if (!(Boolean) checkResult.get("canDelete")) {
            StringBuilder message = new StringBuilder("无法删除该分类：");
            if ((Boolean) checkResult.get("hasChildren")) {
                message.append("存在 ").append(checkResult.get("childCount")).append(" 个子分类；");
            }
            if ((Boolean) checkResult.get("hasProducts")) {
                message.append("关联了 ").append(checkResult.get("productCount")).append(" 个商品；");
            }
            return Result.error(message.toString());
        }
        
        boolean success = categoryService.deleteCategory(id);
        return success ? Result.success("分类删除成功") : Result.error("删除失败");
    }

    @Operation(summary = "更新分类排序")
    @PutMapping("/sort")
    public Result<String> updateSort(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer sortOrder = Integer.valueOf(params.get("sortOrder").toString());
        
        boolean success = categoryService.updateSort(id, sortOrder);
        return success ? Result.success("排序更新成功") : Result.error("更新失败");
    }

    @Operation(summary = "检查删除前的关联")
    @GetMapping("/{id}/check")
    public Result<Map<String, Object>> checkBeforeDelete(@PathVariable Long id) {
        Map<String, Object> result = categoryService.checkBeforeDelete(id);
        return Result.success(result);
    }

    @Operation(summary = "批量导入分类", description = "批量导入商品分类数据")
    @PostMapping("/batch-import")
    public Result<Map<String, Object>> batchImport(@RequestBody List<Category> categories) {
        if (categories == null || categories.isEmpty()) {
            return Result.error("导入数据不能为空");
        }
        
        int successCount = 0;
        int failCount = 0;
        java.util.List<String> errors = new java.util.ArrayList<>();
        
        for (int i = 0; i < categories.size(); i++) {
            Category category = categories.get(i);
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
                
                boolean success = categoryService.save(category);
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
        
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);
        result.put("total", categories.size());
        
        return Result.success(result);
    }
}
