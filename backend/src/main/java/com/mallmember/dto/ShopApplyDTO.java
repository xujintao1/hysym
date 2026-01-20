package com.mallmember.dto;

import lombok.Data;

/**
 * 商户入驻申请DTO
 */
@Data
public class ShopApplyDTO {
    
    /**
     * 店铺名称
     */
    private String shopName;
    
    /**
     * 店铺分类
     */
    private String category;
    
    /**
     * 分类ID
     */
    private Integer categoryId;
    
    /**
     * 店铺地址
     */
    private String address;
    
    /**
     * 楼层
     */
    private String floor;
    
    /**
     * 详细位置
     */
    private String detailLocation;
    
    /**
     * 店铺位置（拼接字段）
     */
    private String location;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 店铺简介
     */
    private String description;
    
    /**
     * 营业执照图片
     */
    private String businessLicense;
    
    /**
     * 门头照片
     */
    private String storefrontImage;
    
    /**
     * 店铺Logo
     */
    private String shopLogo;
    
    /**
     * 负责人姓名
     */
    private String contactName;
    
    /**
     * 身份证号
     */
    private String idCard;
}
