package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 门店服务实体
 */
@Data
@TableName("store_service")
public class StoreService {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String tag;
    
    private String icon;
    
    private String bgColor;
    
    private String linkType;
    
    private String linkTarget;
    
    private String description;
    
    private Integer clickCount;
    
    private Integer status;
    
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
