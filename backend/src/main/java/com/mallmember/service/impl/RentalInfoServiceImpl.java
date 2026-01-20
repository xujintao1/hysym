package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.RentalInfo;
import com.mallmember.mapper.RentalInfoMapper;
import com.mallmember.service.RentalInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 招租信息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RentalInfoServiceImpl extends ServiceImpl<RentalInfoMapper, RentalInfo> 
        implements RentalInfoService {
    
    @Override
    @Transactional
    public RentalInfo publish(RentalInfo rental, Long publisherId) {
        rental.setPublisherId(publisherId);
        rental.setStatus(RentalInfo.STATUS_ONLINE);
        rental.setViewCount(0);
        rental.setCreatedAt(LocalDateTime.now());
        rental.setUpdatedAt(LocalDateTime.now());
        
        if (rental.getSortOrder() == null) {
            rental.setSortOrder(0);
        }
        
        this.save(rental);
        log.info("发布招租信息: {}", rental.getTitle());
        return rental;
    }
    
    @Override
    @Transactional
    public boolean updateRental(RentalInfo rental) {
        rental.setUpdatedAt(LocalDateTime.now());
        return this.updateById(rental);
    }
    
    @Override
    @Transactional
    public boolean updateStatus(Long id, Integer status) {
        UpdateWrapper<RentalInfo> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id)
               .set("status", status)
               .set("updated_at", LocalDateTime.now());
        
        return this.update(wrapper);
    }
    
    @Override
    public IPage<RentalInfo> getAdminPage(Integer status, String rentalType, String keyword, int page, int size) {
        QueryWrapper<RentalInfo> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        if (StringUtils.hasText(rentalType)) {
            wrapper.eq("rental_type", rentalType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword)
                             .or().like("address", keyword));
        }
        wrapper.orderByDesc("sort_order", "created_at");
        
        return this.page(new Page<>(page, size), wrapper);
    }
    
    @Override
    public IPage<RentalInfo> getPublicPage(String rentalType, String keyword, int page, int size) {
        QueryWrapper<RentalInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("status", RentalInfo.STATUS_ONLINE);
        
        if (StringUtils.hasText(rentalType)) {
            wrapper.eq("rental_type", rentalType);
        }
        // 关键词搜索（标题或地址）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword)
                             .or().like("address", keyword)
                             .or().like("description", keyword));
        }
        wrapper.orderByDesc("sort_order", "created_at");
        
        return this.page(new Page<>(page, size), wrapper);
    }
    
    @Override
    public void incrementViewCount(Long id) {
        UpdateWrapper<RentalInfo> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id)
               .setSql("view_count = view_count + 1");
        this.update(wrapper);
    }
}
