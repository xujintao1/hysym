package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.Product;
import com.mallmember.service.IProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品品类查询Controller
 * 用于小程序品类馆（美妆馆、运动馆等）的商品查询
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin
public class ProductCategoryController {

    @Autowired
    private IProductService productService;

    /**
     * 按品类查询商品
     * GET /api/products/by-category?categoryId=61&sortBy=sales&pageSize=50
     */
    @GetMapping("/by-category")
    public Map<String, Object> getProductsByCategory(
            @RequestParam(required = true) Long categoryId,
            @RequestParam(defaultValue = "sales") String sortBy,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_id", categoryId);
            queryWrapper.eq("status", 1); // 只查询上架商品
            
            // 排序
            switch (sortBy) {
                case "sales":
                    queryWrapper.orderByDesc("sales_count"); // 按销量降序
                    break;
                case "price_asc":
                    queryWrapper.orderByAsc("price"); // 按价格升序
                    break;
                case "price_desc":
                    queryWrapper.orderByDesc("price"); // 按价格降序
                    break;
                default:
                    queryWrapper.orderByDesc("create_time"); // 默认按创建时间降序
            }
            
            Page<Product> productPage = new Page<>(page, pageSize);
            Page<Product> result = productService.page(productPage, queryWrapper);
            
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", result.getRecords());
            response.put("total", result.getTotal());
            response.put("page", result.getCurrent());
            response.put("pageSize", result.getSize());
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 按品类获取热门商品（用于首页展示）
     * GET /api/products/hot-by-category?categoryId=61&limit=10
     */
    @GetMapping("/hot-by-category")
    public Map<String, Object> getHotProductsByCategory(
            @RequestParam(required = true) Long categoryId,
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_id", categoryId);
            queryWrapper.eq("status", 1);
            queryWrapper.orderByDesc("sales_count");
            queryWrapper.last("LIMIT " + limit);
            
            List<Product> products = productService.list(queryWrapper);
            
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", products);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 多品类查询（用于综合排行榜）
     * GET /api/products/by-categories?categoryIds=61,84,65&limit=20
     */
    @GetMapping("/by-categories")
    public Map<String, Object> getProductsByCategories(
            @RequestParam(required = true) String categoryIds,
            @RequestParam(defaultValue = "sales") String sortBy,
            @RequestParam(defaultValue = "20") Integer limit
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String[] ids = categoryIds.split(",");
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.in("category_id", (Object[]) ids);
            queryWrapper.eq("status", 1);
            
            // 排序
            if ("sales".equals(sortBy)) {
                queryWrapper.orderByDesc("sales_count");
            } else {
                queryWrapper.orderByDesc("create_time");
            }
            
            queryWrapper.last("LIMIT " + limit);
            
            List<Product> products = productService.list(queryWrapper);
            
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", products);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 按榜单查询商品（用于榜单详情页）
     * GET /api/products/by-rank?type=beauty&rankId=1&page=1&pageSize=20
     */
    @GetMapping("/by-rank")
    public Map<String, Object> getProductsByRank(
            @RequestParam(required = true) String type,
            @RequestParam(required = true) String rankId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 品类ID映射
            Map<String, Long> categoryMap = new HashMap<>();
            categoryMap.put("beauty", 61L);  // 美妆
            categoryMap.put("sports", 84L);  // 运动
            categoryMap.put("women", 65L);   // 女装
            categoryMap.put("kids", 95L);    // 童装
            categoryMap.put("home", 72L);    // 家居
            
            Long categoryId = categoryMap.get(type);
            if (categoryId == null) {
                response.put("code", 400);
                response.put("message", "无效的品类类型");
                return response;
            }
            
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_id", categoryId);
            queryWrapper.eq("status", 1);
            queryWrapper.orderByDesc("sales_count");
            
            Page<Product> productPage = new Page<>(page, pageSize);
            Page<Product> result = productService.page(productPage, queryWrapper);
            
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", result.getRecords());
            response.put("total", result.getTotal());
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 获取品类统计信息
     * GET /api/products/category-stats?categoryId=61
     */
    @GetMapping("/category-stats")
    public Map<String, Object> getCategoryStats(@RequestParam(required = true) Long categoryId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_id", categoryId);
            queryWrapper.eq("status", 1);
            
            long totalCount = productService.count(queryWrapper);
            
            // 获取该品类下的商品
            List<Product> products = productService.list(queryWrapper);
            
            // 计算统计信息
            double totalSales = products.stream().mapToDouble(p -> p.getSalesCount() != null ? p.getSalesCount() : 0).sum();
            double avgPrice = products.stream().mapToDouble(p -> p.getPrice() != null ? p.getPrice().doubleValue() : 0).average().orElse(0);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCount", totalCount);
            stats.put("totalSales", totalSales);
            stats.put("avgPrice", String.format("%.2f", avgPrice));
            
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", stats);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }
}
