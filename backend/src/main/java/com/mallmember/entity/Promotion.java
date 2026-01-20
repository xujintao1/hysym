package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("promotions")
public class Promotion {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("title")
    private String title;

    @TableField("subtitle")
    private String subtitle;

    @TableField("description")
    private String description;

    @TableField("image")
    private String image;

    @TableField("type")
    private String type;

    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @TableField("signup_start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signupStartTime;

    @TableField("signup_end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signupEndTime;

    @TableField("status")
    private Integer status;

    /**
     * 店铺ID（可选，为空表示全局活动）
     */
    @TableField("shop_id")
    private Long shopId;

    // ========== 报名活动专用字段 ==========
    
    /**
     * 最大参与人数
     */
    @TableField("max_participants")
    private Integer maxParticipants;

    /**
     * 报名所需积分
     */
    @TableField("signup_points")
    private Integer signupPoints;

    /**
     * 横幅标题
     */
    @TableField("banner_title")
    private String bannerTitle;

    /**
     * 横幅图片URL
     */
    @TableField("banner_image")
    private String bannerImage;

    /**
     * 会员限制说明
     */
    @TableField("member_only")
    private String memberOnly;

    /**
     * 性别限制：male-男，female-女，null-不限
     */
    @TableField("gender_limit")
    private String genderLimit;

    /**
     * 温馨提醒
     */
    @TableField("reminder")
    private String reminder;

    /**
     * 使用时间说明
     */
    @TableField("usage_time")
    private String usageTime;

    /**
     * 兑换/活动地点
     */
    @TableField("location")
    private String location;

    /**
     * 注意事项（JSON数组格式）
     */
    @TableField("notes")
    private String notes;

    /**
     * 兑换信息（JSON格式）
     */
    @TableField("exchange_info")
    private String exchangeInfo;

    /**
     * 活动标签（JSON数组格式）
     */
    @TableField("tags")
    private String tags;

    /**
     * 活动详情标题（如：16积分兑跨年氦气气球）
     */
    @TableField("detail_title")
    private String detailTitle;

    /**
     * 场次信息（JSON数组格式，支持多场次）
     * 格式：[{"name":"场次1","quota":600,"startTime":"2025-12-31 09:30","endTime":"2025-12-31 22:00","signupCount":0}]
     */
    @TableField("sessions")
    private String sessions;

    /**
     * 每人限报次数
     */
    @TableField("signup_limit")
    private Integer signupLimit;

    /**
     * 活动规则详细说明
     */
    @TableField("rules")
    private String rules;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
