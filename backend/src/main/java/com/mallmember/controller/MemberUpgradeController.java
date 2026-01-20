package com.mallmember.controller;

import com.mallmember.entity.MemberUpgradeRecord;
import com.mallmember.entity.MemberUpgradeRule;
import com.mallmember.service.MemberUpgradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员升级管理Controller
 */
@RestController
@RequestMapping("/api/member/upgrade")
@CrossOrigin
public class MemberUpgradeController {
    
    @Autowired
    private MemberUpgradeService upgradeService;
    
    /**
     * 检查升级资格
     * GET /api/member/upgrade/check/{userId}
     */
    @GetMapping("/check/{userId}")
    public Map<String, Object> checkEligibility(@PathVariable Long userId) {
        try {
            Map<String, Object> result = upgradeService.checkUpgradeEligibility(userId);
            return success("查询成功", result);
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 手动升级
     * POST /api/member/upgrade
     */
    @PostMapping
    public Map<String, Object> upgrade(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.parseLong(params.get("userId").toString());
            Integer toLevel = Integer.parseInt(params.get("toLevel").toString());
            
            MemberUpgradeRecord record = upgradeService.upgradeUser(userId, toLevel);
            return success("升级成功", record);
        } catch (Exception e) {
            return error("升级失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询用户升级记录
     * GET /api/member/upgrade/history/{userId}
     * GET /api/member/upgrade/records/{userId} (别名)
     */
    @GetMapping({"/history/{userId}", "/records/{userId}"})
    public Map<String, Object> getRecords(@PathVariable Long userId) {
        try {
            List<MemberUpgradeRecord> records = upgradeService.getUserUpgradeRecords(userId);
            return success("查询成功", Map.of("records", records, "total", records.size()));
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有升级规则
     * GET /api/member/upgrade/rules
     */
    @GetMapping("/rules")
    public Map<String, Object> getRules() {
        try {
            List<MemberUpgradeRule> rules = upgradeService.getAllRules();
            return success("查询成功", Map.of("rules", rules));
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建升级规则
     * POST /api/member/upgrade/rules
     */
    @PostMapping("/rules")
    public Map<String, Object> createRule(@RequestBody MemberUpgradeRule rule) {
        try {
            MemberUpgradeRule created = upgradeService.createRule(rule);
            return success("创建成功", created);
        } catch (Exception e) {
            return error("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新升级规则
     * PUT /api/member/upgrade/rules/{id}
     */
    @PutMapping("/rules/{id}")
    public Map<String, Object> updateRule(@PathVariable Long id, @RequestBody MemberUpgradeRule rule) {
        try {
            rule.setId(id);
            MemberUpgradeRule updated = upgradeService.updateRule(rule);
            return success("更新成功", updated);
        } catch (Exception e) {
            return error("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除升级规则
     * DELETE /api/member/upgrade/rules/{id}
     */
    @DeleteMapping("/rules/{id}")
    public Map<String, Object> deleteRule(@PathVariable Long id) {
        try {
            upgradeService.deleteRule(id);
            return success("删除成功", null);
        } catch (Exception e) {
            return error("删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 手动触发自动升级任务（管理员）
     * POST /api/member/upgrade/auto
     */
    @PostMapping("/auto")
    public Map<String, Object> autoUpgrade() {
        try {
            int count = upgradeService.autoUpgradeAllUsers();
            return success("自动升级完成", Map.of("upgradedCount", count));
        } catch (Exception e) {
            return error("自动升级失败：" + e.getMessage());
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
