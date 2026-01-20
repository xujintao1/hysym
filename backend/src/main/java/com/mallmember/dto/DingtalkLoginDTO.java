package com.mallmember.dto;

import lombok.Data;

/**
 * 钉钉登录请求DTO
 */
@Data
public class DingtalkLoginDTO {
    /**
     * 钉钉授权码
     */
    private String authCode;
}
