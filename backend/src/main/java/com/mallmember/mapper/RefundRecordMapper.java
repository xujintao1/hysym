package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.RefundRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 退款记录Mapper
 */
@Mapper
public interface RefundRecordMapper extends BaseMapper<RefundRecord> {
    
    /**
     * 根据退款流水号查询
     */
    @Select("SELECT * FROM refund_record WHERE refund_no = #{refundNo}")
    RefundRecord selectByRefundNo(String refundNo);
    
    /**
     * 根据订单ID查询退款记录列表
     */
    @Select("SELECT * FROM refund_record WHERE order_id = #{orderId} ORDER BY create_time DESC")
    List<RefundRecord> selectByOrderId(Long orderId);
}
