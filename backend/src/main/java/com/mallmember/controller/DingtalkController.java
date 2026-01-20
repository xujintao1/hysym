package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.DingtalkLoginDTO;
import com.mallmember.service.DingtalkService;
import com.mallmember.vo.DingtalkLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 钉钉小程序认证控制器
 */
@Tag(name = "钉钉认证", description = "钉钉小程序免登和认证相关接口")
@RestController
@RequestMapping("/api/dingtalk")
@RequiredArgsConstructor
@Slf4j
public class DingtalkController {

    private final DingtalkService dingtalkService;

    /**
     * 钉钉免登登录
     */
    @Operation(summary = "钉钉免登登录")
    @PostMapping("/login")
    public Result<DingtalkLoginVO> login(@RequestBody DingtalkLoginDTO dto) {
        log.info("钉钉免登登录: authCode={}", dto.getAuthCode());
        try {
            DingtalkLoginVO result = dingtalkService.login(dto.getAuthCode());
            return Result.success(result);
        } catch (Exception e) {
            log.error("钉钉登录失败", e);
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 检查登录状态
     */
    @Operation(summary = "检查登录状态")
    @GetMapping("/check-login")
    public Result<Map<String, Object>> checkLogin() {
        Map<String, Object> result = new HashMap<>();
        result.put("valid", true);
        return Result.success(result);
    }

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/user-info")
    public Result<Map<String, Object>> getUserInfo() {
        try {
            Map<String, Object> userInfo = dingtalkService.getCurrentUserInfo();
            return Result.success(userInfo);
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return Result.error("获取用户信息失败");
        }
    }

    /**
     * 刷新Token
     */
    @Operation(summary = "刷新Token")
    @PostMapping("/refresh-token")
    public Result<Map<String, Object>> refreshToken() {
        try {
            String newToken = dingtalkService.refreshToken();
            Map<String, Object> result = new HashMap<>();
            result.put("token", newToken);
            return Result.success(result);
        } catch (Exception e) {
            log.error("刷新Token失败", e);
            return Result.error("刷新Token失败");
        }
    }

    /**
     * 获取JS-API签名
     */
    @Operation(summary = "获取JS-API签名")
    @GetMapping("/jsapi-signature")
    public Result<Map<String, String>> getJsApiSignature(@RequestParam String url) {
        try {
            Map<String, String> signature = dingtalkService.getJsApiSignature(url);
            return Result.success(signature);
        } catch (Exception e) {
            log.error("获取JS-API签名失败", e);
            return Result.error("获取签名失败");
        }
    }

    /**
     * 发送钉钉消息通知
     */
    @Operation(summary = "发送钉钉消息")
    @PostMapping("/send-message")
    public Result<Void> sendMessage(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            String title = (String) params.get("title");
            String content = (String) params.get("content");
            
            dingtalkService.sendWorkNotice(userId, title, content);
            return Result.success();
        } catch (Exception e) {
            log.error("发送消息失败", e);
            return Result.error("发送消息失败");
        }
    }
}
