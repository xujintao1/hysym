package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.Promotion;
import com.mallmember.service.IPromotionService;
import com.mallmember.service.IActivitySignupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/promotion")
@CrossOrigin
public class PromotionController {

    @Autowired
    private IPromotionService promotionService;
    
    @Autowired
    private IActivitySignupService signupService;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        
        Page<Promotion> page = promotionService.listPromotions(current, size, title, type, status);
        
        // 为每个活动添加报名人数统计
        List<Map<String, Object>> enrichedRecords = page.getRecords().stream()
            .map(promotion -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", promotion.getId());
                map.put("title", promotion.getTitle());
                map.put("type", promotion.getType());
                map.put("status", promotion.getStatus());
                map.put("startTime", promotion.getStartTime());
                map.put("endTime", promotion.getEndTime());
                map.put("signupStartTime", promotion.getSignupStartTime());
                map.put("signupEndTime", promotion.getSignupEndTime());
                map.put("maxParticipants", promotion.getMaxParticipants());
                map.put("signupPoints", promotion.getSignupPoints());
                map.put("bannerImage", promotion.getBannerImage());
                map.put("description", promotion.getDescription());
                
                // 统计报名人数
                int signupCount = signupService.getSignupCount(promotion.getId());
                map.put("signupCount", signupCount);
                
                // 统计核销人数
                int verifiedCount = signupService.getVerifiedCount(promotion.getId());
                map.put("verifiedCount", verifiedCount);
                
                return map;
            })
            .collect(Collectors.toList());
        
        Map<String, Object> pageData = new HashMap<>();
        pageData.put("records", enrichedRecords);
        pageData.put("total", page.getTotal());
        pageData.put("size", page.getSize());
        pageData.put("current", page.getCurrent());
        pageData.put("pages", page.getPages());
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", pageData);
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Promotion promotion = promotionService.getById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", promotion);
        return result;
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody Promotion promotion) {
        boolean success = promotionService.save(promotion);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        result.put("data", success);
        return result;
    }

    @PutMapping
    public Map<String, Object> update(@RequestBody Promotion promotion) {
        boolean success = promotionService.updateById(promotion);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        result.put("data", success);
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean success = promotionService.removeById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }
}
