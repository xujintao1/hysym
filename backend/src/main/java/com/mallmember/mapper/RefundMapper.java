package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.Refund;
import org.apache.ibatis.annotations.Mapper;

/**
 * 退款Mapper接口
 */
@Mapper
public interface RefundMapper extends BaseMapper<Refund> {
    // MyBatis-Plus提供基础CRUD
}
