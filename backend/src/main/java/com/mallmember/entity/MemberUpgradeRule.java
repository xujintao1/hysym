package com.mallmember.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员升级规则实体类
 * 对应数据库表：member_upgrade_rule（新表）
 */
@Data
public class MemberUpgradeRule {
    /**
     * 规则ID
     */
    private Long id;

    /**
     * 起始等级：0-普通，1-银卡，2-金卡，3-白金，4-钻石
     */
    private Integer fromLevel;

    /**
     * 目标等级
     */
    private Integer toLevel;

    /**
     * 最低积分要求
     */
    private Integer minPoints;

    /**
     * 最低累计消费要求
     */
    private BigDecimal minConsumption;

    /**
     * 最低订单数要求
     */
    private Integer minOrders;

    /**
     * 规则描述
     */
    private String description;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
