package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.WxLoginDTO;
import com.mallmember.service.IWxAuthService;
import com.mallmember.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 微信认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/wx")
public class WxAuthController {

    @Autowired
    private IWxAuthService wxAuthService;

    /**
     * 微信小程序登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody WxLoginDTO loginDTO) {
        log.info("微信登录请求: code={}", loginDTO.getCode());
        try {
            LoginVO loginVO = wxAuthService.login(loginDTO);
            return Result.success(loginVO);
        } catch (Exception e) {
            log.error("登录失败", e);
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh-token")
    public Result<String> refreshToken(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "");
            String newToken = wxAuthService.refreshToken(token);
            return Result.success(newToken);
        } catch (Exception e) {
            log.error("刷新Token失败", e);
            return Result.error("刷新Token失败: " + e.getMessage());
        }
    }

    /**
     * 检查Token是否有效
     */
    @GetMapping("/check-token")
    public Result<Boolean> checkToken(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "");
            // 这里可以添加Token验证逻辑
            return Result.success(true);
        } catch (Exception e) {
            return Result.success(false);
        }
    }
}
