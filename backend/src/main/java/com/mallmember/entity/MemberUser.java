package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员用户实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("member_user")
public class MemberUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 微信openid
     */
    @TableField("openid")
    private String openid;

    /**
     * 微信unionid
     */
    @TableField("unionid")
    private String unionid;

    /**
     * 微信session_key
     */
    @TableField("session_key")
    private String sessionKey;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 头像URL
     */
    @TableField("avatar_url")
    private String avatarUrl;

    /**
     * 性别：0-未知，1-男，2-女
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 会员等级：1-非会员，2-会员
     * 与 has_card 字段对应：has_card=0 → 非会员，has_card=1 → 会员
     */
    @TableField("member_level")
    private Integer memberLevel;

    /**
     * 是否开通会员卡：0-未开通，1-已开通
     */
    @TableField("has_card")
    private Integer hasCard;

    /**
     * 会员卡号
     */
    @TableField("card_no")
    private String cardNo;

    /**
     * 积分
     */
    @TableField("points")
    private Integer points;

    /**
     * 余额
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 总消费金额
     */
    @TableField("total_consumption")
    private BigDecimal totalConsumption;

    /**
     * 状态：0-禁用，1-正常
     */
    @TableField("status")
    private Integer status;
    
    /**
     * 用户角色：user-普通用户，verifier-核销员，admin-管理员
     */
    @TableField("role")
    private String role;

    /**
     * 所属商家ID（为NULL表示普通用户）
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 关联的店铺信息（非数据库字段，用于前端展示）
     */
    @TableField(exist = false)
    private Shop shopInfo;

    /**
     * 生日
     */
    @TableField("birthday")
    private LocalDateTime birthday;

    /**
     * 省份
     */
    @TableField("province")
    private String province;

    /**
     * 城市
     */
    @TableField("city")
    private String city;

    /**
     * 区县
     */
    @TableField("district")
    private String district;

    /**
     * 兴趣标签（JSON格式）
     */
    @TableField("interests")
    private String interests;

    /**
     * 纬度
     */
    @TableField("latitude")
    private BigDecimal latitude;

    /**
     * 经度
     */
    @TableField("longitude")
    private BigDecimal longitude;

    /**
     * 位置更新时间
     */
    @TableField("location_updated_at")
    private LocalDateTime locationUpdatedAt;

    /**
     * 资料完善度（0-100）
     */
    @TableField("profile_complete")
    private Integer profileComplete;

    /**
     * 是否已领取完善资料奖励
     */
    @TableField("profile_rewarded")
    private Integer profileRewarded;

    /**
     * 最后登录时间
     */
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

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

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
