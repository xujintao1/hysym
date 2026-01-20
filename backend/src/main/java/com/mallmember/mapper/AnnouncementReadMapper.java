package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.AnnouncementRead;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 公告阅读记录Mapper
 */
@Mapper
public interface AnnouncementReadMapper extends BaseMapper<AnnouncementRead> {
    
    /**
     * 查询用户已读的公告ID列表
     */
    @Select("SELECT announcement_id FROM announcement_read WHERE user_id = #{userId}")
    List<Long> selectReadAnnouncementIds(@Param("userId") Long userId);
    
    /**
     * 统计公告的已读人数
     */
    @Select("SELECT COUNT(DISTINCT user_id) FROM announcement_read WHERE announcement_id = #{announcementId}")
    Integer countReaders(@Param("announcementId") Long announcementId);
    
    /**
     * 统计用户未读公告数量
     */
    @Select("SELECT COUNT(*) FROM announcement a WHERE a.deleted = 0 AND a.status = 1 " +
            "AND NOT EXISTS (SELECT 1 FROM announcement_read ar WHERE ar.announcement_id = a.id AND ar.user_id = #{userId})")
    Integer countUnread(@Param("userId") Long userId);
}
