package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.ProductStock;

/**
 * 商品库存服务接口
 */
public interface IProductStockService extends IService<ProductStock> {

    /**
     * 根据商品ID查询库存
     */
    ProductStock getByProductId(Long productId);

    /**
     * 扣减库存
     */
    boolean decreaseStock(Long productId, Integer quantity);

    /**
     * 增加库存
     */
    boolean increaseStock(Long productId, Integer quantity);

    /**
     * 更新已售数量
     */
    boolean updateSoldQuantity(Long productId, Integer soldQuantity);

    /**
     * 初始化商品库存
     */
    boolean initProductStock(Long productId, Integer stockQuantity, Integer warningStock);

    /**
     * 检查库存是否充足
     */
    boolean checkStockSufficient(Long productId, Integer quantity);

    /**
     * 检查是否需要库存预警
     */
    boolean isStockWarning(Long productId);
}
