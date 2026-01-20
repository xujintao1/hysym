package com.mallmember.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * SKU属性实体类
 * 对应数据库表：sku_attribute（新表）
 */
@Data
public class SkuAttribute {
    /**
     * 属性ID
     */
    private Long id;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 属性名称（如：颜色、尺寸）
     */
    private String attrName;

    /**
     * 属性值（如：红色、L码）
     */
    private String attrValue;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
