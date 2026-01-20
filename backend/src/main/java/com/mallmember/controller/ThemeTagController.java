package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.ThemeTag;
import com.mallmember.service.IThemeTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 主题标签Controller
 * 用于首页潮玩二次元、生活服务、美食等专题区域
 */
@RestController
@RequestMapping("/api/theme-tags")
@CrossOrigin
public class ThemeTagController {

    @Autowired
    private IThemeTagService themeTagService;

    /**
     * 根据区域获取标签列表（小程序用）
     * GET /api/theme-tags/by-section?section=anime
     */
    @GetMapping("/by-section")
    public Map<String, Object> getTagsBySection(@RequestParam String section) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<ThemeTag> tags = themeTagService.getTagsBySection(section);
            
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", tags);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 分页查询标签列表（后台管理用）
     * GET /api/theme-tags/list
     */
    @GetMapping("/list")
    public Map<String, Object> getList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String section,
            @RequestParam(required = false) Integer status
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            QueryWrapper<ThemeTag> queryWrapper = new QueryWrapper<>();
            
            if (section != null && !section.isEmpty()) {
                queryWrapper.eq("section", section);
            }
            
            if (status != null) {
                queryWrapper.eq("status", status);
            }
            
            queryWrapper.orderByDesc("sort_order");
            queryWrapper.orderByDesc("id");
            
            Page<ThemeTag> page = new Page<>(current, size);
            Page<ThemeTag> result = themeTagService.page(page, queryWrapper);
            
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
     * 获取标签详情
     * GET /api/theme-tags/{id}
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            ThemeTag tag = themeTagService.getById(id);
            
            if (tag != null) {
                response.put("code", 200);
                response.put("message", "success");
                response.put("data", tag);
            } else {
                response.put("code", 404);
                response.put("message", "标签不存在");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 添加标签
     * POST /api/theme-tags
     */
    @PostMapping
    public Map<String, Object> add(@RequestBody ThemeTag themeTag) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = themeTagService.save(themeTag);
            
            if (success) {
                response.put("code", 200);
                response.put("message", "添加成功");
                response.put("data", themeTag);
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
     * 更新标签
     * PUT /api/theme-tags
     */
    @PutMapping
    public Map<String, Object> update(@RequestBody ThemeTag themeTag) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = themeTagService.updateById(themeTag);
            
            if (success) {
                response.put("code", 200);
                response.put("message", "更新成功");
                response.put("data", themeTag);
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
     * 删除标签
     * DELETE /api/theme-tags/{id}
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = themeTagService.removeById(id);
            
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
     * 更新标签状态
     * PUT /api/theme-tags/{id}/status
     */
    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            ThemeTag tag = new ThemeTag();
            tag.setId(id);
            tag.setStatus(status);
            
            boolean success = themeTagService.updateById(tag);
            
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
