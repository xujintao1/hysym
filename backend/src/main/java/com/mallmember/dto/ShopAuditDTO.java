package com.mallmember.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 商户审核DTO
 */
@Data
@Schema(description = "商户审核请求")
public class ShopAuditDTO {

    @NotNull(message = "审核日志ID不能为空")
    @Schema(description = "审核日志ID", example = "123")
    private Long auditLogId;

    @NotNull(message = "店铺ID不能为空")
    @Schema(description = "店铺ID", example = "10")
    private Long shopId;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "是否通过审核", example = "true")
    private Boolean approved;

    @Schema(description = "审核备注", example = "信息真实，审核通过")
    private String remark;
}
