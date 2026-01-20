package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 公告实体类
 */
@Data
@TableName("announcement")
public class Announcement {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 公告标题
     */
    private String title;
    
    /**
     * 公告内容
     */
    private String content;
    
    /**
     * 封面图片
     */
    private String coverImage;
    
    /**
     * 分类：SYSTEM-系统公告 ACTIVITY-活动公告 NOTICE-通知
     */
    private String category;
    
    /**
     * 目标类型：USER-用户端 MERCHANT-商户端 ALL-全部
     */
    private String targetType;
    
    /**
     * 是否置顶
     */
    private Integer isTop;
    
    /**
     * 排序
     */
    private Integer sortOrder;
    
    /**
     * 状态：0-下架 1-上架
     */
    private Integer status;
    
    /**
     * 阅读量
     */
    private Integer viewCount;
    
    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 是否删除
     */
    @TableLogic
    private Integer deleted;
}
