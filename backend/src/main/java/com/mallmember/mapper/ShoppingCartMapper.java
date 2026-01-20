package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface ShoppingCartMapper extends BaseMapper<ShoppingCart> {
    
    /**
     * 根据用户ID获取购物车列表(包含商品信息)
     */
    List<ShoppingCart> selectCartWithProductByUserId(@Param("userId") Long userId);
    
    /**
     * 批量更新选中状态
     */
    int updateSelectedBatch(@Param("ids") List<Long> ids, @Param("selected") Integer selected);
    
    /**
     * 清空用户购物车
     */
    int deleteByUserId(@Param("userId") Long userId);
}
