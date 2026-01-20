package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 公告阅读记录实体类
 */
@Data
@TableName("announcement_read")
public class AnnouncementRead {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 公告ID
     */
    private Long announcementId;
    
    /**
     * 阅读时间
     */
    private LocalDateTime readTime;
}
