package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 抽奖记录实体类
 */
@Data
@TableName("lottery_record")
public class LotteryRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 抽奖活动ID */
    private Long lotteryId;
    
    /** 中奖奖品ID */
    private Long prizeId;
    
    /** 奖品名称 */
    private String prizeName;
    
    /** 奖品类型 */
    private String prizeType;
    
    /** 奖品价值 */
    private Integer prizeValue;
    
    /** 消耗积分 */
    private Integer costPoints;
    
    /** 状态：0-待领取 1-已领取 2-已过期 */
    private Integer status;
    
    /** 核销码（实物礼品用） */
    private String verifyCode;
    
    /** 核销时间 */
    private LocalDateTime verifyTime;
    
    /** 核销员ID */
    private Long verifyUserId;
    
    /** 领取时间 */
    private LocalDateTime receiveTime;
    
    /** 抽奖时间 */
    private LocalDateTime createdAt;
    
    // 状态常量
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_RECEIVED = 1;
    public static final int STATUS_EXPIRED = 2;
}
