package com.mallmember.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户资料更新DTO
 */
@Data
public class UserProfileUpdateDTO {
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像URL
     */
    private String avatarUrl;
    
    /**
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;
    
    /**
     * 生日
     */
    private LocalDateTime birthday;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 区县
     */
    private String district;
    
    /**
     * 兴趣标签列表
     */
    private List<String> interestsList;
}
