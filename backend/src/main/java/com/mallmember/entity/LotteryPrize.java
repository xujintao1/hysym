package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 抽奖奖品实体类
 */
@Data
@TableName("lottery_prize")
public class LotteryPrize {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 关联抽奖活动ID */
    private Long lotteryId;
    
    /** 奖品名称 */
    private String name;
    
    /** 奖品类型：COUPON-优惠券 POINTS-积分 GIFT-实物 THANKS-谢谢参与 */
    private String type;
    
    /** 奖品价值（积分数量/优惠券面额等） */
    private Integer value;
    
    /** 关联优惠券ID（优惠券类型奖品使用） */
    private Long couponId;
    
    /** 奖品图片 */
    private String image;
    
    /** 礼品说明 */
    private String description;
    
    /** 中奖概率（百分比） */
    private BigDecimal probability;
    
    /** 库存数量 */
    private Integer stock;
    
    /** 已发放数量 */
    private Integer usedCount;
    
    /** 排序（转盘顺序） */
    private Integer sortOrder;
    
    /** 状态：0-停用 1-启用 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    private LocalDateTime updatedAt;
    
    // 奖品类型常量
    public static final String TYPE_COUPON = "COUPON";
    public static final String TYPE_POINTS = "POINTS";
    public static final String TYPE_GIFT = "GIFT";
    public static final String TYPE_THANKS = "THANKS";
}
