package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.ProductStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品库存数据访问层
 */
@Mapper
public interface ProductStockMapper extends BaseMapper<ProductStock> {

    /**
     * 根据商品ID查询库存
     */
    ProductStock selectByProductId(@Param("productId") Long productId);

    /**
     * 扣减库存
     */
    int decreaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 增加库存
     */
    int increaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 更新已售数量
     */
    int updateSoldQuantity(@Param("productId") Long productId, @Param("soldQuantity") Integer soldQuantity);
}
