package com.mallmember.controller;

import com.mallmember.service.SignInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 签到管理Controller
 * 提供签到相关的REST API
 */
@RestController
@RequestMapping("/api/signin")
@CrossOrigin
public class SignInController {
    
    @Autowired
    private SignInService signInService;
    
    /**
     * 用户签到
     * POST /api/signin/{userId}
     */
    @PostMapping("/{userId}")
    public Map<String, Object> signIn(@PathVariable Long userId) {
        try {
            Map<String, Object> result = signInService.signIn(userId);
            return success(result.get("message").toString(), result);
        } catch (Exception e) {
            return error("签到失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询签到状态
     * GET /api/signin/status/{userId}
     */
    @GetMapping("/status/{userId}")
    public Map<String, Object> getStatus(@PathVariable Long userId) {
        try {
            Map<String, Object> status = signInService.getSignInStatus(userId);
            return success("查询成功", status);
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询签到记录
     * GET /api/signin/records/{userId}?page=1&pageSize=10
     */
    @GetMapping("/records/{userId}")
    public Map<String, Object> getRecords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> data = signInService.getSignInRecords(userId, page, pageSize);
            return success("查询成功", data);
        } catch (Exception e) {
            return error("查询失败：" + e.getMessage());
        }
    }
    
    // 工具方法
    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
    
    private Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        return result;
    }
}
