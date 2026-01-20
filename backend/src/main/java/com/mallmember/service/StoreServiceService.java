package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.StoreService;

import java.util.List;

/**
 * 门店服务服务接口
 */
public interface StoreServiceService extends IService<StoreService> {
    
    /**
     * 分页查询服务列表
     */
    Page<StoreService> getServicePage(Integer current, Integer size, Integer status);
    
    /**
     * 获取启用的服务列表
     */
    List<StoreService> getActiveServices();
    
    /**
     * 更新状态
     */
    boolean updateStatus(Long id, Integer status);
    
    /**
     * 批量更新排序
     */
    boolean updateSortBatch(List<StoreService> services);
    
    /**
     * 增加点击次数
     */
    boolean incrementClickCount(Long id);
}
