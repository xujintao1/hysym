package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.Banner;
import com.mallmember.mapper.BannerMapper;
import com.mallmember.service.IBannerService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 轮播图服务实现类
 */
@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements IBannerService {

    @Override
    public Page<Banner> listBanners(int current, int size, String title, Integer status) {
        Page<Banner> page = new Page<>(current, size);
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        
        // 过滤已删除的轮播图
        wrapper.and(w -> w.isNull(Banner::getDeleted).or().eq(Banner::getDeleted, 0));
        
        if (StringUtils.hasText(title)) {
            wrapper.like(Banner::getTitle, title);
        }
        
        if (status != null) {
            wrapper.eq(Banner::getStatus, status);
        }
        
        wrapper.orderByAsc(Banner::getSortOrder);
        wrapper.orderByDesc(Banner::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public List<Banner> getActiveBanners() {
        return baseMapper.selectActiveBanners();
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        return baseMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean updateSortOrder(Long id, Integer sortOrder) {
        return baseMapper.updateSortOrder(id, sortOrder) > 0;
    }

    @Override
    public boolean batchUpdateSortOrder(List<Long> ids) {
        for (int i = 0; i < ids.size(); i++) {
            baseMapper.updateSortOrder(ids.get(i), i + 1);
        }
        return true;
    }
}
