package com.mallmember.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 微信登录请求DTO
 */
@Data
public class WxLoginDTO {
    
    /**
     * 微信登录code
     */
    @NotBlank(message = "登录code不能为空")
    private String code;
    
    /**
     * 用户昵称(可选)
     */
    private String nickName;
    
    /**
     * 用户头像(可选)
     */
    private String avatarUrl;
    
    /**
     * 性别(可选)
     */
    private Integer gender;
}
