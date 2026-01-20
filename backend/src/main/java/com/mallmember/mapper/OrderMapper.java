package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.Order;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    /**
     * 物理删除订单（绕过@TableLogic逻辑删除）
     * @param id 订单ID
     * @return 删除数量
     */
    @Delete("DELETE FROM `order` WHERE id = #{id}")
    int deleteByIdPhysically(Long id);
}
