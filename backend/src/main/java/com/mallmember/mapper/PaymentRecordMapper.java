package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 支付记录Mapper
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
    
    /**
     * 根据支付流水号查询
     */
    @Select("SELECT * FROM payment_record WHERE payment_no = #{paymentNo}")
    PaymentRecord selectByPaymentNo(String paymentNo);
    
    /**
     * 根据订单ID查询
     */
    @Select("SELECT * FROM payment_record WHERE order_id = #{orderId} ORDER BY create_time DESC LIMIT 1")
    PaymentRecord selectByOrderId(Long orderId);
}
