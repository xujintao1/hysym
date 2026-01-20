package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.NavigationItem;
import com.mallmember.service.INavigationItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 小程序导航项管理控制器
 * 用于管理小程序首页的15个导航图标入口
 */
@Tag(name = "小程序导航管理", description = "管理小程序首页导航图标API")
@RestController
@RequestMapping("/api/navigation/items")
@CrossOrigin
@RequiredArgsConstructor
public class NavigationItemController {
    
    private final INavigationItemService navigationItemService;
    
    /**
     * 获取导航项列表（分页）
     */
    @Operation(summary = "获取导航项列表")
    @GetMapping
    public Result<Page<NavigationItem>> getNavigationItems(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        
        Page<NavigationItem> page = new Page<>(current, size);
        LambdaQueryWrapper<NavigationItem> wrapper = new LambdaQueryWrapper<>();
        
        if (name != null && !name.isEmpty()) {
            wrapper.like(NavigationItem::getName, name);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(NavigationItem::getType, type);
        }
        if (status != null) {
            wrapper.eq(NavigationItem::getStatus, status);
        }
        
        wrapper.orderByAsc(NavigationItem::getSortOrder);
        
        Page<NavigationItem> result = navigationItemService.page(page, wrapper);
        return Result.success(result);
    }
    
    /**
     * 获取所有启用的导航项（不分页，用于小程序）
     */
    @Operation(summary = "获取所有启用的导航项")
    @GetMapping("/active")
    public Result<List<NavigationItem>> getActiveNavigationItems() {
        LambdaQueryWrapper<NavigationItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NavigationItem::getStatus, 1)
               .orderByAsc(NavigationItem::getSortOrder)
               .last("LIMIT 15");  // 最多返回15个
        
        List<NavigationItem> list = navigationItemService.list(wrapper);
        return Result.success(list);
    }
    
    /**
     * 根据ID获取导航项详情
     */
    @Operation(summary = "获取导航项详情")
    @GetMapping("/{id}")
    public Result<NavigationItem> getNavigationItem(@PathVariable Long id) {
        NavigationItem item = navigationItemService.getById(id);
        if (item == null) {
            return Result.error("导航项不存在");
        }
        return Result.success(item);
    }
    
    /**
     * 新增导航项
     */
    @Operation(summary = "新增导航项")
    @PostMapping
    public Result<NavigationItem> createNavigationItem(@RequestBody NavigationItem item) {
        // 检查是否已达上限
        long count = navigationItemService.count();
        if (count >= 15) {
            return Result.error("导航项已达上限（15个）");
        }
        
        // 如果没有指定排序，自动设置为最大值+1
        if (item.getSortOrder() == null) {
            LambdaQueryWrapper<NavigationItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(NavigationItem::getSortOrder).last("LIMIT 1");
            NavigationItem lastItem = navigationItemService.getOne(wrapper);
            item.setSortOrder(lastItem != null ? lastItem.getSortOrder() + 1 : 1);
        }
        
        // 默认状态为启用
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
        
        boolean success = navigationItemService.save(item);
        if (success) {
            return Result.success(item);
        } else {
            return Result.error("新增失败");
        }
    }
    
    /**
     * 更新导航项
     */
    @Operation(summary = "更新导航项")
    @PutMapping("/{id}")
    public Result<String> updateNavigationItem(
            @PathVariable Long id,
            @RequestBody NavigationItem item) {
        
        NavigationItem existingItem = navigationItemService.getById(id);
        if (existingItem == null) {
            return Result.error("导航项不存在");
        }
        
        item.setId(id);
        boolean success = navigationItemService.updateById(item);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 删除导航项
     */
    @Operation(summary = "删除导航项")
    @DeleteMapping("/{id}")
    public Result<String> deleteNavigationItem(@PathVariable Long id) {
        boolean success = navigationItemService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
    
    /**
     * 批量更新排序
     */
    @Operation(summary = "批量更新排序")
    @PutMapping("/sort")
    public Result<String> batchUpdateSort(@RequestBody List<Map<String, Object>> items) {
        try {
            for (Map<String, Object> item : items) {
                Long id = Long.parseLong(item.get("id").toString());
                Integer sortOrder = Integer.parseInt(item.get("sortOrder").toString());
                
                NavigationItem navItem = new NavigationItem();
                navItem.setId(id);
                navItem.setSortOrder(sortOrder);
                navigationItemService.updateById(navItem);
            }
            return Result.success("排序更新成功");
        } catch (Exception e) {
            return Result.error("排序更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 切换状态
     */
    @Operation(summary = "切换导航项状态")
    @PutMapping("/{id}/status")
    public Result<String> toggleStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        
        NavigationItem item = navigationItemService.getById(id);
        if (item == null) {
            return Result.error("导航项不存在");
        }
        
        item.setStatus(status);
        boolean success = navigationItemService.updateById(item);
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }
    
    /**
     * 获取导航统计信息
     */
    @Operation(summary = "获取导航统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        long totalCount = navigationItemService.count();
        
        LambdaQueryWrapper<NavigationItem> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(NavigationItem::getStatus, 1);
        long activeCount = navigationItemService.count(activeWrapper);
        
        LambdaQueryWrapper<NavigationItem> inactiveWrapper = new LambdaQueryWrapper<>();
        inactiveWrapper.eq(NavigationItem::getStatus, 0);
        long inactiveCount = navigationItemService.count(inactiveWrapper);
        
        Map<String, Object> stats = Map.of(
            "total", totalCount,
            "active", activeCount,
            "inactive", inactiveCount,
            "maxAllowed", 15,
            "remaining", Math.max(0, 15 - totalCount)
        );
        
        return Result.success(stats);
    }
}
