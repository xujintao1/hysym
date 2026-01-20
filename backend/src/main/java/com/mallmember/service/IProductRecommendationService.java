package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.ProductRecommendation;
import java.util.List;

/**
 * 商品推荐Service接口
 */
public interface IProductRecommendationService extends IService<ProductRecommendation> {
    
    /**
     * 根据位置获取启用的推荐商品列表
     * @param position 推荐位置
     * @return 推荐商品列表
     */
    List<ProductRecommendation> getRecommendationsByPosition(String position);
}
