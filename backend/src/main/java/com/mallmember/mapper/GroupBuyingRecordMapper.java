package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.GroupBuyingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 拼团记录 Mapper
 */
@Mapper
public interface GroupBuyingRecordMapper extends BaseMapper<GroupBuyingRecord> {

    /**
     * 根据活动ID查询拼团记录列表
     */
    @Select("SELECT * FROM group_buying_record WHERE activity_id = #{activityId} ORDER BY create_time DESC")
    List<GroupBuyingRecord> selectByActivityId(@Param("activityId") Long activityId);

    /**
     * 根据状态查询拼团记录数量
     */
    @Select("SELECT COUNT(*) FROM group_buying_record WHERE activity_id = #{activityId} AND status = #{status}")
    Integer countByActivityIdAndStatus(@Param("activityId") Long activityId, @Param("status") String status);
}
