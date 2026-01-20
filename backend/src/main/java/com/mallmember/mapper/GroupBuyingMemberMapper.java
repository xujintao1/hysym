package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.GroupBuyingMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 拼团成员 Mapper
 */
@Mapper
public interface GroupBuyingMemberMapper extends BaseMapper<GroupBuyingMember> {

    /**
     * 根据团ID查询成员列表
     */
    @Select("SELECT * FROM group_buying_member WHERE group_id = #{groupId} ORDER BY join_time ASC")
    List<GroupBuyingMember> selectByGroupId(@Param("groupId") String groupId);

    /**
     * 根据记录ID查询成员列表
     */
    @Select("SELECT * FROM group_buying_member WHERE record_id = #{recordId} ORDER BY join_time ASC")
    List<GroupBuyingMember> selectByRecordId(@Param("recordId") Long recordId);

    /**
     * 统计团内成员数量
     */
    @Select("SELECT COUNT(*) FROM group_buying_member WHERE group_id = #{groupId}")
    Integer countByGroupId(@Param("groupId") String groupId);
}
