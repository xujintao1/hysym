package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.Brand;
import com.mallmember.mapper.BrandMapper;
import com.mallmember.service.IBrandService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 品牌服务实现类
 */
@Service
public class BrandServiceImpl extends ServiceImpl<BrandMapper, Brand> implements IBrandService {

    @Override
    public List<Brand> getActiveBrands() {
        QueryWrapper<Brand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByAsc("sort_order");
        return list(queryWrapper);
    }

    @Override
    public List<Brand> getFeaturedBrands(Integer limit) {
        QueryWrapper<Brand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByAsc("sort_order");
        if (limit != null && limit > 0) {
            queryWrapper.last("LIMIT " + limit);
        }
        return list(queryWrapper);
    }

    @Override
    public Map<String, Object> getBrandList(Integer page, Integer size, String keyword, Integer status) {
        Map<String, Object> result = new HashMap<>();
        
        IPage<Brand> pageInfo = new Page<>(page, size);
        QueryWrapper<Brand> queryWrapper = new QueryWrapper<>();
        
        // 过滤掉 "undefined" 字符串
        if (StringUtils.hasText(keyword) && !"undefined".equals(keyword)) {
            queryWrapper.like("brand_name", keyword);
        }
        // 按状态筛选
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByAsc("sort_order").orderByDesc("id");
        
        IPage<Brand> brandPage = page(pageInfo, queryWrapper);
        
        result.put("records", brandPage.getRecords());
        result.put("total", brandPage.getTotal());
        result.put("pages", brandPage.getPages());
        result.put("current", brandPage.getCurrent());
        result.put("size", brandPage.getSize());
        
        return result;
    }
}
