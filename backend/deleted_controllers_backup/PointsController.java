package com.mallmember.controller;

import com.mallmember.entity.PointsRecord;
import com.mallmember.entity.PointsRule;
import com.mallmember.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 积分管理Controller
 * 提供积分相关的REST API
 */
@RestController
@RequestMapping("/api/points-legacy")
@CrossOrigin
public class PointsController {
    
    @Autowired
    private PointsService pointsService;
    
    /**
     * 查询用户积分余额
     * GET /api/points/balance/{userId}
     */
    @GetMapping("/balance/{userId}")
    public Map<String, Object> getBalance(@PathVariable Long userId) {
        try {
            Integer balance = pointsService.getPointsBalance(userId);
            return success("查询成功", Map.of("userId", userId, "balance", balance));
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询用户积分明细
     * GET /api/points/records/{userId}?page=1&pageSize=10
     */
    @GetMapping("/records/{userId}")
    public Map<String, Object> getRecords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> data = pointsService.getPointsRecords(userId, page, pageSize);
            return success("查询成功", data);
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 手动增加积分（管理员功能）
     * POST /api/points/add
     */
    @PostMapping("/add")
    public Map<String, Object> addPoints(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.parseLong(params.get("userId").toString());
            Integer points = Integer.parseInt(params.get("points").toString());
            String type = params.getOrDefault("type", "activity").toString();
            String description = params.getOrDefault("description", "管理员赠送积分").toString();
            
            PointsRecord record = pointsService.addPoints(userId, points, type, description, null);
            return success("积分增加成功", record);
        } catch (Exception e) {
            return error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 扣减积分（兑换、消费）
     * POST /api/points/deduct
     */
    @PostMapping("/deduct")
    public Map<String, Object> deductPoints(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.parseLong(params.get("userId").toString());
            Integer points = Integer.parseInt(params.get("points").toString());
            String type = params.getOrDefault("type", "exchange").toString();
            String description = params.getOrDefault("description", "积分兑换").toString();
            
            PointsRecord record = pointsService.deductPoints(userId, points, type, description);
            return success("积分扣减成功", record);
        } catch (Exception e) {
            return error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询积分规则列表
     * GET /api/points/rules
     */
    @GetMapping("/rules")
    public Map<String, Object> getRules() {
        try {
            List<PointsRule> rules = pointsService.getPointsRules();
            return success("查询成功", Map.of("rules", rules));
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据类型查询积分规则
     * GET /api/points/rules/{type}
     */
    @GetMapping("/rules/{type}")
    public Map<String, Object> getRulesByType(@PathVariable String type) {
        try {
            List<PointsRule> rules = pointsService.getPointsRulesByType(type);
            return success("查询成功", Map.of("rules", rules));
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 订单消费获得积分（内部调用）
     * POST /api/points/earn/order
     */
    @PostMapping("/earn/order")
    public Map<String, Object> earnFromOrder(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.parseLong(params.get("userId").toString());
            Long orderId = Long.parseLong(params.get("orderId").toString());
            Double amount = Double.parseDouble(params.get("amount").toString());
            
            PointsRecord record = pointsService.earnPointsFromOrder(userId, orderId, amount);
            return success("积分发放成功", record);
        } catch (Exception e) {
            return error("操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 积分排行榜
     * GET /api/points/rank?limit=10
     */
    @GetMapping("/rank")
    public Map<String, Object> getRank(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> rankList = pointsService.getPointsRank(limit);
            return success("查询成功", Map.of("rankList", rankList));
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    // 工具方法
    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
    
    private Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        return result;
    }
}
