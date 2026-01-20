package com.mallmember.vo;

import lombok.Data;

/**
 * 积分统计 VO
 */
@Data
public class PointsStatsVO {
    private Integer todayGrant;        // 今日发放
    private Integer todayConsume;      // 今日消耗
    private Integer totalPoints;       // 总积分
    private Integer userCount;         // 用户数
    
    // 前端兼容字段
    public Integer getTodayAdd() {
        return todayGrant;
    }
    
    public Integer getTodayReduce() {
        return todayConsume;
    }
    
    public Integer getTotalBalance() {
        return totalPoints;
    }
}
