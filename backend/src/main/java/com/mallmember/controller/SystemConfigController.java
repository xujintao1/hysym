package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.common.Result;
import com.mallmember.entity.SystemConfig;
import com.mallmember.mapper.SystemConfigMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统配置控制器
 */
@Slf4j
@Tag(name = "系统配置", description = "系统配置相关API")
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigMapper systemConfigMapper;

    // ==================== 小程序端API ====================

    @Operation(summary = "获取客服配置（小程序）")
    @GetMapping("/customer-service")
    public Result<Map<String, String>> getCustomerServiceConfig() {
        return Result.success(getConfigByGroup("CUSTOMER_SERVICE"));
    }

    @Operation(summary = "获取积分规则配置（小程序）")
    @GetMapping("/points-rule")
    public Result<Map<String, String>> getPointsRuleConfig() {
        return Result.success(getConfigByGroup("POINTS"));
    }

    @Operation(summary = "获取FAQ列表（小程序）")
    @GetMapping("/faq")
    public Result<List<Map<String, String>>> getFaqList() {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigGroup, "FAQ")
               .orderByAsc(SystemConfig::getSortOrder);
        List<SystemConfig> configs = systemConfigMapper.selectList(wrapper);
        
        List<Map<String, String>> faqs = configs.stream().map(c -> {
            Map<String, String> faq = new HashMap<>();
            faq.put("question", c.getConfigKey());
            faq.put("answer", c.getConfigValue());
            return faq;
        }).collect(Collectors.toList());
        
        return Result.success(faqs);
    }

    // ==================== 管理端API ====================

    @Operation(summary = "获取配置列表（管理端）")
    @GetMapping("/list")
    public Result<List<SystemConfig>> getConfigList(
            @RequestParam(required = false) String configGroup) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        if (configGroup != null && !configGroup.isEmpty()) {
            wrapper.eq(SystemConfig::getConfigGroup, configGroup);
        }
        wrapper.orderByAsc(SystemConfig::getConfigGroup)
               .orderByAsc(SystemConfig::getSortOrder);
        return Result.success(systemConfigMapper.selectList(wrapper));
    }

    @Operation(summary = "保存配置（管理端）")
    @PostMapping
    public Result<SystemConfig> saveConfig(@RequestBody SystemConfig config) {
        config.setCreateTime(LocalDateTime.now());
        config.setUpdateTime(LocalDateTime.now());
        systemConfigMapper.insert(config);
        return Result.success(config);
    }

    @Operation(summary = "更新配置（管理端）")
    @PutMapping("/{id}")
    public Result<String> updateConfig(@PathVariable Long id, @RequestBody SystemConfig config) {
        SystemConfig existing = systemConfigMapper.selectById(id);
        if (existing == null) {
            return Result.error("配置不存在");
        }
        config.setId(id);
        config.setUpdateTime(LocalDateTime.now());
        systemConfigMapper.updateById(config);
        return Result.success("更新成功");
    }

    @Operation(summary = "删除配置（管理端）")
    @DeleteMapping("/{id}")
    public Result<String> deleteConfig(@PathVariable Long id) {
        systemConfigMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Operation(summary = "批量保存配置（管理端）")
    @PostMapping("/batch")
    public Result<String> batchSaveConfig(@RequestBody List<SystemConfig> configs) {
        for (SystemConfig config : configs) {
            // 检查是否存在
            LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SystemConfig::getConfigGroup, config.getConfigGroup())
                   .eq(SystemConfig::getConfigKey, config.getConfigKey());
            SystemConfig existing = systemConfigMapper.selectOne(wrapper);
            
            if (existing != null) {
                config.setId(existing.getId());
                config.setUpdateTime(LocalDateTime.now());
                systemConfigMapper.updateById(config);
            } else {
                config.setCreateTime(LocalDateTime.now());
                config.setUpdateTime(LocalDateTime.now());
                systemConfigMapper.insert(config);
            }
        }
        return Result.success("保存成功");
    }

    // 辅助方法
    private Map<String, String> getConfigByGroup(String group) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigGroup, group);
        List<SystemConfig> configs = systemConfigMapper.selectList(wrapper);
        
        Map<String, String> result = new HashMap<>();
        for (SystemConfig config : configs) {
            result.put(config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }
}
