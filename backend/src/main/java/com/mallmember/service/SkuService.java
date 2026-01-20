package com.mallmember.service;

import com.mallmember.entity.ProductSku;
import java.util.List;

/**
 * SKU服务接口
 */
public interface SkuService {
    
    /**
     * 创建SKU
     */
    ProductSku createSku(ProductSku sku);
    
    /**
     * 更新SKU
     */
    ProductSku updateSku(ProductSku sku);
    
    /**
     * 删除SKU
     */
    void deleteSku(Long id);
    
    /**
     * 根据ID查询SKU
     */
    ProductSku getSkuById(Long id);
    
    /**
     * 根据商品ID查询SKU列表
     */
    List<ProductSku> getSkusByProductId(Long productId);
    
    /**
     * 增加库存
     */
    boolean increaseStock(Long skuId, Integer quantity);
    
    /**
     * 扣减库存（下单时调用）
     */
    boolean decreaseStock(Long skuId, Integer quantity);
    
    /**
     * 查询热销SKU
     */
    List<ProductSku> getTopSalesSku(int limit);
    
    /**
     * 上架SKU
     */
    void onShelfSku(Long id);
    
    /**
     * 下架SKU
     */
    void offShelfSku(Long id);
}
