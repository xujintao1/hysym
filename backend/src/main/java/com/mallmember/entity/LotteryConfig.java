package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 抽奖活动配置实体类
 */
@Data
@TableName("lottery_config")
public class LotteryConfig {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 抽奖活动名称 */
    private String name;
    
    /** 活动描述 */
    private String description;
    
    /** 每次抽奖消耗积分 */
    private Integer costPoints;
    
    /** 每人每天抽奖次数限制 */
    private Integer dailyLimit;
    
    /** 每人总抽奖次数限制 */
    private Integer totalLimit;
    
    /** 活动开始时间 */
    private LocalDateTime startTime;
    
    /** 活动结束时间 */
    private LocalDateTime endTime;
    
    /** 状态：0-停用 1-启用 */
    private Integer status;
    
    /** 活动图片 */
    private String image;
    
    /** 抽奖规则说明 */
    private String rules;
    
    /** 创建时间 */
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    private LocalDateTime updatedAt;
}
