package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.Banner;
import com.mallmember.service.IBannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 轮播图管理控制器
 */
@RestController
@RequestMapping("/api/banner")
@CrossOrigin
public class BannerController {

    @Autowired
    private IBannerService bannerService;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        
        Page<Banner> page = bannerService.listBanners(current, size, title, status);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", page);
        return result;
    }

    @GetMapping("/active")
    public Map<String, Object> getActiveBanners() {
        List<Banner> banners = bannerService.getActiveBanners();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", banners);
        return result;
    }

    @GetMapping(value = "/{id:\\d+}")  // 限制id只能是数字，避免与/active冲突
    public Map<String, Object> getById(@PathVariable Long id) {
        Banner banner = bannerService.getById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", banner);
        return result;
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody Banner banner) {
        boolean success = bannerService.save(banner);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        result.put("data", success);
        return result;
    }

    @PutMapping
    public Map<String, Object> update(@RequestBody Banner banner) {
        boolean success = bannerService.updateById(banner);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        result.put("data", success);
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean success = bannerService.removeById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }

    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = bannerService.updateStatus(id, status);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "状态更新成功" : "状态更新失败");
        result.put("data", success);
        return result;
    }

    @PutMapping("/sort")
    public Map<String, Object> updateSortOrder(@RequestBody List<Long> ids) {
        boolean success = bannerService.batchUpdateSortOrder(ids);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "排序更新成功" : "排序更新失败");
        result.put("data", success);
        return result;
    }

    /**
     * 获取轮播图统计数据
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        
        // 获取所有轮播图
        List<Banner> allBanners = bannerService.list();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", allBanners.size());
        stats.put("enabled", allBanners.stream().filter(b -> b.getStatus() != null && b.getStatus() == 1).count());
        stats.put("global", allBanners.stream().filter(b -> b.getShopId() == null || b.getShopId() == 0).count());
        stats.put("shop", allBanners.stream().filter(b -> b.getShopId() != null && b.getShopId() > 0).count());
        
        result.put("data", stats);
        return result;
    }
}
