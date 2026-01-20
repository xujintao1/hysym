package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.ProductRecommendation;
import com.mallmember.service.IProductRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品推荐Controller（猜你喜欢等推荐位）
 */
@RestController
@RequestMapping("/api/product-recommendations")
@CrossOrigin
public class ProductRecommendationController {

    @Autowired
    private IProductRecommendationService productRecommendationService;

    /**
     * 根据位置获取推荐商品（小程序用）
     * GET /api/product-recommendations/by-position?position=home_guess
     */
    @GetMapping("/by-position")
    public Map<String, Object> getRecommendationsByPosition(@RequestParam String position) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<ProductRecommendation> recommendations = 
                productRecommendationService.getRecommendationsByPosition(position);
            
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", recommendations);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 分页查询推荐商品列表（后台管理用）
     * GET /api/product-recommendations/list
     */
    @GetMapping("/list")
    public Map<String, Object> getList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String productName
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            QueryWrapper<ProductRecommendation> queryWrapper = new QueryWrapper<>();
            
            if (position != null && !position.isEmpty()) {
                queryWrapper.eq("position", position);
            }
            
            if (status != null) {
                queryWrapper.eq("status", status);
            }
            
            if (productName != null && !productName.isEmpty()) {
                queryWrapper.like("product_name", productName);
            }
            
            queryWrapper.orderByDesc("sort_order");
            queryWrapper.orderByDesc("id");
            
            Page<ProductRecommendation> page = new Page<>(current, size);
            Page<ProductRecommendation> result = productRecommendationService.page(page, queryWrapper);
            
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", result);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 获取推荐详情
     * GET /api/product-recommendations/{id}
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            ProductRecommendation recommendation = productRecommendationService.getById(id);
            
            if (recommendation != null) {
                response.put("code", 200);
                response.put("message", "success");
                response.put("data", recommendation);
            } else {
                response.put("code", 404);
                response.put("message", "推荐不存在");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 添加推荐
     * POST /api/product-recommendations
     */
    @PostMapping
    public Map<String, Object> add(@RequestBody ProductRecommendation productRecommendation) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = productRecommendationService.save(productRecommendation);
            
            if (success) {
                response.put("code", 200);
                response.put("message", "添加成功");
                response.put("data", productRecommendation);
            } else {
                response.put("code", 500);
                response.put("message", "添加失败");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "添加失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 更新推荐
     * PUT /api/product-recommendations
     */
    @PutMapping
    public Map<String, Object> update(@RequestBody ProductRecommendation productRecommendation) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = productRecommendationService.updateById(productRecommendation);
            
            if (success) {
                response.put("code", 200);
                response.put("message", "更新成功");
                response.put("data", productRecommendation);
            } else {
                response.put("code", 500);
                response.put("message", "更新失败");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 删除推荐
     * DELETE /api/product-recommendations/{id}
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = productRecommendationService.removeById(id);
            
            if (success) {
                response.put("code", 200);
                response.put("message", "删除成功");
            } else {
                response.put("code", 500);
                response.put("message", "删除失败");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 更新推荐状态
     * PUT /api/product-recommendations/{id}/status
     */
    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            ProductRecommendation recommendation = new ProductRecommendation();
            recommendation.setId(id);
            recommendation.setStatus(status);
            
            boolean success = productRecommendationService.updateById(recommendation);
            
            if (success) {
                response.put("code", 200);
                response.put("message", "状态更新成功");
            } else {
                response.put("code", 500);
                response.put("message", "状态更新失败");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "状态更新失败: " + e.getMessage());
        }
        
        return response;
    }
}
