package com.mallmember.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.RentalInfo;

/**
 * 招租信息服务接口
 */
public interface RentalInfoService extends IService<RentalInfo> {
    
    /**
     * 后台发布招租
     */
    RentalInfo publish(RentalInfo rental, Long publisherId);
    
    /**
     * 后台更新招租
     */
    boolean updateRental(RentalInfo rental);
    
    /**
     * 上下架
     */
    boolean updateStatus(Long id, Integer status);
    
    /**
     * 后台招租列表
     */
    IPage<RentalInfo> getAdminPage(Integer status, String rentalType, String keyword, int page, int size);
    
    /**
     * 用户端招租列表（仅上架）
     */
    IPage<RentalInfo> getPublicPage(String rentalType, String keyword, int page, int size);
    
    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);
}
