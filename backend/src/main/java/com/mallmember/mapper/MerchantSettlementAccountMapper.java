package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.MerchantSettlementAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

/**
 * 商户结算账户Mapper
 */
@Mapper
public interface MerchantSettlementAccountMapper extends BaseMapper<MerchantSettlementAccount> {
    
    /**
     * 根据店铺ID获取结算账户
     */
    @Select("SELECT * FROM merchant_settlement_account WHERE shop_id = #{shopId}")
    MerchantSettlementAccount getByShopId(@Param("shopId") Long shopId);
    
    /**
     * 增加可提现余额和累计收入
     */
    @Update("UPDATE merchant_settlement_account SET balance = balance + #{amount}, total_income = total_income + #{amount}, update_time = NOW() WHERE shop_id = #{shopId}")
    int increaseBalance(@Param("shopId") Long shopId, @Param("amount") BigDecimal amount);
    
    /**
     * 减少可提现余额（提现时）
     */
    @Update("UPDATE merchant_settlement_account SET balance = balance - #{amount}, frozen_balance = frozen_balance + #{amount}, update_time = NOW() WHERE shop_id = #{shopId} AND balance >= #{amount}")
    int freezeBalance(@Param("shopId") Long shopId, @Param("amount") BigDecimal amount);
    
    /**
     * 提现成功：减少冻结金额，增加已提现金额
     */
    @Update("UPDATE merchant_settlement_account SET frozen_balance = frozen_balance - #{amount}, total_withdrawn = total_withdrawn + #{amount}, update_time = NOW() WHERE shop_id = #{shopId}")
    int withdrawSuccess(@Param("shopId") Long shopId, @Param("amount") BigDecimal amount);
    
    /**
     * 提现失败：解冻金额
     */
    @Update("UPDATE merchant_settlement_account SET balance = balance + #{amount}, frozen_balance = frozen_balance - #{amount}, update_time = NOW() WHERE shop_id = #{shopId}")
    int withdrawFailed(@Param("shopId") Long shopId, @Param("amount") BigDecimal amount);
    
    /**
     * 退款扣减（用户退款时从商户待结算中扣除）
     */
    @Update("UPDATE merchant_settlement_account SET balance = balance - #{amount}, total_income = total_income - #{amount}, update_time = NOW() WHERE shop_id = #{shopId} AND balance >= #{amount}")
    int deductForRefund(@Param("shopId") Long shopId, @Param("amount") BigDecimal amount);
}
