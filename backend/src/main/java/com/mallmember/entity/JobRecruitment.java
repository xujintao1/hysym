package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店员招聘信息实体
 */
@Data
@TableName("job_recruitment")
public class JobRecruitment {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 店铺ID */
    private Long shopId;
    
    /** 店铺名称 */
    private String shopName;
    
    /** 店铺logo（非数据库字段，查询时补充） */
    @TableField(exist = false)
    private String shopLogo;
    
    /** 职位名称 */
    private String title;
    
    /** 工作类型：全职/兼职/临时 */
    private String jobType;
    
    /** 薪资下限 */
    private BigDecimal salaryMin;
    
    /** 薪资上限 */
    private BigDecimal salaryMax;
    
    /** 薪资单位：月/日/时 */
    private String salaryUnit;
    
    /** 职位描述 */
    private String description;
    
    /** 任职要求 */
    private String requirements;
    
    /** 福利待遇 */
    private String benefits;
    
    /** 联系人 */
    private String contactName;
    
    /** 联系电话 */
    private String contactPhone;
    
    /** 工作地点 */
    private String workAddress;
    
    /** 招聘人数 */
    private Integer headcount;
    
    /** 状态：0待审核 1已通过 2已拒绝 3已下架 */
    private Integer status;
    
    /** 审核备注 */
    private String auditRemark;
    
    /** 审核时间 */
    private LocalDateTime auditTime;
    
    /** 审核人ID */
    private Long auditorId;
    
    /** 浏览次数 */
    private Integer viewCount;
    
    /** 过期时间 */
    private LocalDateTime expireTime;
    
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
    public static final int STATUS_PENDING = 0;   // 待审核
    public static final int STATUS_APPROVED = 1;  // 已通过
    public static final int STATUS_REJECTED = 2;  // 已拒绝
    public static final int STATUS_OFFLINE = 3;   // 已下架
}
