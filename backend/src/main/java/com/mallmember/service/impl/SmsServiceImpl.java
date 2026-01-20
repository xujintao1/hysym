package com.mallmember.service.impl;

import com.mallmember.service.ISmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 短信服务实现
 * TODO: 集成真实的短信服务提供商（阿里云、腾讯云等）
 */
@Slf4j
@Service
public class SmsServiceImpl implements ISmsService {

    private static final String SMS_CODE_PREFIX = "sms:code:";
    private static final int CODE_LENGTH = 6;
    private static final int CODE_EXPIRE_MINUTES = 5;
    
    private final StringRedisTemplate redisTemplate;
    
    public SmsServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean sendCode(String phone, String type) {
        try {
            // 生成6位随机验证码
            String code = generateCode();
            
            // 存储到Redis，5分钟过期
            String key = SMS_CODE_PREFIX + phone;
            redisTemplate.opsForValue().set(key, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
            
            // TODO: 调用短信服务商API发送验证码
            log.info("发送验证码到手机号: {}, 验证码: {} ({})", phone, code, type);
            
            // 模拟发送成功
            return true;
        } catch (Exception e) {
            log.error("发送验证码失败: phone={}", phone, e);
            return false;
        }
    }

    @Override
    public boolean verifyCode(String phone, String code) {
        try {
            String key = SMS_CODE_PREFIX + phone;
            String storedCode = redisTemplate.opsForValue().get(key);
            
            if (storedCode == null) {
                log.warn("验证码不存在或已过期: phone={}", phone);
                return false;
            }
            
            boolean isValid = storedCode.equals(code);
            
            if (isValid) {
                // 验证成功后删除验证码
                redisTemplate.delete(key);
                log.info("验证码验证成功: phone={}", phone);
            } else {
                log.warn("验证码错误: phone={}, input={}", phone, code);
            }
            
            return isValid;
        } catch (Exception e) {
            log.error("验证验证码失败: phone={}", phone, e);
            return false;
        }
    }
    
    /**
     * 生成随机验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
}
