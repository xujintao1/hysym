package com.mallmember.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mallmember.common.Result;
import com.mallmember.entity.RentalInfo;
import com.mallmember.service.RentalInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 招租信息管理控制器（后台管理）
 */
@Tag(name = "招租信息管理", description = "后台招租管理接口")
@RestController
@RequestMapping("/api/admin/rental")
@RequiredArgsConstructor
public class AdminRentalController {
    
    private final RentalInfoService rentalInfoService;
    
    @Operation(summary = "招租列表")
    @GetMapping
    public Result<IPage<RentalInfo>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String rentalType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        IPage<RentalInfo> result = rentalInfoService.getAdminPage(status, rentalType, keyword, page, size);
        return Result.success(result);
    }
    
    @Operation(summary = "招租统计")
    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> statistics() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        // 总数
        long total = rentalInfoService.count();
        // 已上架
        long online = rentalInfoService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RentalInfo>()
                .eq(RentalInfo::getStatus, 1));
        // 已下架
        long offline = rentalInfoService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RentalInfo>()
                .eq(RentalInfo::getStatus, 0));
        // 总浏览量
        java.util.List<RentalInfo> allRentals = rentalInfoService.list();
        long views = allRentals.stream().mapToLong(r -> r.getViewCount() != null ? r.getViewCount() : 0).sum();
        
        stats.put("total", total);
        stats.put("online", online);
        stats.put("offline", offline);
        stats.put("views", views);
        return Result.success(stats);
    }
    
    @Operation(summary = "招租详情")
    @GetMapping("/{id}")
    public Result<RentalInfo> detail(@PathVariable Long id) {
        RentalInfo rental = rentalInfoService.getById(id);
        return Result.success(rental);
    }
    
    @Operation(summary = "发布招租")
    @PostMapping
    public Result<RentalInfo> create(@RequestBody RentalInfo rental) {
        // TODO: 从登录信息获取发布人ID
        Long publisherId = 1L;
        
        RentalInfo result = rentalInfoService.publish(rental, publisherId);
        return Result.success(result);
    }
    
    @Operation(summary = "更新招租")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody RentalInfo rental) {
        rental.setId(id);
        boolean result = rentalInfoService.updateRental(rental);
        return result ? Result.success() : Result.error("更新失败");
    }
    
    @Operation(summary = "上下架")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = rentalInfoService.updateStatus(id, status);
        return result ? Result.success() : Result.error("操作失败");
    }
    
    @Operation(summary = "删除招租")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean result = rentalInfoService.removeById(id);
        return result ? Result.success() : Result.error("删除失败");
    }
}
