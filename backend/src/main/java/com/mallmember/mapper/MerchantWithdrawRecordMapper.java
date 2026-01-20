package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.MerchantWithdrawRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户提现记录Mapper
 */
@Mapper
public interface MerchantWithdrawRecordMapper extends BaseMapper<MerchantWithdrawRecord> {
    
    /**
     * 根据提现单号查询
     */
    @Select("SELECT * FROM merchant_withdraw_record WHERE withdraw_no = #{withdrawNo}")
    MerchantWithdrawRecord getByWithdrawNo(@Param("withdrawNo") String withdrawNo);
    
    /**
     * 获取店铺提现记录列表
     */
    @Select("<script>" +
            "SELECT * FROM merchant_withdraw_record WHERE shop_id = #{shopId} " +
            "<if test='status != null'> AND status = #{status} </if>" +
            "ORDER BY apply_time DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    List<MerchantWithdrawRecord> getRecordList(
            @Param("shopId") Long shopId,
            @Param("status") Integer status,
            @Param("offset") int offset,
            @Param("limit") int limit
    );
    
    /**
     * 统计店铺累计提现金额
     */
    @Select("SELECT COALESCE(SUM(actual_amount), 0) FROM merchant_withdraw_record WHERE shop_id = #{shopId} AND status = 2")
    BigDecimal getTotalWithdrawn(@Param("shopId") Long shopId);
    
    /**
     * 统计处理中的提现金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM merchant_withdraw_record WHERE shop_id = #{shopId} AND status IN (0, 1)")
    BigDecimal getPendingAmount(@Param("shopId") Long shopId);
}
