package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 新人福利礼包实体
 */
@Data
@TableName("newbie_package")
public class NewbiePackage {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String description;
    
    private String coverImage;
    
    private String couponIds;
    
    private Integer validDays;
    
    private String receiveCondition;
    
    private Integer totalLimit;
    
    private Integer userLimit;
    
    private Integer receiveCount;
    
    private Integer useCount;
    
    private Integer status;
    
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
