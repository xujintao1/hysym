package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.OrderLogistics;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单物流Mapper接口
 */
@Mapper
public interface OrderLogisticsMapper extends BaseMapper<OrderLogistics> {
    // MyBatis-Plus提供基础CRUD
}
