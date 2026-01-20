package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.Banner;

import java.util.List;

/**
 * 轮播图服务接口
 */
public interface IBannerService extends IService<Banner> {

    /**
     * 分页查询轮播图列表
     */
    Page<Banner> listBanners(int current, int size, String title, Integer status);

    /**
     * 获取启用的轮播图
     */
    List<Banner> getActiveBanners();

    /**
     * 更新轮播图状态
     */
    boolean updateStatus(Long id, Integer status);

    /**
     * 更新轮播图排序
     */
    boolean updateSortOrder(Long id, Integer sortOrder);

    /**
     * 批量更新排序
     */
    boolean batchUpdateSortOrder(List<Long> ids);
}
