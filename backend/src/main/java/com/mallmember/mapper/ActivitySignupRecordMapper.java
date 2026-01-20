package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.ActivitySignupRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 活动报名记录Mapper接口
 */
@Mapper
public interface ActivitySignupRecordMapper extends BaseMapper<ActivitySignupRecord> {

    /**
     * 获取活动已报名人数
     */
    @Select("SELECT COUNT(*) FROM activity_signup_record WHERE activity_id = #{activityId} AND signup_status != 'cancelled'")
    int getSignupCount(Long activityId);
    
    /**
     * 检查用户是否已报名
     */
    @Select("SELECT COUNT(*) FROM activity_signup_record WHERE activity_id = #{activityId} AND user_id = #{userId} AND signup_status != 'cancelled'")
    int checkUserSignedUp(Long activityId, Long userId);
    
    /**
     * 根据券码查询报名记录（含活动信息）
     */
    @Select("SELECT r.*, p.title as activity_title " +
            "FROM activity_signup_record r " +
            "LEFT JOIN promotions p ON r.activity_id = p.id " +
            "WHERE r.voucher_code = #{voucherCode}")
    ActivitySignupRecord selectByVoucherCode(String voucherCode);
    
    /**
     * 统计核销员今日核销数量
     */
    @Select("SELECT COUNT(*) FROM activity_signup_record " +
            "WHERE checked_by = #{checkedBy} " +
            "AND is_checked_in = 1 " +
            "AND DATE(check_in_time) = CURDATE()")
    int countTodayCheckedIn(Long checkedBy);
}
