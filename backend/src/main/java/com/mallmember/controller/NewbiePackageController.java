package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.NewbiePackage;
import com.mallmember.service.NewbiePackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 新人福利礼包控制器
 */
@RestController
@RequestMapping("/api/newbie-package")
@CrossOrigin
public class NewbiePackageController {
    
    @Autowired
    private NewbiePackageService newbiePackageService;
    
    /**
     * 分页查询礼包列表
     */
    @GetMapping("/list")
    public Result<Page<NewbiePackage>> getList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        
        Page<NewbiePackage> page = newbiePackageService.getPackagePage(current, size, status);
        return Result.success(page);
    }
    
    /**
     * 获取启用的礼包列表
     */
    @GetMapping("/active")
    public Result<List<NewbiePackage>> getActive() {
        List<NewbiePackage> list = newbiePackageService.getActivePackages();
        return Result.success(list);
    }
    
    /**
     * 根据ID获取礼包详情
     */
    @GetMapping("/{id}")
    public Result<NewbiePackage> getById(@PathVariable Long id) {
        NewbiePackage pkg = newbiePackageService.getById(id);
        return pkg != null ? Result.success(pkg) : Result.error("礼包不存在");
    }
    
    /**
     * 创建礼包
     */
    @PostMapping
    public Result<String> create(@RequestBody NewbiePackage newbiePackage) {
        boolean success = newbiePackageService.save(newbiePackage);
        return success ? Result.success("创建成功") : Result.error("创建失败");
    }
    
    /**
     * 更新礼包
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody NewbiePackage newbiePackage) {
        newbiePackage.setId(id);
        boolean success = newbiePackageService.updateById(newbiePackage);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除礼包
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = newbiePackageService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 更新礼包状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = newbiePackageService.updateStatus(id, status);
        return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
    }

    /**
     * 获取新人福利统计数据
     */
    @GetMapping("/stats")
    public Result<java.util.Map<String, Object>> getStats() {
        java.util.List<NewbiePackage> allPackages = newbiePackageService.list();
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", allPackages.size());
        stats.put("active", allPackages.stream().filter(p -> p.getStatus() != null && p.getStatus() == 1).count());
        stats.put("received", allPackages.stream().mapToLong(p -> p.getReceiveCount() != null ? p.getReceiveCount() : 0).sum());
        stats.put("used", allPackages.stream().mapToLong(p -> p.getUseCount() != null ? p.getUseCount() : 0).sum());
        
        return Result.success(stats);
    }
}
