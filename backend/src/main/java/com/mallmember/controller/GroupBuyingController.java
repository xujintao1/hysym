package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.dto.GroupBuyingStatsDTO;
import com.mallmember.entity.GroupBuying;
import com.mallmember.entity.GroupBuyingMember;
import com.mallmember.entity.GroupBuyingRecord;
import com.mallmember.entity.Product;
import com.mallmember.service.IGroupBuyingMemberService;
import com.mallmember.service.IGroupBuyingRecordService;
import com.mallmember.service.IGroupBuyingService;
import com.mallmember.service.IProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/group-buying")
@CrossOrigin
public class GroupBuyingController {

    @Autowired
    private IGroupBuyingService groupBuyingService;
    
    @Autowired
    private IGroupBuyingRecordService groupBuyingRecordService;
    
    @Autowired
    private IGroupBuyingMemberService groupBuyingMemberService;
    
    @Autowired
    private IProductService productService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Integer status) {
        
        Page<GroupBuying> page = groupBuyingService.listGroupBuyings(current, size, productId, status);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", page);
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        GroupBuying groupBuying = groupBuyingService.getById(id);
        
        Map<String, Object> map = convertToMap(groupBuying);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", map);
        return result;
    }

    /**
     * 将GroupBuying转换为Map，从商品表获取轮播图
     */
    private Map<String, Object> convertToMap(GroupBuying groupBuying) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", groupBuying.getId());
        map.put("activityName", groupBuying.getActivityName());
        map.put("productId", groupBuying.getProductId());
        map.put("productName", groupBuying.getProductName());
        map.put("productImage", groupBuying.getProductImage());
        map.put("promotionId", groupBuying.getPromotionId());
        map.put("originalPrice", groupBuying.getOriginalPrice());
        map.put("groupPrice", groupBuying.getGroupPrice());
        map.put("stock", groupBuying.getStock());
        map.put("totalSold", groupBuying.getTotalSold());
        map.put("minPeople", groupBuying.getMinPeople());
        map.put("maxPeople", groupBuying.getMaxPeople());
        map.put("currentPeople", groupBuying.getCurrentPeople());
        map.put("successCount", groupBuying.getSuccessCount());
        map.put("status", groupBuying.getStatus());
        map.put("startTime", groupBuying.getStartTime());
        map.put("endTime", groupBuying.getEndTime());
        map.put("createdAt", groupBuying.getCreatedAt());
        map.put("updatedAt", groupBuying.getUpdatedAt());
        
        // 从商品表获取轮播图（images字段）
        if (groupBuying.getProductId() != null) {
            Product product = productService.getById(groupBuying.getProductId());
            if (product != null && product.getImages() != null && !product.getImages().trim().isEmpty()) {
                try {
                    // 解析JSON数组
                    List<String> imageList = objectMapper.readValue(
                        product.getImages(), 
                        new TypeReference<List<String>>(){}
                    );
                    map.put("images", imageList);
                } catch (Exception e) {
                    // 如果JSON解析失败，尝试按逗号分隔
                    String[] images = product.getImages().split(",");
                    List<String> imageList = Arrays.stream(images)
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .collect(Collectors.toList());
                    map.put("images", imageList);
                }
            } else {
                map.put("images", new ArrayList<>());
            }
        } else {
            map.put("images", new ArrayList<>());
        }
        
        return map;
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody GroupBuying groupBuying) {
        if (groupBuying.getCurrentPeople() == null) {
            groupBuying.setCurrentPeople(0);
        }
        if (groupBuying.getSuccessCount() == null) {
            groupBuying.setSuccessCount(0);
        }
        
        boolean success = groupBuyingService.save(groupBuying);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        result.put("data", success);
        return result;
    }

    @PutMapping
    public Map<String, Object> update(@RequestBody GroupBuying groupBuying) {
        boolean success = groupBuyingService.updateById(groupBuying);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        result.put("data", success);
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean success = groupBuyingService.removeById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }

    @PutMapping("/{id}/end")
    public Map<String, Object> endGroupBuying(@PathVariable Long id) {
        GroupBuying groupBuying = groupBuyingService.getById(id);
        if (groupBuying != null) {
            groupBuying.setStatus(0);
            boolean success = groupBuyingService.updateById(groupBuying);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "结束成功" : "结束失败");
            result.put("data", success);
            return result;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 404);
        result.put("message", "拼团不存在");
        result.put("data", false);
        return result;
    }

    /**
     * 小程序专用：获取进行中的拼团活动列表
     */
    @GetMapping("/active")
    public Map<String, Object> getActive(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<GroupBuying> page = groupBuyingService.listActiveGroupBuying(current, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", page);
        return result;
    }

    /**
     * 小程序专用：用户发起拼团
     */
    @PostMapping("/{activityId}/create-group")
    public Map<String, Object> createGroup(
            @PathVariable Long activityId,
            @RequestBody Map<String, Object> params) {
        
        Long userId = ((Number) params.get("userId")).longValue();
        
        // 验证活动是否存在且有效
        GroupBuying activity = groupBuyingService.getById(activityId);
        if (activity == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "拼团活动不存在");
            return result;
        }
        
        if (activity.getStatus() != 1) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "拼团活动已结束");
            return result;
        }
        
        if (activity.getStock() <= 0) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "库存不足");
            return result;
        }
        
        // TODO: 实际项目中应该创建group_order表记录拼团订单
        // 这里简化处理，返回一个模拟的拼团ID
        Long groupId = System.currentTimeMillis() % 100000;
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "开团成功");
        result.put("data", groupId);
        return result;
    }

    /**
     * 获取拼团统计数据
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        GroupBuyingStatsDTO stats = new GroupBuyingStatsDTO();
        
        // 统计进行中的活动数量
        int totalActivities = groupBuyingService.lambdaQuery()
                .eq(GroupBuying::getStatus, 1)
                .count()
                .intValue();
        stats.setTotalActivities(totalActivities);
        
        // 统计总参团人数（所有活动的currentPeople总和）
        List<GroupBuying> activeActivities = groupBuyingService.lambdaQuery()
                .eq(GroupBuying::getStatus, 1)
                .list();
        int totalPeople = activeActivities.stream()
                .mapToInt(a -> a.getCurrentPeople() != null ? a.getCurrentPeople() : 0)
                .sum();
        stats.setTotalPeople(totalPeople);
        
        // 统计成功订单数（所有活动的successCount总和）
        int successOrders = activeActivities.stream()
                .mapToInt(a -> a.getSuccessCount() != null ? a.getSuccessCount() : 0)
                .sum();
        stats.setSuccessOrders(successOrders);
        
        // 统计总销售额（groupPrice * totalSold）
        BigDecimal totalRevenue = activeActivities.stream()
                .map(a -> {
                    BigDecimal price = a.getGroupPrice() != null ? a.getGroupPrice() : BigDecimal.ZERO;
                    int sold = a.getTotalSold() != null ? a.getTotalSold() : 0;
                    return price.multiply(BigDecimal.valueOf(sold));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.setTotalRevenue(totalRevenue);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", stats);
        return result;
    }

    /**
     * 获取拼团实例列表
     */
    @GetMapping("/{activityId}/instances")
    public Map<String, Object> getInstances(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<GroupBuyingRecord> page = groupBuyingRecordService.listByActivityId(activityId, current, size);
        
        // 为每个记录添加成员列表
        page.getRecords().forEach(record -> {
            // 可以选择性地加载成员数据
            // List<GroupBuyingMember> members = groupBuyingMemberService.listByRecordId(record.getId());
            // record.setMembers(members); // 需要在GroupBuyingRecord中添加transient字段
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", page);
        return result;
    }

    /**
     * 获取拼团成员列表
     */
    @GetMapping("/instance/{recordId}/members")
    public Map<String, Object> getMembers(@PathVariable Long recordId) {
        List<GroupBuyingMember> members = groupBuyingMemberService.listByRecordId(recordId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", members);
        return result;
    }

    /**
     * 关闭/取消拼团实例
     */
    @PutMapping("/instance/{recordId}/cancel")
    public Map<String, Object> cancelInstance(@PathVariable Long recordId) {
        boolean success = groupBuyingRecordService.cancelRecord(recordId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "关闭成功" : "关闭失败");
        result.put("data", success);
        return result;
    }

    /**
     * 批量结束活动
     */
    @PutMapping("/batch-end")
    public Map<String, Object> batchEnd(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "请选择要结束的活动");
            return result;
        }
        
        int successCount = 0;
        for (Long id : ids) {
            GroupBuying groupBuying = groupBuyingService.getById(id);
            if (groupBuying != null) {
                groupBuying.setStatus(0);
                if (groupBuyingService.updateById(groupBuying)) {
                    successCount++;
                }
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", String.format("成功结束%d个活动", successCount));
        result.put("data", successCount);
        return result;
    }

    /**
     * 批量删除活动
     */
    @DeleteMapping("/batch-delete")
    public Map<String, Object> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "请选择要删除的活动");
            return result;
        }
        
        boolean success = groupBuyingService.removeByIds(ids);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }
}
