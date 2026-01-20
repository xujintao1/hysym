package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 限时特价实体
 */
@Data
@TableName("flash_sale")
public class FlashSale {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long productId;
    
    private String productName;
    
    private String productImage;
    
    private BigDecimal originalPrice;
    
    private BigDecimal activityPrice;
    
    private Integer stockLimit;
    
    private Integer userLimit;
    
    private Integer soldCount;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Integer status;
    
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
