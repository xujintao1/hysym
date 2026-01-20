package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Product;
import com.mallmember.vo.ProductVO;

/**
 * 商品服务接口
 */
public interface ProductService extends IService<Product> {
    
    /**
     * 分页查询商品（带关联信息）
     */
    Page<ProductVO> getPageListWithVO(int current, int size, String productName, Long categoryId, Long brandId, Long shopId, Integer status);
    
    /**
     * 分页查询商品列表（带关联信息和审核状态筛选）
     */
    Page<ProductVO> getPageListWithVO(int current, int size, String productName, Long categoryId, Long brandId, Long shopId, Integer status, Integer auditStatus);
    
    /**
     * 分页查询商品（原方法，保持兼容）
     */
    Page<Product> getPageList(int current, int size, String productName, Long categoryId, Long brandId, Long shopId, Integer status);
    
    /**
     * 更新商品库存
     */
    boolean updateStock(Long productId, Integer quantity);
    
    /**
     * 增加商品销量
     */
    boolean increaseSales(Long productId, Integer quantity);
    
    /**
     * 获取推荐商品
     */
    Page<Product> getRecommendProducts(int current, int size);
    
    /**
     * 填充单个商品的活动价信息
     */
    void fillSingleProductActivityPrice(ProductVO productVO);
}
