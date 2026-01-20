package com.mallmember.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {
    
    /**
     * JWT Token
     */
    private String token;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户昵称
     */
    private String nickName;
    
    /**
     * 用户头像
     */
    private String avatarUrl;
    
    /**
     * 会员等级
     */
    private Integer memberLevel;
    
    /**
     * 是否新用户
     */
    private Boolean isNewUser;
    
    /**
     * 店铺ID（商户身份标识，null表示普通用户）
     */
    private Long shopId;
    
    /**
     * 用户角色：USER-普通用户, MERCHANT-商户, ADMIN-管理员
     */
    private String role;
    
    /**
     * 微信openid（用于支付）
     */
    private String openid;
}
