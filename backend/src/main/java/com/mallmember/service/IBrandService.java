package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Brand;

import java.util.List;
import java.util.Map;

/**
 * 品牌服务接口
 */
public interface IBrandService extends IService<Brand> {

    /**
     * 获取所有启用的品牌列表
     */
    List<Brand> getActiveBrands();

    /**
     * 获取品牌精选列表（首页展示）
     */
    List<Brand> getFeaturedBrands(Integer limit);

    /**
     * 分页查询品牌列表
     */
    Map<String, Object> getBrandList(Integer page, Integer size, String keyword, Integer status);
}
