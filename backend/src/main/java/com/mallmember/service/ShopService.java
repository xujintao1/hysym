package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Shop;

import java.util.Map;

/**
 * 店铺服务接口
 */
public interface ShopService extends IService<Shop> {
    
    /**
     * 分页查询店铺
     */
    Page<Shop> getPageList(int current, int size, String shopName, String category, String floor, Integer status);
    
    /**
     * 获取营业中的店铺（小程序端）
     */
    java.util.List<Shop> getActiveShops();
    
    /**
     * 获取所有分类
     */
    java.util.List<String> getAllCategories();
    
    /**
     * 获取所有楼层
     */
    java.util.List<String> getAllFloors();
    
    /**
     * 删除前检查店铺关联数据
     * @param shopId 店铺ID
     * @return 检查结果，包含是否可删除、关联数据统计等
     */
    Map<String, Object> checkBeforeDelete(Long shopId);
    
    /**
     * 安全删除店铺（含关联数据处理）
     * @param shopId 店铺ID
     * @return 删除结果，包含处理的数据统计
     */
    Map<String, Object> deleteShopSafely(Long shopId);
}
