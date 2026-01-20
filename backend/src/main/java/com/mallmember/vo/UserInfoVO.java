package com.mallmember.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户信息VO
 */
@Data
public class UserInfoVO {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 微信openid
     */
    private String openid;
    
    /**
     * 用户昵称
     */
    private String nickName;
    
    /**
     * 用户头像
     */
    private String avatarUrl;
    
    /**
     * 性别
     */
    private Integer gender;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 会员等级
     */
    private Integer memberLevel;
    
    /**
     * 积分
     */
    private Integer points;
    
    /**
     * 余额
     */
    private BigDecimal balance;
    
    /**
     * 注册时间
     */
    private LocalDateTime createTime;
}
