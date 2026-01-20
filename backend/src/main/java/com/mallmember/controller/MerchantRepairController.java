package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.MerchantRepair;
import com.mallmember.service.MerchantRepairService;
import com.mallmember.service.MerchantService;
import com.mallmember.entity.Shop;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@Tag(name = "商户报修接口")
@RestController
@RequestMapping("/api/merchant/repair")
public class MerchantRepairController {
    
    @Autowired
    private MerchantRepairService repairService;
    
    @Autowired
    private MerchantService merchantService;
    
    @Operation(summary = "提交报修")
    @PostMapping("/submit")
    public Result<Long> submitRepair(@RequestBody MerchantRepair repair) {
        try {
            Long userId = UserContext.getUserId();
            
            if (!merchantService.isMerchantUser(userId)) {
                return Result.error("您不是商户用户");
            }
            
            Shop shop = merchantService.getMerchantShop(userId);
            
            repair.setMerchantId(userId);
            repair.setShopId(shop.getId());
            repair.setShopName(shop.getShopName());
            
            Long id = repairService.submitRepair(repair);
            return Result.success(id);
            
        } catch (Exception e) {
            log.error("提交报修失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "获取报修详情")
    @GetMapping("/{id}")
    public Result<MerchantRepair> getRepair(@PathVariable Long id) {
        try {
            MerchantRepair repair = repairService.getRepairById(id);
            return Result.success(repair);
        } catch (Exception e) {
            log.error("获取报修详情失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "获取我的报修列表")
    @GetMapping("/my-list")
    public Result<Map<String, Object>> getMyRepairs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Long userId = UserContext.getUserId();
            Map<String, Object> result = repairService.getMerchantRepairs(userId, page, size);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取报修列表失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "获取所有报修列表（管理员）")
    @GetMapping("/admin/list")
    public Result<Map<String, Object>> getAllRepairs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        try {
            Map<String, Object> result = repairService.getAllRepairs(page, size, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取报修列表失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "处理报修（管理员）")
    @PostMapping("/admin/handle")
    public Result<Void> handleRepair(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer status = Integer.valueOf(params.get("status").toString());
            String replyContent = (String) params.get("replyContent");
            
            Long handlerId = UserContext.getUserId();
            String handlerName = "管理员"; // 可以从用户信息中获取
            
            repairService.handleRepair(id, status, replyContent, handlerId, handlerName);
            return Result.success();
        } catch (Exception e) {
            log.error("处理报修失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "删除报修记录（管理员）")
    @DeleteMapping("/{id}")
    public Result<Void> deleteRepair(@PathVariable Long id) {
        try {
            repairService.deleteRepair(id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除报修失败", e);
            return Result.error(e.getMessage());
        }
    }
}
