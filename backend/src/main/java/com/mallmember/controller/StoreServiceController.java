package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.StoreService;
import com.mallmember.service.StoreServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 门店服务控制器
 */
@RestController
@RequestMapping("/api/store-service")
@CrossOrigin
public class StoreServiceController {
    
    @Autowired
    private StoreServiceService storeServiceService;
    
    /**
     * 分页查询服务列表
     */
    @GetMapping("/list")
    public Result<Page<StoreService>> getList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        
        Page<StoreService> page = storeServiceService.getServicePage(current, size, status);
        return Result.success(page);
    }
    
    /**
     * 获取启用的服务列表
     */
    @GetMapping("/active")
    public Result<List<StoreService>> getActive() {
        List<StoreService> list = storeServiceService.getActiveServices();
        return Result.success(list);
    }
    
    /**
     * 根据ID获取服务详情
     */
    @GetMapping("/{id}")
    public Result<StoreService> getById(@PathVariable Long id) {
        StoreService service = storeServiceService.getById(id);
        return service != null ? Result.success(service) : Result.error("服务不存在");
    }
    
    /**
     * 创建服务
     */
    @PostMapping
    public Result<String> create(@RequestBody StoreService storeService) {
        boolean success = storeServiceService.save(storeService);
        return success ? Result.success("创建成功") : Result.error("创建失败");
    }
    
    /**
     * 更新服务
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody StoreService storeService) {
        storeService.setId(id);
        boolean success = storeServiceService.updateById(storeService);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除服务
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = storeServiceService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 更新服务状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = storeServiceService.updateStatus(id, status);
        return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
    }
    
    /**
     * 批量更新排序
     */
    @PostMapping("/sort")
    public Result<String> updateSort(@RequestBody List<StoreService> services) {
        boolean success = storeServiceService.updateSortBatch(services);
        return success ? Result.success("排序更新成功") : Result.error("排序更新失败");
    }
    
    /**
     * 记录点击
     */
    @PutMapping("/{id}/click")
    public Result<String> incrementClick(@PathVariable Long id) {
        boolean success = storeServiceService.incrementClickCount(id);
        return success ? Result.success("记录成功") : Result.error("记录失败");
    }
}
