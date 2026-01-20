package com.mallmember.service;

import com.mallmember.vo.DingtalkLoginVO;
import java.util.Map;

/**
 * 钉钉服务接口
 */
public interface DingtalkService {
    
    /**
     * 钉钉免登登录
     * @param authCode 钉钉授权码
     * @return 登录结果
     */
    DingtalkLoginVO login(String authCode);
    
    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    Map<String, Object> getCurrentUserInfo();
    
    /**
     * 刷新Token
     * @return 新Token
     */
    String refreshToken();
    
    /**
     * 获取JS-API签名
     * @param url 当前页面URL
     * @return 签名信息
     */
    Map<String, String> getJsApiSignature(String url);
    
    /**
     * 发送工作通知
     * @param userId 用户ID
     * @param title 标题
     * @param content 内容
     */
    void sendWorkNotice(String userId, String title, String content);
    
    /**
     * 发送订单通知
     * @param orderId 订单ID
     * @param title 标题
     * @param content 内容
     */
    void sendOrderNotice(Long orderId, String title, String content);
}
