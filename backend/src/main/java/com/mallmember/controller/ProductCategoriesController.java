package com.mallmember.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.Category;
import com.mallmember.service.ICategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品品类控制器 - 为前端提供品类列表
 */
@Tag(name = "商品品类管理", description = "商品品类管理相关API")
@RestController
@RequestMapping("/api/product-categories")
public class ProductCategoriesController {

    @Autowired
    private ICategoryService categoryService;

    /**
     * 分页查询品类列表
     */
    @Operation(summary = "分页查询品类列表")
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

    /**
     * 获取所有品类（用于下拉选择）
     */
    @Operation(summary = "获取所有品类")
    @GetMapping("/all")
    public Result<java.util.List<Category>> getAllCategories() {
        java.util.List<Category> list = categoryService.list();
        return Result.success(list);
    }
}
