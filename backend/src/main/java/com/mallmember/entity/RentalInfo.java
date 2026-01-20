package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 招租信息实体
 */
@Data
@TableName("rental_info")
public class RentalInfo {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 标题 */
    private String title;
    
    /** 类型：商铺/柜台/仓库/其他 */
    private String rentalType;
    
    /** 所在楼层 */
    private String floor;
    
    /** 面积（平方米） */
    private BigDecimal area;
    
    /** 租金 */
    private BigDecimal price;
    
    /** 租金单位：月/年 */
    private String priceUnit;
    
    /** 详细描述 */
    private String description;
    
    /** 图片（JSON数组） */
    private String images;
    
    /** 配套设施 */
    private String facilities;
    
    /** 联系人 */
    private String contactName;
    
    /** 联系电话 */
    private String contactPhone;
    
    /** 具体位置 */
    private String address;
    
    /** 状态：0下架 1上架 */
    private Integer status;
    
    /** 排序 */
    private Integer sortOrder;
    
    /** 浏览次数 */
    private Integer viewCount;
    
    /** 发布人ID */
    private Long publisherId;
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
    
    // ========== 状态常量 ==========
    public static final int STATUS_OFFLINE = 0;  // 下架
    public static final int STATUS_ONLINE = 1;   // 上架
}
