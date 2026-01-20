package com.mallmember.dto;

import lombok.Data;

/**
 * 商户批量导入DTO
 */
@Data
public class ShopImportDTO {
    
    /**
     * 店铺名称（必填）
     */
    private String shopName;
    
    /**
     * 店铺分类
     */
    private String category;
    
    /**
     * 楼层
     */
    private String floor;
    
    /**
     * 店铺地址（必填）
     */
    private String address;
    
    /**
     * 详细位置（如：A区101号）
     */
    private String detailLocation;
    
    /**
     * 联系电话（必填，用于认领匹配）
     */
    private String contactPhone;
    
    /**
     * 负责人姓名（必填）
     */
    private String contactName;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 店铺简介
     */
    private String description;
    
    /**
     * 身份证号
     */
    private String idCard;
}
