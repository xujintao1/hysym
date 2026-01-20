package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.PointsRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 积分记录Mapper接口
 */
@Mapper
public interface PointsRecordMapper extends BaseMapper<PointsRecord> {
    
    /**
     * 插入积分记录
     */
    @Insert("INSERT INTO points_record (user_id, points, type, rule_type, source, remark, order_id, create_time, expire_time, status) " +
            "VALUES (#{userId}, #{points}, #{type}, #{ruleType}, #{source}, #{remark}, #{orderId}, #{createTime}, #{expireTime}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PointsRecord record);
    
    /**
     * 根据ID查询
     */
    @Select("SELECT * FROM points_record WHERE id = #{id}")
    PointsRecord selectById(Long id);
    
    /**
     * 查询用户积分记录列表
     */
    @Select("SELECT * FROM points_record WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<PointsRecord> selectByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 查询用户积分记录总数
     */
    @Select("SELECT COUNT(*) FROM points_record WHERE user_id = #{userId}")
    int countByUserId(Long userId);
    
    /**
     * 计算用户总积分
     */
    @Select("SELECT COALESCE(SUM(points), 0) FROM points_record WHERE user_id = #{userId}")
    Integer sumPointsByUserId(Long userId);
    
    /**
     * 按类型查询用户积分记录
     */
    @Select("SELECT * FROM points_record WHERE user_id = #{userId} AND type = #{type} ORDER BY create_time DESC")
    List<PointsRecord> selectByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);
}
