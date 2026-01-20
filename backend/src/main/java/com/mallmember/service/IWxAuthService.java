package com.mallmember.service;

import com.mallmember.dto.WxLoginDTO;
import com.mallmember.vo.LoginVO;

/**
 * 微信认证服务接口
 */
public interface IWxAuthService {
    
    /**
     * 微信小程序登录
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    LoginVO login(WxLoginDTO loginDTO);
    
    /**
     * 手机快捷登录（通过微信获取手机号）
     * @param code 微信登录code
     * @param encryptedData 加密数据
     * @param iv 加密向量
     * @return 登录结果
     */
    LoginVO phoneQuickLogin(String code, String encryptedData, String iv);
    
    /**
     * 刷新Token
     * @param oldToken 旧Token
     * @return 新Token
     */
    String refreshToken(String oldToken);
}
