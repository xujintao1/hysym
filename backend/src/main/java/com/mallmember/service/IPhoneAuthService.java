package com.mallmember.service;

import com.mallmember.dto.PhoneLoginDTO;
import com.mallmember.vo.LoginVO;

/**
 * 手机号认证服务接口
 */
public interface IPhoneAuthService {
    
    /**
     * 手机号登录
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    LoginVO login(PhoneLoginDTO loginDTO);
    
    /**
     * 绑定手机号
     * @param userId 用户ID
     * @param phone 手机号
     * @param code 验证码
     * @return 是否成功
     */
    boolean bindPhone(Long userId, String phone, String code);
}
