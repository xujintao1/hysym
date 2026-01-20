package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.OrderLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单日志Mapper
 */
@Mapper
public interface OrderLogMapper extends BaseMapper<OrderLog> {
    
    /**
     * 根据订单ID查询日志列表
     */
    @Select("SELECT * FROM order_log WHERE order_id = #{orderId} ORDER BY create_time DESC")
    List<OrderLog> selectByOrderId(Long orderId);
}
