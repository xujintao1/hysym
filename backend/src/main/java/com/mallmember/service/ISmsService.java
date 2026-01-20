package com.mallmember.service;

/**
 * 短信服务接口
 */
public interface ISmsService {
    
    /**
     * 发送验证码
     * @param phone 手机号
     * @param type 类型：login-登录，bind-绑定
     * @return 是否成功
     */
    boolean sendCode(String phone, String type);
    
    /**
     * 验证验证码
     * @param phone 手机号
     * @param code 验证码
     * @return 是否有效
     */
    boolean verifyCode(String phone, String code);
}
