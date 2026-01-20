package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.NavigationDTO;
import com.mallmember.dto.SortDTO;
import com.mallmember.entity.Navigation;
import com.mallmember.service.NavigationService;
import com.mallmember.service.INavigationEnhancedService;
import com.mallmember.vo.IconVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 导航管理控制器
 * 包含基础CRUD和增强功能（树形结构、批量排序、点击统计）
 */
@Tag(name = "导航管理", description = "导航管理和统计分析API")
@RestController
@RequestMapping("/api/navigation")
@CrossOrigin
@RequiredArgsConstructor
public class NavigationController {
    
    private final NavigationService navigationService;
    
    @Autowired(required = false)
    private INavigationEnhancedService navigationEnhancedService;
    
    /**
     * 获取导航列表
     */
    @GetMapping("/list")
    public Result<List<Navigation>> getNavigationList() {
        List<Navigation> list = navigationService.getNavigationList();
        return Result.success(list);
    }
    
    /**
     * 创建导航
     */
    @PostMapping("")
    public Result<Long> createNavigation(@RequestBody @Valid NavigationDTO dto) {
        Long id = navigationService.createNavigation(dto);
        return Result.success(id);
    }
    
    /**
     * 更新导航
     */
    @PutMapping("/{id}")
    public Result<String> updateNavigation(
            @PathVariable Long id,
            @RequestBody @Valid NavigationDTO dto
    ) {
        navigationService.updateNavigation(id, dto);
        return Result.success("更新成功");
    }
    
    /**
     * 删除导航
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteNavigation(@PathVariable Long id) {
        navigationService.deleteNavigation(id);
        return Result.success("删除成功");
    }
    
    /**
     * 上传图标
     */
    @PostMapping("/upload-icon")
    public Result<IconVO> uploadIcon(@RequestParam("file") MultipartFile file) {
        IconVO vo = navigationService.uploadIcon(file);
        return Result.success(vo);
    }
    
    /**
     * 保存排序
     */
    @PutMapping("/sort")
    public Result<String> saveSort(@RequestBody List<SortDTO> sortData) {
        navigationService.saveSort(sortData);
        return Result.success("排序保存成功");
    }
    
    /**
     * 切换状态
     */
    @PutMapping("/{id}/status")
    public Result<String> toggleStatus(
            @PathVariable Long id,
            @RequestParam Integer status
    ) {
        navigationService.toggleStatus(id, status);
        return Result.success("状态更新成功");
    }
    
    /**
     * 获取导航详情
     */
    @GetMapping("/{id}")
    public Result<Navigation> getDetail(@PathVariable Long id) {
        Navigation navigation = navigationService.getById(id);
        return Result.success(navigation);
    }
    
    // ========== 增强功能（从NavigationEnhancedController合并） ==========
    
    /**
     * 获取导航树形结构
     */
    @Operation(summary = "获取导航树形结构")
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> getNavigationTree(
            @Parameter(description = "是否只返回启用的导航")
            @RequestParam(defaultValue = "false") Boolean activeOnly
    ) {
        if (navigationEnhancedService != null) {
            List<Map<String, Object>> tree = navigationEnhancedService.getNavigationTree(activeOnly);
            return Result.success(tree);
        }
        return Result.error("增强服务未启用");
    }
    
    /**
     * 批量更新导航排序
     */
    @Operation(summary = "批量更新导航排序")
    @PostMapping("/batch-sort")
    public Result<String> batchUpdateSort(@RequestBody List<Map<String, Object>> items) {
        if (navigationEnhancedService != null) {
            try {
                navigationEnhancedService.batchUpdateSort(items);
                return Result.success("排序更新成功");
            } catch (Exception e) {
                return Result.error("排序更新失败：" + e.getMessage());
            }
        }
        return Result.error("增强服务未启用");
    }
    
    /**
     * 获取导航点击统计
     */
    @Operation(summary = "获取导航点击统计")
    @GetMapping("/statistics")
    public Result<List<Map<String, Object>>> getClickStatistics(
            @Parameter(description = "开始日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "导航ID筛选")
            @RequestParam(required = false) Long navigationId
    ) {
        if (navigationEnhancedService != null) {
            if (startDate == null) {
                startDate = LocalDate.now().minusDays(30);
            }
            if (endDate == null) {
                endDate = LocalDate.now();
            }
            
            List<Map<String, Object>> statistics = navigationEnhancedService.getClickStatistics(startDate, endDate, navigationId);
            return Result.success(statistics);
        }
        return Result.error("增强服务未启用");
    }
    
    /**
     * 记录导航点击
     */
    @Operation(summary = "记录导航点击")
    @PostMapping("/click")
    public Result<String> recordClick(@RequestBody Map<String, Object> params) {
        if (navigationEnhancedService != null) {
            try {
                Long navigationId = Long.parseLong(params.get("navigationId").toString());
                Long userId = params.containsKey("userId") ? Long.parseLong(params.get("userId").toString()) : null;
                String ipAddress = params.containsKey("ipAddress") ? params.get("ipAddress").toString() : null;
                
                navigationEnhancedService.recordClick(navigationId, userId, ipAddress);
                return Result.success("点击记录成功");
            } catch (Exception e) {
                return Result.error("记录失败：" + e.getMessage());
            }
        }
        return Result.error("增强服务未启用");
    }
    
    /**
     * 获取热门导航Top N
     */
    @Operation(summary = "获取热门导航")
    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> getHotNavigations(
            @Parameter(description = "返回数量")
            @RequestParam(defaultValue = "10") Integer limit,
            @Parameter(description = "统计天数")
            @RequestParam(defaultValue = "7") Integer days
    ) {
        if (navigationEnhancedService != null) {
            List<Map<String, Object>> hotList = navigationEnhancedService.getHotNavigations(limit, days);
            return Result.success(hotList);
        }
        return Result.error("增强服务未启用");
    }
}
