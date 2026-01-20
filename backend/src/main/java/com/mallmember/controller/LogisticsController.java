package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.entity.LogisticsCompany;
import com.mallmember.entity.OrderLogistics;
import com.mallmember.service.LogisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 物流管理控制器
 */
@RestController
@RequestMapping("/api/logistics")
@RequiredArgsConstructor
public class LogisticsController {
    
    private final LogisticsService logisticsService;
    
    /**
     * 获取物流公司列表（分页）
     */
    @GetMapping("/list")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<LogisticsCompany>> getLogisticsList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        
        List<LogisticsCompany> allCompanies = logisticsService.getLogisticsCompanies();
        
        // 过滤名称
        if (name != null && !name.isEmpty() && !"undefined".equals(name)) {
            allCompanies = allCompanies.stream()
                .filter(c -> c.getName() != null && c.getName().contains(name))
                .collect(java.util.stream.Collectors.toList());
        }
        
        // 手动分页
        int start = (current - 1) * size;
        int end = Math.min(start + size, allCompanies.size());
        List<LogisticsCompany> pageData = start < allCompanies.size() ? 
            allCompanies.subList(start, end) : new java.util.ArrayList<>();
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<LogisticsCompany> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size, allCompanies.size());
        page.setRecords(pageData);
        
        return Result.success(page);
    }

    /**
     * 获取物流公司列表
     */
    @GetMapping("/companies")
    public Result<List<LogisticsCompany>> getLogisticsCompanies() {
        List<LogisticsCompany> companies = logisticsService.getLogisticsCompanies();
        return Result.success(companies);
    }
    
    /**
     * 查询物流信息
     */
    @GetMapping("/track/{orderNo}")
    public Result<OrderLogistics> trackLogistics(@PathVariable String orderNo) {
        OrderLogistics logistics = logisticsService.getLogisticsByOrderNo(orderNo);
        return Result.success(logistics);
    }
    
    /**
     * 新增物流公司
     */
    @PostMapping
    public Result<Void> addLogistics(@RequestBody LogisticsCompany company) {
        boolean success = logisticsService.saveLogisticsCompany(company);
        return success ? Result.success() : Result.error("新增失败");
    }
    
    /**
     * 更新物流公司
     */
    @PutMapping("/{id}")
    public Result<Void> updateLogistics(@PathVariable Long id, @RequestBody LogisticsCompany company) {
        company.setId(id);
        boolean success = logisticsService.updateLogisticsCompany(company);
        return success ? Result.success() : Result.error("更新失败");
    }
    
    /**
     * 删除物流公司
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteLogistics(@PathVariable Long id) {
        boolean success = logisticsService.deleteLogisticsCompany(id);
        return success ? Result.success() : Result.error("删除失败");
    }
    
    /**
     * 更新物流公司状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        boolean success = logisticsService.updateLogisticsStatus(id, status);
        return success ? Result.success() : Result.error("状态更新失败");
    }
}
