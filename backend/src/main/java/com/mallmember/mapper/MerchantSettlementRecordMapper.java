package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.MerchantSettlementRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户结算明细Mapper
 */
@Mapper
public interface MerchantSettlementRecordMapper extends BaseMapper<MerchantSettlementRecord> {
    
    /**
     * 统计某店铺今日收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM merchant_settlement_record WHERE shop_id = #{shopId} AND record_type = 'INCOME' AND DATE(create_time) = CURDATE()")
    BigDecimal getTodayIncome(@Param("shopId") Long shopId);
    
    /**
     * 统计某店铺今日收入笔数
     */
    @Select("SELECT COUNT(*) FROM merchant_settlement_record WHERE shop_id = #{shopId} AND record_type = 'INCOME' AND DATE(create_time) = CURDATE()")
    int getTodayIncomeCount(@Param("shopId") Long shopId);
    
    /**
     * 统计某店铺本月收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM merchant_settlement_record WHERE shop_id = #{shopId} AND record_type = 'INCOME' AND DATE_FORMAT(create_time, '%Y-%m') = DATE_FORMAT(NOW(), '%Y-%m')")
    BigDecimal getMonthIncome(@Param("shopId") Long shopId);
    
    /**
     * 统计某店铺累计交易笔数
     */
    @Select("SELECT COUNT(*) FROM merchant_settlement_record WHERE shop_id = #{shopId} AND record_type = 'INCOME'")
    int getTotalIncomeCount(@Param("shopId") Long shopId);
    
    /**
     * 获取店铺结算记录列表
     */
    @Select("<script>" +
            "SELECT * FROM merchant_settlement_record WHERE shop_id = #{shopId} " +
            "<if test='recordType != null'> AND record_type = #{recordType} </if>" +
            "<if test='startDate != null'> AND DATE(create_time) >= #{startDate} </if>" +
            "<if test='endDate != null'> AND DATE(create_time) &lt;= #{endDate} </if>" +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    List<MerchantSettlementRecord> getRecordList(
            @Param("shopId") Long shopId,
            @Param("recordType") String recordType,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("offset") int offset,
            @Param("limit") int limit
    );
    
    /**
     * 统计店铺结算记录数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM merchant_settlement_record WHERE shop_id = #{shopId} " +
            "<if test='recordType != null'> AND record_type = #{recordType} </if>" +
            "<if test='startDate != null'> AND DATE(create_time) >= #{startDate} </if>" +
            "<if test='endDate != null'> AND DATE(create_time) &lt;= #{endDate} </if>" +
            "</script>")
    int countRecords(
            @Param("shopId") Long shopId,
            @Param("recordType") String recordType,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );
}
