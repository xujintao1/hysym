package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 意见反馈实体类
 */
@Data
@TableName("feedback")
public class Feedback {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户昵称（冗余存储）
     */
    private String userNickname;
    
    /**
     * 用户手机号
     */
    private String userPhone;
    
    /**
     * 反馈类型：1-功能建议 2-问题反馈 3-投诉 4-其他
     */
    private Integer feedbackType;
    
    /**
     * 反馈内容
     */
    private String content;
    
    /**
     * 图片URL（多张用逗号分隔）
     */
    private String images;
    
    /**
     * 联系方式
     */
    private String contactInfo;
    
    /**
     * 状态：0-待处理 1-处理中 2-已回复 3-已关闭
     */
    private Integer status;
    
    /**
     * 管理员回复内容
     */
    private String replyContent;
    
    /**
     * 回复时间
     */
    private LocalDateTime replyTime;
    
    /**
     * 回复管理员ID
     */
    private Long replyAdminId;
    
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
