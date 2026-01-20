package com.mallmember.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MerchantRepair {
    private Long id;
    private Long merchantId;
    private Long shopId;
    private String shopName;
    private String floor;          // 店铺楼层（非数据库字段）
    private String shopAddress;    // 店铺地址（非数据库字段）
    private Integer repairType;
    private String title;
    private String content;
    private String images;
    private String contactName;
    private String contactPhone;
    private Integer status;
    private Long handlerId;
    private String handlerName;
    private LocalDateTime handleTime;
    private String replyContent;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
