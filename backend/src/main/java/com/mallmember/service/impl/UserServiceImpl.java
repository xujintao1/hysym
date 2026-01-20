package com.mallmember.service.impl;


import com.mallmember.util.DateTimeUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.User;
import com.mallmember.mapper.UserMapper;
import com.mallmember.service.IUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public User getByOpenid(String openid) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("openid", openid);
        return getOne(queryWrapper);
    }

    @Override
    @Transactional
    public User wechatLogin(String openid, String nickname, String avatar) {
        // 先检查用户是否已存在
        User existingUser = getByOpenid(openid);
        if (existingUser != null) {
            return existingUser;
        }
        
        // 创建新用户
        User user = new User();
        user.setOpenid(openid);
        user.setNickName(nickname);  // 使用别名方法
        user.setAvatarUrl(avatar);
        user.setGender(0); // 默认未知
        user.setMemberLevel(0); // 默认普通用户（非会员），需要主动注册成为会员
        user.setPoints(0);
        user.setBalance(BigDecimal.ZERO);
        user.setTotalConsumption(BigDecimal.ZERO);
        user.setStatus(1);
        save(user);
        return user;
    }

    @Override
    @Transactional
    public boolean updateMemberLevel(Long userId, Integer memberLevel) {
        User user = getById(userId);
        if (user != null) {
            user.setMemberLevel(memberLevel);
            return updateById(user);
        }
        return false;
    }

    @Override
    @Transactional
    public boolean addPoints(Long userId, Integer points) {
        User user = getById(userId);
        if (user != null && points > 0) {
            user.setPoints(user.getPoints() + points);
            return updateById(user);
        }
        return false;
    }

    @Override
    @Transactional
    public boolean consumePoints(Long userId, Integer points) {
        User user = getById(userId);
        if (user != null && user.getPoints() >= points && points > 0) {
            user.setPoints(user.getPoints() - points);
            return updateById(user);
        }
        return false;
    }

    @Override
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总用户数
        long totalUsers = count();
        statistics.put("totalUsers", totalUsers);
        
        // 按会员等级统计
        Map<String, Long> memberLevelCount = new HashMap<>();
        memberLevelCount.put("guest", count(new QueryWrapper<User>().eq("member_level", 0))); // 普通用户（非会员）
        memberLevelCount.put("normal", count(new QueryWrapper<User>().eq("member_level", 1))); // 普通会员
        memberLevelCount.put("silver", count(new QueryWrapper<User>().eq("member_level", 2))); // 银卡会员
        memberLevelCount.put("gold", count(new QueryWrapper<User>().eq("member_level", 3))); // 金卡会员
        memberLevelCount.put("diamond", count(new QueryWrapper<User>().eq("member_level", 4))); // 钻石会员
        statistics.put("memberLevelCount", memberLevelCount);
        
        // 会员总数（member_level > 0）
        long totalMembers = count(new QueryWrapper<User>().gt("member_level", 0));
        statistics.put("totalMembers", totalMembers);
        
        // 活跃用户数（有总消费金额或积分的用户）
        long activeUsers = count(new QueryWrapper<User>().gt("total_consumption", 0).or().gt("points", 0));
        statistics.put("activeUsers", activeUsers);
        
        return statistics;
    }

    @Override
    public Map<String, Object> getUsersByMemberLevel(Integer memberLevel, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();
        
        IPage<User> pageInfo = new Page<>(page, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (memberLevel != null) {
            queryWrapper.eq("member_level", memberLevel);
        }
        queryWrapper.orderByDesc("create_time");
        
        IPage<User> userPage = page(pageInfo, queryWrapper);
        
        result.put("records", userPage.getRecords());
        result.put("total", userPage.getTotal());
        result.put("pages", userPage.getPages());
        result.put("current", userPage.getCurrent());
        result.put("size", userPage.getSize());
        
        return result;
    }

    @Override
    public Map<String, Object> getUserGrowthTrend(String period, Integer limit) {
        Map<String, Object> trend = new HashMap<>();
        List<Map<String, Object>> data = new ArrayList<>();
        
        // 根据period生成时间序列数据
        for (int i = limit - 1; i >= 0; i--) {
            Map<String, Object> point = new HashMap<>();
            
            if ("day".equals(period)) {
                point.put("date", java.time.LocalDate.now().minusDays(i).toString());
            } else if ("week".equals(period)) {
                point.put("date", "第" + (limit - i) + "周");
            } else {
                point.put("date", java.time.LocalDate.now().minusMonths(i).getMonth().toString());
            }
            
            // 查询该时间段的新增用户数
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            if ("day".equals(period)) {
                queryWrapper.ge("create_time", java.time.LocalDate.now().minusDays(i).atStartOfDay());
                queryWrapper.lt("create_time", java.time.LocalDate.now().minusDays(i - 1).atStartOfDay());
            } else if ("month".equals(period)) {
                queryWrapper.ge("create_time", java.time.LocalDate.now().minusMonths(i).withDayOfMonth(1).atStartOfDay());
                queryWrapper.lt("create_time", java.time.LocalDate.now().minusMonths(i - 1).withDayOfMonth(1).atStartOfDay());
            }
            
            long count = count(queryWrapper);
            point.put("count", count);
            data.add(point);
        }
        
        trend.put("data", data);
        trend.put("total", count());
        
        return trend;
    }

    @Override
    public Map<String, Object> getUserActivityStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总用户数
        long totalUsers = count();
        stats.put("totalUsers", totalUsers);
        
        // 活跃用户数（有消费记录的用户）
        long activeUsers = count(new QueryWrapper<User>().gt("total_consumption", 0));
        stats.put("activeUsers", activeUsers);
        
        // 新用户数（最近7天注册）
        QueryWrapper<User> newUserQuery = new QueryWrapper<>();
        newUserQuery.ge("create_time", DateTimeUtil.now().minusDays(7));
        long newUsers = count(newUserQuery);
        stats.put("newUsers", newUsers);
        
        // 活跃率
        double activeRate = totalUsers > 0 ? (double) activeUsers / totalUsers * 100 : 0;
        stats.put("activeRate", String.format("%.2f", activeRate) + "%");
        
        return stats;
    }

    @Override
    @Transactional
    public boolean registerAsMember(Long userId, String phone) {
        User user = getById(userId);
        if (user == null) {
            return false;
        }
        
        // 如果已经是会员，不需要重复注册
        if (user.isMember()) {
            return true;
        }
        
        // 升级为普通会员
        user.setMemberLevel(1);
        
        // 如果提供了手机号，更新手机号
        if (phone != null && !phone.isEmpty()) {
            user.setPhone(phone);
        }
        
        // 注册成为会员赠送积分
        user.setPoints(user.getPoints() + 100);
        
        return updateById(user);
    }
}
