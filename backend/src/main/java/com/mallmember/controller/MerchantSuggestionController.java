package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.MerchantSuggestion;
import com.mallmember.service.MerchantSuggestionService;
import com.mallmember.service.MerchantService;
import com.mallmember.entity.Shop;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@Tag(name = "商户建议接口")
@RestController
@RequestMapping("/api/merchant/suggestion")
public class MerchantSuggestionController {
    
    @Autowired
    private MerchantSuggestionService suggestionService;
    
    @Autowired
    private MerchantService merchantService;
    
    @Operation(summary = "提交建议")
    @PostMapping("/submit")
    public Result<Long> submitSuggestion(@RequestBody MerchantSuggestion suggestion) {
        try {
            Long userId = UserContext.getUserId();
            
            if (!merchantService.isMerchantUser(userId)) {
                return Result.error("您不是商户用户");
            }
            
            Shop shop = merchantService.getMerchantShop(userId);
            
            suggestion.setMerchantId(userId);
            if (shop != null) {
                suggestion.setShopId(shop.getId());
                suggestion.setShopName(shop.getShopName());
            }
            
            Long id = suggestionService.submitSuggestion(suggestion);
            return Result.success(id);
            
        } catch (Exception e) {
            log.error("提交建议失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "获取建议详情")
    @GetMapping("/{id}")
    public Result<MerchantSuggestion> getSuggestion(@PathVariable Long id) {
        try {
            MerchantSuggestion suggestion = suggestionService.getSuggestionById(id);
            return Result.success(suggestion);
        } catch (Exception e) {
            log.error("获取建议详情失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "获取我的建议列表")
    @GetMapping("/my-list")
    public Result<Map<String, Object>> getMySuggestions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Long userId = UserContext.getUserId();
            Map<String, Object> result = suggestionService.getMerchantSuggestions(userId, page, size);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取建议列表失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "获取所有建议列表（管理员）")
    @GetMapping("/admin/list")
    public Result<Map<String, Object>> getAllSuggestions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        try {
            Map<String, Object> result = suggestionService.getAllSuggestions(page, size, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取建议列表失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "处理建议（管理员）")
    @PostMapping("/admin/handle")
    public Result<Void> handleSuggestion(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer status = Integer.valueOf(params.get("status").toString());
            String replyContent = (String) params.get("replyContent");
            
            Long handlerId = UserContext.getUserId();
            String handlerName = "管理员";
            
            suggestionService.handleSuggestion(id, status, replyContent, handlerId, handlerName);
            return Result.success();
        } catch (Exception e) {
            log.error("处理建议失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    @Operation(summary = "删除建议记录（管理员）")
    @DeleteMapping("/{id}")
    public Result<Void> deleteSuggestion(@PathVariable Long id) {
        try {
            suggestionService.deleteSuggestion(id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除建议失败", e);
            return Result.error(e.getMessage());
        }
    }
}
