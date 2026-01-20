package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.ProductRecommendation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品推荐Mapper接口
 */
@Mapper
public interface ProductRecommendationMapper extends BaseMapper<ProductRecommendation> {
}
