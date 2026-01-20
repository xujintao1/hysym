package com.mallmember.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员升级记录实体类
 * 对应数据库表：member_upgrade_record（新表）
 */
@Data
public class MemberUpgradeRecord {
    /**
     * 记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 升级前等级
     */
    private Integer fromLevel;

    /**
     * 升级后等级
     */
    private Integer toLevel;

    /**
     * 升级原因
     */
    private String upgradeReason;

    /**
     * 升级时积分
     */
    private Integer pointsAtUpgrade;

    /**
     * 升级时累计消费额
     */
    private BigDecimal consumptionAtUpgrade;

    /**
     * 升级时订单数
     */
    private Integer ordersAtUpgrade;

    /**
     * 升级时间
     */
    private LocalDateTime upgradeTime;
}
