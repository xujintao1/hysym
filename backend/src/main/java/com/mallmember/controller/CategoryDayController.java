package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.CategoryDay;
import com.mallmember.entity.CategoryDayProduct;
import com.mallmember.service.ICategoryDayProductService;
import com.mallmember.service.ICategoryDayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 品类日活动Controller
 */
@RestController
@RequestMapping("/api/category-day")
@CrossOrigin
public class CategoryDayController {

    @Autowired
    private ICategoryDayService categoryDayService;

    @Autowired
    private ICategoryDayProductService categoryDayProductService;

    /**
     * 分页查询品类日活动列表（管理后台用）
     * 支持 /api/category-day 和 /api/category-day/list 两种路由
     */
    @GetMapping({"", "/list"})
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long categoryId) {
        
        Page<CategoryDay> page = categoryDayService.listCategoryDays(current, size, status, categoryId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", page);
        return result;
    }

    /**
     * 获取品类日统计数据
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        try {
            // 获取所有品类日活动
            List<CategoryDay> allActivities = categoryDayService.list();
            
            // 统计数据
            int totalActivities = allActivities.size();
            int totalViews = allActivities.stream()
                    .mapToInt(activity -> activity.getViewCount() != null ? activity.getViewCount() : 0)
                    .sum();
            
            // 这里可以根据实际业务需求统计销售额和订单数
            // 目前返回模拟数据
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalActivities", totalActivities);
            stats.put("totalSales", 0); // 需要关联订单表统计
            stats.put("totalViews", totalViews);
            stats.put("totalOrders", 0); // 需要关联订单表统计
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", stats);
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取统计数据失败: " + e.getMessage());
            return result;
        }
    }

    /**
     * 获取进行中的品类日活动（小程序用）
     */
    @GetMapping("/active")
    public Map<String, Object> getActive(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<CategoryDay> page = categoryDayService.listActiveCategoryDays(current, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", page);
        return result;
    }

    /**
     * 根据ID查询品类日活动详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        CategoryDay categoryDay = categoryDayService.getById(id);
        
        if (categoryDay == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "品类日活动不存在");
            return result;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", categoryDay);
        return result;
    }

    /**
     * 获取品类日活动的商品列表
     */
    @GetMapping("/{id}/products")
    public Map<String, Object> getProducts(@PathVariable Long id) {
        // 增加浏览次数
        categoryDayService.increaseViewCount(id);
        
        List<CategoryDayProduct> products = categoryDayProductService.listByCategoryDayId(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", products);
        return result;
    }

    /**
     * 添加品类日活动
     */
    @PostMapping
    public Map<String, Object> add(@RequestBody CategoryDay categoryDay) {
        if (categoryDay.getStatus() == null) {
            categoryDay.setStatus(2); // 默认未开始
        }
        if (categoryDay.getViewCount() == null) {
            categoryDay.setViewCount(0);
        }
        if (categoryDay.getSortOrder() == null) {
            categoryDay.setSortOrder(0);
        }
        
        boolean success = categoryDayService.save(categoryDay);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        result.put("data", success ? categoryDay.getId() : null);
        return result;
    }

    /**
     * 更新品类日活动
     */
    @PutMapping
    public Map<String, Object> update(@RequestBody CategoryDay categoryDay) {
        boolean success = categoryDayService.updateById(categoryDay);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        result.put("data", success);
        return result;
    }

    /**
     * 删除品类日活动
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        // 先删除关联的商品
        categoryDayProductService.deleteByActivityId(id);
        
        // 再删除活动
        boolean success = categoryDayService.removeById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }

    /**
     * 批量添加商品到品类日活动
     */
    @PostMapping("/{id}/products")
    public Map<String, Object> addProducts(
            @PathVariable Long id,
            @RequestBody List<CategoryDayProduct> products) {
        
        boolean success = categoryDayProductService.batchAddProducts(id, products);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加商品成功" : "添加商品失败");
        result.put("data", success);
        return result;
    }

    /**
     * 更新品类日商品
     */
    @PutMapping("/products/{productId}")
    public Map<String, Object> updateProduct(
            @PathVariable Long productId,
            @RequestBody CategoryDayProduct product) {
        
        product.setId(productId);
        boolean success = categoryDayProductService.updateById(product);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        result.put("data", success);
        return result;
    }

    /**
     * 删除品类日商品
     */
    @DeleteMapping("/products/{productId}")
    public Map<String, Object> deleteProduct(@PathVariable Long productId) {
        boolean success = categoryDayProductService.removeById(productId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }

    /**
     * 更新品类日活动状态
     */
    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        
        CategoryDay categoryDay = categoryDayService.getById(id);
        if (categoryDay == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "品类日活动不存在");
            return result;
        }
        
        categoryDay.setStatus(status);
        boolean success = categoryDayService.updateById(categoryDay);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "状态更新成功" : "状态更新失败");
        result.put("data", success);
        return result;
    }
}
