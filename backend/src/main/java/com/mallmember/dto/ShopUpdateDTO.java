package com.mallmember.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 商户资料更新DTO
 */
@Data
@Schema(description = "商户资料更新请求")
public class ShopUpdateDTO {

    @NotBlank(message = "店铺名称不能为空")
    @Schema(description = "店铺名称", example = "星巴克咖啡")
    private String shopName;

    @Schema(description = "店铺Logo", example = "/uploads/2024/12/logo.png")
    private String shopLogo;

    @Schema(description = "店铺描述", example = "全球知名咖啡连锁品牌")
    private String shopDesc;

    @NotBlank(message = "联系电话不能为空")
    @Schema(description = "联系电话", example = "0571-88888888")
    private String contactPhone;

    @Schema(description = "楼层", example = "3F")
    private String floor;

    @Schema(description = "详细位置", example = "A区101号")
    private String location;

    @Schema(description = "店铺地址", example = "杭州市滨江区商贸城")
    private String address;

    @Schema(description = "营业时间", example = "06:00-23:00")
    private String businessHours;

    @Schema(description = "店铺分类", example = "服装鞋包")
    private String category;

    @Schema(description = "负责人姓名", example = "张三")
    private String contactName;

    @Schema(description = "负责人身份证号", example = "330102199001011234")
    private String idCard;

    @Schema(description = "门头照片URL", example = "/uploads/2024/12/storefront.png")
    private String storefrontImage;

    @Schema(description = "营业执照图片URL", example = "/uploads/2024/12/license.png")
    private String businessLicense;
}
