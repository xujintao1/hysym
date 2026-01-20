package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Product;

import java.util.Map;

/**
 * 商品服务接口
 */
public interface IProductService extends IService<Product> {

    /**
     * 分页查询商品列表
     */
    Map<String, Object> getProductList(Integer page, Integer size, Long categoryId, Long brandId, String type, String keyword);

    /**
     * 根据类型获取商品列表
     */
    Map<String, Object> getProductsByType(String type, Integer page, Integer size);

    /**
     * 获取推荐商品
     */
    Map<String, Object> getRecommendProducts(Integer limit);

    /**
     * 获取热销商品
     */
    Map<String, Object> getHotProducts(Integer limit);

    /**
     * 更新商品库存
     */
    boolean updateStock(Long productId, Integer quantity, String operation);

    /**
     * 获取商品统计信息
     */
    Map<String, Object> getProductStatistics();

    /**
     * 获取商品排行
     */
    java.util.List<Map<String, Object>> getProductRanking(Integer limit);

    /**
     * 获取热销商品明细
     */
    java.util.List<Map<String, Object>> getHotProductsDetail(Integer limit);
}
