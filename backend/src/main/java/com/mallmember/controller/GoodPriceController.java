package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.GoodPrice;
import com.mallmember.service.GoodPriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 喵街好价控制器
 */
@RestController
@RequestMapping("/api/good-price")
@CrossOrigin
public class GoodPriceController {

    @Autowired
    private GoodPriceService goodPriceService;

    /**
     * 分页查询喵街好价商品列表（管理端）
     */
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String promotionType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer isRecommend,
            @RequestParam(required = false) Integer isHot,
            @RequestParam(required = false) Integer isNew
    ) {
        GoodPrice query = new GoodPrice();
        query.setProductName(productName);
        query.setPromotionType(promotionType);
        query.setStatus(status);
        query.setIsRecommend(isRecommend);
        query.setIsHot(isHot);
        query.setIsNew(isNew);

        Page<GoodPrice> page = goodPriceService.getGoodPricePage(current, size, query);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("data", page);
        return response;
    }

    /**
     * 获取上架商品列表（小程序端）
     */
    @GetMapping("/active")
    public Map<String, Object> getActiveList(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<GoodPrice> page = goodPriceService.getActiveGoodPricePage(current, size);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("data", page);
        return response;
    }

    /**
     * 根据ID查询商品详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        GoodPrice goodPrice = goodPriceService.getById(id);

        Map<String, Object> response = new HashMap<>();
        if (goodPrice != null) {
            response.put("code", 200);
            response.put("data", goodPrice);
        } else {
            response.put("code", 404);
            response.put("message", "商品不存在");
        }
        return response;
    }

    /**
     * 新增商品
     */
    @PostMapping
    public Map<String, Object> add(@RequestBody GoodPrice goodPrice) {
        boolean success = goodPriceService.saveOrUpdateGoodPrice(goodPrice);

        Map<String, Object> response = new HashMap<>();
        response.put("code", success ? 200 : 500);
        response.put("message", success ? "添加成功" : "添加失败");
        return response;
    }

    /**
     * 更新商品
     */
    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody GoodPrice goodPrice) {
        goodPrice.setId(id);
        boolean success = goodPriceService.saveOrUpdateGoodPrice(goodPrice);

        Map<String, Object> response = new HashMap<>();
        response.put("code", success ? 200 : 500);
        response.put("message", success ? "更新成功" : "更新失败");
        return response;
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean success = goodPriceService.removeById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("code", success ? 200 : 500);
        response.put("message", success ? "删除成功" : "删除失败");
        return response;
    }

    /**
     * 批量删除
     */
    @DeleteMapping("/batch")
    public Map<String, Object> batchDelete(@RequestBody List<Long> ids) {
        boolean success = goodPriceService.removeByIds(ids);

        Map<String, Object> response = new HashMap<>();
        response.put("code", success ? 200 : 500);
        response.put("message", success ? "批量删除成功" : "批量删除失败");
        return response;
    }

    /**
     * 上架/下架切换
     */
    @PutMapping("/{id}/toggle-status")
    public Map<String, Object> toggleStatus(@PathVariable Long id) {
        boolean success = goodPriceService.toggleStatus(id);

        Map<String, Object> response = new HashMap<>();
        response.put("code", success ? 200 : 500);
        response.put("message", success ? "状态切换成功" : "状态切换失败");
        return response;
    }

    /**
     * 批量上架
     */
    @PutMapping("/batch-online")
    public Map<String, Object> batchOnline(@RequestBody List<Long> ids) {
        boolean success = goodPriceService.batchOnline(ids);

        Map<String, Object> response = new HashMap<>();
        response.put("code", success ? 200 : 500);
        response.put("message", success ? "批量上架成功" : "批量上架失败");
        return response;
    }

    /**
     * 批量下架
     */
    @PutMapping("/batch-offline")
    public Map<String, Object> batchOffline(@RequestBody List<Long> ids) {
        boolean success = goodPriceService.batchOffline(ids);

        Map<String, Object> response = new HashMap<>();
        response.put("code", success ? 200 : 500);
        response.put("message", success ? "批量下架成功" : "批量下架失败");
        return response;
    }

    /**
     * 批量添加商品（从商品库选择）
     * 适用于从店铺商品中勾选多个商品，统一设置促销信息后批量添加
     */
    @PostMapping("/batch-add")
    public Map<String, Object> batchAdd(@RequestBody List<GoodPrice> goodPriceList) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (goodPriceList == null || goodPriceList.isEmpty()) {
                response.put("code", 400);
                response.put("message", "商品列表不能为空");
                return response;
            }

            // 批量保存
            boolean success = goodPriceService.saveBatch(goodPriceList);
            
            response.put("code", success ? 200 : 500);
            response.put("message", success ? "批量添加成功" : "批量添加失败");
            response.put("data", goodPriceList.size());
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "批量添加失败：" + e.getMessage());
        }
        
        return response;
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 统计总商品数
            long totalCount = goodPriceService.count();
            stats.put("total", totalCount);  // 前端使用total
            stats.put("totalCount", totalCount);
            
            // 统计上架商品数
            long onlineCount = goodPriceService.lambdaQuery()
                    .eq(GoodPrice::getStatus, 1)
                    .count();
            stats.put("online", onlineCount);  // 前端使用online
            stats.put("onlineCount", onlineCount);
            
            // 统计下架商品数
            long offlineCount = totalCount - onlineCount;
            stats.put("offlineCount", offlineCount);
            
            // 统计推荐商品数
            long recommendCount = goodPriceService.lambdaQuery()
                    .eq(GoodPrice::getIsRecommend, 1)
                    .count();
            stats.put("recommendCount", recommendCount);
            
            // 统计总销量
            List<GoodPrice> allProducts = goodPriceService.list();
            long totalSold = allProducts.stream()
                    .mapToLong(p -> p.getTotalSold() != null ? p.getTotalSold() : 0)
                    .sum();
            stats.put("totalSold", totalSold);
            
            response.put("code", 200);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取统计数据失败：" + e.getMessage());
        }
        
        return response;
    }
}
