package com.mallmember.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("member_user")
public class User {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 微信openid
     */
    @TableField("openid")
    private String openid;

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
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 性别：0-未知，1-男，2-女
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 会员等级：0-普通用户（非会员），1-普通会员，2-银卡会员，3-金卡会员，4-钻石会员
     */
    @TableField("member_level")
    private Integer memberLevel;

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
     * 累计消费金额
     */
    @TableField("total_consumption")
    private BigDecimal totalConsumption;

    /**
     * 状态：0-禁用，1-正常
     */
    @TableField("status")
    private Integer status;

    /**
     * 商户ID
     */
    @TableField("shop_id")
    private Long shopId;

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
     * 删除标记：0-未删除，1-已删除
     */
    @TableField("deleted")
    private Integer deleted;

    // 手动添加getter方法（解决Lombok在Docker构建时的兼容性问题）
    public String getNickname() {
        return nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Integer getMemberLevel() {
        return memberLevel;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * 判断是否是会员
     * @return true-会员，false-普通用户
     */
    public boolean isMember() {
        return memberLevel != null && memberLevel > 0;
    }

    /**
     * 获取会员等级名称
     * @return 会员等级名称
     */
    public String getMemberLevelName() {
        if (memberLevel == null || memberLevel == 0) {
            return "普通用户";
        }
        switch (memberLevel) {
            case 1:
                return "普通会员";
            case 2:
                return "银卡会员";
            case 3:
                return "金卡会员";
            case 4:
                return "钻石会员";
            default:
                return "未知等级";
        }
    }

    // 别名方法，兼容现有代码
    public String getNickName() {
        return this.nickname;
    }

    public void setNickName(String nickName) {
        this.nickname = nickName;
    }
}
