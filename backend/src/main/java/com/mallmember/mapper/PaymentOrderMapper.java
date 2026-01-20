package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.PaymentOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 支付订单Mapper
 * 映射到payment_record表
 */
@Mapper
public interface PaymentOrderMapper extends BaseMapper<PaymentOrder> {

    /**
     * 根据支付订单号查询
     */
    @Select("SELECT id, payment_no, user_id, business_type, business_id, " +
            "payment_amount AS amount, payment_type, payment_status, description, " +
            "openid, transaction_id, payment_time, refund_amount, refund_time, " +
            "refund_reason, refund_id, remark, create_time, update_time " +
            "FROM payment_record WHERE payment_no = #{paymentNo}")
    PaymentOrder selectByPaymentNo(@Param("paymentNo") String paymentNo);

    /**
     * 根据微信交易号查询
     */
    @Select("SELECT * FROM payment_record WHERE transaction_id = #{transactionId}")
    PaymentOrder selectByTransactionId(@Param("transactionId") String transactionId);

    /**
     * 根据业务类型和业务ID查询
     */
    @Select("SELECT * FROM payment_record WHERE business_type = #{businessType} AND business_id = #{businessId} ORDER BY id DESC LIMIT 1")
    PaymentOrder selectByBusiness(@Param("businessType") String businessType, @Param("businessId") Long businessId);
}
