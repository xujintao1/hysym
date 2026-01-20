package com.mallmember.controller;

import com.mallmember.entity.MemberLevel;
import com.mallmember.service.IMemberLevelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping({"/api/member-level", "/api/member/level"})  // 支持两种路径
@CrossOrigin
public class MemberLevelController {

    @Autowired
    private IMemberLevelService memberLevelService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        try {
            log.info("开始查询会员等级列表");
            List<MemberLevel> levels = memberLevelService.listAllLevels();
            log.info("查询到 {} 个会员等级", levels != null ? levels.size() : 0);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", levels);
            return result;
        } catch (Exception e) {
            log.error("查询会员等级列表失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "查询失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        try {
            MemberLevel level = memberLevelService.getById(id);
            
            Map<String, Object> result = new HashMap<>();
            if (level == null) {
                result.put("code", 404);
                result.put("message", "会员等级不存在");
                result.put("data", null);
            } else {
                result.put("code", 200);
                result.put("message", "success");
                result.put("data", level);
            }
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取会员等级失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody MemberLevel level) {
        boolean success = memberLevelService.save(level);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        result.put("data", success);
        return result;
    }

    @PutMapping
    public Map<String, Object> update(@RequestBody MemberLevel level) {
        try {
            // 检查等级是否存在
            if (level.getId() == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 400);
                result.put("message", "等级ID不能为空");
                result.put("data", null);
                return result;
            }
            
            MemberLevel existingLevel = memberLevelService.getById(level.getId());
            if (existingLevel == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 404);
                result.put("message", "会员等级不存在");
                result.put("data", null);
                return result;
            }
            
            boolean success = memberLevelService.updateById(level);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "更新成功" : "更新失败");
            result.put("data", success);
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "更新失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    @PutMapping("/{id}")
    public Map<String, Object> updateById(@PathVariable Long id, @RequestBody MemberLevel level) {
        try {
            // 检查等级是否存在
            MemberLevel existingLevel = memberLevelService.getById(id);
            if (existingLevel == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 404);
                result.put("message", "会员等级不存在");
                result.put("data", null);
                return result;
            }
            
            level.setId(id);
            boolean success = memberLevelService.updateById(level);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "更新成功" : "更新失败");
            result.put("data", success);
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "更新失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean success = memberLevelService.removeById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        result.put("data", success);
        return result;
    }
    
    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            // 检查等级是否存在
            MemberLevel existingLevel = memberLevelService.getById(id);
            if (existingLevel == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 404);
                result.put("message", "会员等级不存在");
                result.put("data", null);
                return result;
            }
            
            MemberLevel level = new MemberLevel();
            level.setId(id);
            level.setStatus(status);
            boolean success = memberLevelService.updateById(level);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "状态更新成功" : "状态更新失败");
            result.put("data", success);
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "状态更新失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
}
