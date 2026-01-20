package com.mallmember.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 微信登录请求DTO
 */
@Data
@Schema(description = "微信登录请求参数")
public class WechatLoginDTO {

    @Schema(description = "微信登录code", required = true)
    private String code;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像URL")
    private String avatarUrl;

    @Schema(description = "性别：0-未知，1-男，2-女")
    private Integer gender;

    @Schema(description = "加密数据（可选，用于获取手机号）")
    private String encryptedData;

    @Schema(description = "加密算法初始向量（可选）")
    private String iv;
}
