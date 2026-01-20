package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据openid查询用户
     */
    User selectByOpenid(@Param("openid") String openid);

    /**
     * 根据会员等级查询用户列表
     */
    List<User> selectByMemberLevel(@Param("memberLevel") Integer memberLevel);

    /**
     * 查询活跃用户（有消费记录的用户）
     */
    List<User> selectActiveUsers();

    /**
     * 统计各会员等级人数
     */
    List<User> countByMemberLevel();
    
    /**
     * 增加用户积分
     * @param userId 用户ID
     * @param points 要增加的积分（正数）
     * @return 影响行数
     */
    @Update("UPDATE member_user SET points = IFNULL(points, 0) + #{points}, update_time = NOW() WHERE id = #{userId}")
    int incrementPoints(@Param("userId") Long userId, @Param("points") Integer points);
    
    /**
     * 扣减用户积分
     * @param userId 用户ID
     * @param points 要扣减的积分（正数）
     * @return 影响行数
     */
    @Update("UPDATE member_user SET points = GREATEST(IFNULL(points, 0) - #{points}, 0), update_time = NOW() WHERE id = #{userId}")
    int decrementPoints(@Param("userId") Long userId, @Param("points") Integer points);
}
