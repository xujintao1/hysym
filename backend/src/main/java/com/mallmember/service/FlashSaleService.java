package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.FlashSale;

import java.util.List;

/**
 * 限时特价服务接口
 */
public interface FlashSaleService extends IService<FlashSale> {
    
    /**
     * 分页查询特价列表
     */
    Page<FlashSale> getFlashSalePage(Integer current, Integer size, Integer status);
    
    /**
     * 获取进行中的特价商品
     */
    List<FlashSale> getActiveFlashSales();
    
    /**
     * 更新状态
     */
    boolean updateStatus(Long id, Integer status);
    
    /**
     * 增加销量
     */
    boolean incrementSoldCount(Long id, Integer quantity);
    
    /**
     * 检查库存
     */
    boolean checkStock(Long id, Integer quantity);
}
