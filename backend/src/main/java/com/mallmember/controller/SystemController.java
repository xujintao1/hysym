package com.mallmember.controller;

import com.mallmember.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Tag(name = "系统管理", description = "系统配置和管理相关API")
@RestController
@RequestMapping("/api/system")
public class SystemController {

    @Operation(summary = "获取系统配置")
    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("siteName", "商贸城会员系统");
        config.put("siteLogo", "/logo.png");
        config.put("copyright", "© 2025 商贸城会员系统");
        config.put("version", "1.0.0");
        
        return Result.success(config);
    }

    @Operation(summary = "获取系统配置列表")
    @GetMapping("/config/list")
    public Result<List<Map<String, Object>>> getConfigList() {
        List<Map<String, Object>> configs = new ArrayList<>();
        
        Map<String, Object> config1 = new HashMap<>();
        config1.put("id", 1);
        config1.put("key", "site_name");
        config1.put("value", "商贸城会员系统");
        config1.put("description", "网站名称");
        configs.add(config1);
        
        Map<String, Object> config2 = new HashMap<>();
        config2.put("id", 2);
        config2.put("key", "site_logo");
        config2.put("value", "/logo.png");
        config2.put("description", "网站Logo");
        configs.add(config2);
        
        return Result.success(configs);
    }

    @Operation(summary = "获取系统信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("version", "1.0.0");
        info.put("javaVersion", System.getProperty("java.version"));
        info.put("osName", System.getProperty("os.name"));
        info.put("osArch", System.getProperty("os.arch"));
        
        return Result.success(info);
    }

    @Operation(summary = "获取备份列表")
    @GetMapping("/backup/list")
    public Result<Map<String, Object>> getBackupList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", new ArrayList<>());
        result.put("total", 0);
        result.put("current", current);
        result.put("size", size);
        
        return Result.success(result);
    }

    @Operation(summary = "清理缓存")
    @PostMapping("/cache/clear")
    public Result<String> clearCache() {
        return Result.success("缓存清理成功");
    }
}
