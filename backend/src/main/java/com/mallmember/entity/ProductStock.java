package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品库存实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("product_stock")
public class ProductStock implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * 库存数量
     */
    @TableField("stock_quantity")
    private Integer stockQuantity;

    /**
     * 已售数量
     */
    @TableField("sold_quantity")
    private Integer soldQuantity;

    /**
     * 预警库存
     */
    @TableField("warning_stock")
    private Integer warningStock;

    /**
     * 是否启用库存管理：0-不启用，1-启用
     */
    @TableField("stock_enabled")
    private Integer stockEnabled;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
