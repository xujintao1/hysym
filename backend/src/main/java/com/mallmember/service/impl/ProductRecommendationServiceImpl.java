package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.ProductRecommendation;
import com.mallmember.mapper.ProductRecommendationMapper;
import com.mallmember.service.IProductRecommendationService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.List;

/**
 * 商品推荐Service实现类
 */
@Service
public class ProductRecommendationServiceImpl extends ServiceImpl<ProductRecommendationMapper, ProductRecommendation> 
    implements IProductRecommendationService {

    @Override
    public List<ProductRecommendation> getRecommendationsByPosition(String position) {
        QueryWrapper<ProductRecommendation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("position", position);
        queryWrapper.eq("status", 1);  // 只查询启用的
        
        // 时间范围过滤
        LocalDateTime now = DateTimeUtil.now();
        queryWrapper.and(wrapper -> wrapper
            .isNull("start_time")
            .or()
            .le("start_time", now)
        );
        queryWrapper.and(wrapper -> wrapper
            .isNull("end_time")
            .or()
            .ge("end_time", now)
        );
        
        queryWrapper.orderByDesc("sort_order");  // 按排序权重降序
        queryWrapper.orderByDesc("id");
        
        return list(queryWrapper);
    }
}
