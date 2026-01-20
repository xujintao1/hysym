package com.mallmember.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 签到记录实体类
 * 对应数据库表：sign_in_record（新表）
 */
@Data
public class SignInRecord {
    /**
     * 记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 签到日期
     */
    private LocalDate signDate;

    /**
     * 连续签到天数
     */
    private Integer continuousDays;

    /**
     * 获得积分
     */
    private Integer pointsEarned;

    /**
     * 签到时间
     */
    private LocalDateTime createTime;
}
