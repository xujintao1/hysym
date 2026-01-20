package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 物流公司实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("logistics_company")
public class LogisticsCompany {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 物流公司代码
     */
    @TableField("code")
    private String code;

    /**
     * 物流公司名称
     */
    @TableField("name")
    private String name;

    /**
     * Logo图片
     */
    @TableField("logo")
    private String logo;

    /**
     * 状态：1启用 0禁用
     */
    @TableField("status")
    private Integer status;

    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 官网地址
     */
    @TableField("website")
    private String website;

    /**
     * API地址
     */
    @TableField("api_url")
    private String apiUrl;

    /**
     * API密钥
     */
    @TableField("api_key")
    private String apiKey;

    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
