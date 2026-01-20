package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.dto.PhoneLoginDTO;
import com.mallmember.dto.SendSmsCodeDTO;
import com.mallmember.dto.WxLoginDTO;
import com.mallmember.service.IPhoneAuthService;
import com.mallmember.service.ISmsService;
import com.mallmember.service.IWxAuthService;
import com.mallmember.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器 - 统一登录接口
 */
@Slf4j
@Tag(name = "用户认证", description = "登录、注册相关接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private IWxAuthService wxAuthService;

    @Autowired
    private IPhoneAuthService phoneAuthService;

    @Autowired
    private ISmsService smsService;

    /**
     * 微信小程序登录
     */
    @Operation(summary = "微信小程序登录", description = "使用微信code进行登录")
    @PostMapping("/wechat/login")
    public Result<LoginVO> wechatLogin(@RequestBody @Valid WxLoginDTO loginDTO) {
        try {
            log.info("微信登录请求: code={}", loginDTO.getCode());
            LoginVO result = wxAuthService.login(loginDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("微信登录失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 手机号登录
     */
    @Operation(summary = "手机号登录", description = "使用手机号+验证码进行登录")
    @PostMapping("/phone/login")
    public Result<LoginVO> phoneLogin(@RequestBody @Valid PhoneLoginDTO loginDTO) {
        try {
            log.info("手机号登录请求: phone={}", loginDTO.getPhone());
            LoginVO result = phoneAuthService.login(loginDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("手机号登录失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 手机快捷登录（通过微信获取手机号）
     */
    @Operation(summary = "手机快捷登录", description = "使用微信获取的手机号进行登录")
    @PostMapping("/phone/quick-login")
    public Result<LoginVO> phoneQuickLogin(@RequestBody java.util.Map<String, String> params) {
        try {
            String code = params.get("code");
            String encryptedData = params.get("encryptedData");
            String iv = params.get("iv");
            
            log.info("手机快捷登录请求: code={}", code);
            LoginVO result = wxAuthService.phoneQuickLogin(code, encryptedData, iv);
            return Result.success(result);
        } catch (Exception e) {
            log.error("手机快捷登录失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发送短信验证码
     */
    @Operation(summary = "发送短信验证码", description = "发送短信验证码到指定手机号")
    @PostMapping("/sms/send")
    public Result<Boolean> sendSmsCode(@RequestBody @Valid SendSmsCodeDTO dto) {
        try {
            log.info("发送验证码请求: phone={}, type={}", dto.getPhone(), dto.getType());
            boolean success = smsService.sendCode(dto.getPhone(), dto.getType());
            if (success) {
                return Result.success("验证码已发送", true);
            } else {
                return Result.error("发送失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("发送验证码失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 绑定手机号
     */
    @Operation(summary = "绑定手机号", description = "为已登录用户绑定手机号")
    @PostMapping("/phone/bind")
    public Result<Boolean> bindPhone(
            @RequestHeader("Authorization") String token,
            @RequestParam String phone,
            @RequestParam String code) {
        try {
            // TODO: 从token中获取userId
            Long userId = 1L; // 临时写法，实际应从token解析
            
            boolean success = phoneAuthService.bindPhone(userId, phone, code);
            if (success) {
                return Result.success("绑定成功", true);
            } else {
                return Result.error("绑定失败");
            }
        } catch (Exception e) {
            log.error("绑定手机号失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 刷新Token
     */
    @Operation(summary = "刷新Token", description = "使用旧token获取新token")
    @PostMapping("/token/refresh")
    public Result<String> refreshToken(@RequestHeader("Authorization") String token) {
        try {
            String newToken = wxAuthService.refreshToken(token);
            return Result.success("刷新成功", newToken);
        } catch (Exception e) {
            log.error("刷新Token失败", e);
            return Result.error(e.getMessage());
        }
    }
}
