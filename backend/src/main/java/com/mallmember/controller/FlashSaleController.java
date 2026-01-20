package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.FlashSale;
import com.mallmember.service.FlashSaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 限时特价控制器
 */
@RestController
@RequestMapping("/api/flash-sale")
@CrossOrigin
public class FlashSaleController {
    
    @Autowired
    private FlashSaleService flashSaleService;
    
    /**
     * 分页查询特价列表
     */
    @GetMapping("/list")
    public Result<Page<FlashSale>> getList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        
        Page<FlashSale> page = flashSaleService.getFlashSalePage(current, size, status);
        return Result.success(page);
    }
    
    /**
     * 获取进行中的特价商品
     */
    @GetMapping("/active")
    public Result<List<FlashSale>> getActive() {
        List<FlashSale> list = flashSaleService.getActiveFlashSales();
        return Result.success(list);
    }
    
    /**
     * 根据ID获取特价详情
     */
    @GetMapping("/{id}")
    public Result<FlashSale> getById(@PathVariable Long id) {
        FlashSale flashSale = flashSaleService.getById(id);
        return flashSale != null ? Result.success(flashSale) : Result.error("特价不存在");
    }
    
    /**
     * 创建特价
     */
    @PostMapping
    public Result<String> create(@RequestBody FlashSale flashSale) {
        boolean success = flashSaleService.save(flashSale);
        return success ? Result.success("创建成功") : Result.error("创建失败");
    }
    
    /**
     * 更新特价
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody FlashSale flashSale) {
        flashSale.setId(id);
        boolean success = flashSaleService.updateById(flashSale);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 删除特价
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = flashSaleService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 更新特价状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = flashSaleService.updateStatus(id, status);
        return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
    }
    
    /**
     * 检查库存
     */
    @GetMapping("/{id}/check-stock")
    public Result<Boolean> checkStock(@PathVariable Long id, @RequestParam Integer quantity) {
        boolean available = flashSaleService.checkStock(id, quantity);
        return Result.success(available);
    }
}
