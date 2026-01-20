package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.User;

import java.util.Map;

/**
 * 用户服务接口
 */
public interface IUserService extends IService<User> {

    /**
     * 根据openid查询用户
     */
    User getByOpenid(String openid);

    /**
     * 微信登录，不存在则创建新用户
     */
    User wechatLogin(String openid, String nickname, String avatar);

    /**
     * 更新用户会员等级
     */
    boolean updateMemberLevel(Long userId, Integer memberLevel);

    /**
     * 增加用户积分
     */
    boolean addPoints(Long userId, Integer points);

    /**
     * 消费积分
     */
    boolean consumePoints(Long userId, Integer points);

    /**
     * 获取用户统计信息
     */
    Map<String, Object> getUserStatistics();

    /**
     * 根据会员等级查询用户列表
     */
    Map<String, Object> getUsersByMemberLevel(Integer memberLevel, Integer page, Integer size);

    /**
     * 获取用户增长趋势
     */
    Map<String, Object> getUserGrowthTrend(String period, Integer limit);

    /**
     * 获取用户活跃度统计
     */
    Map<String, Object> getUserActivityStats();

    /**
     * 用户注册成为会员
     * @param userId 用户ID
     * @param phone 手机号（可选）
     * @return 是否注册成功
     */
    boolean registerAsMember(Long userId, String phone);
}
