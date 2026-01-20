package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.FreightTemplate;
import com.mallmember.service.FreightTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 运费模板控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/logistics/templates")
@RequiredArgsConstructor
public class FreightTemplateController {
    
    private final FreightTemplateService freightTemplateService;
    
    /**
     * 分页查询运费模板列表
     */
    @GetMapping
    public Result<Page<FreightTemplate>> getTemplateList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        
        Page<FreightTemplate> page = new Page<>(current, size);
        LambdaQueryWrapper<FreightTemplate> wrapper = new LambdaQueryWrapper<>();
        
        if (name != null && !name.isEmpty()) {
            wrapper.like(FreightTemplate::getName, name);
        }
        if (status != null) {
            wrapper.eq(FreightTemplate::getStatus, status);
        }
        
        wrapper.orderByDesc(FreightTemplate::getSortOrder)
               .orderByDesc(FreightTemplate::getCreateTime);
        
        Page<FreightTemplate> result = freightTemplateService.page(page, wrapper);
        return Result.success(result);
    }
    
    /**
     * 获取运费模板详情
     */
    @GetMapping("/{id}")
    public Result<FreightTemplate> getTemplateById(@PathVariable Long id) {
        FreightTemplate template = freightTemplateService.getById(id);
        if (template != null) {
            return Result.success(template);
        } else {
            return Result.error("运费模板不存在");
        }
    }
    
    /**
     * 新增运费模板
     */
    @PostMapping
    public Result<FreightTemplate> addTemplate(@RequestBody FreightTemplate template) {
        boolean success = freightTemplateService.save(template);
        if (success) {
            return Result.success(template);
        } else {
            return Result.error("新增失败");
        }
    }
    
    /**
     * 更新运费模板
     */
    @PutMapping("/{id}")
    public Result<FreightTemplate> updateTemplate(@PathVariable Long id, @RequestBody FreightTemplate template) {
        template.setId(id);
        boolean success = freightTemplateService.updateById(template);
        if (success) {
            return Result.success(template);
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 删除运费模板
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteTemplate(@PathVariable Long id) {
        boolean success = freightTemplateService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
    
    /**
     * 更新运费模板状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestBody FreightTemplate template) {
        FreightTemplate updateTemplate = new FreightTemplate();
        updateTemplate.setId(id);
        updateTemplate.setStatus(template.getStatus());
        boolean success = freightTemplateService.updateById(updateTemplate);
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }
}
