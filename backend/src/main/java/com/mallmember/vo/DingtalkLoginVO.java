package com.mallmember.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 钉钉登录响应VO
 */
@Data
public class DingtalkLoginVO {
    /**
     * JWT Token
     */
    private String token;
    
    /**
     * 钉钉用户ID
     */
    private String dingtalkUserId;
    
    /**
     * 用户信息
     */
    private Map<String, Object> userInfo;
    
    /**
     * 权限列表
     */
    private List<String> permissions;
}
