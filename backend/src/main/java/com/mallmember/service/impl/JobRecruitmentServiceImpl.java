package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.JobRecruitment;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.JobRecruitmentMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.service.JobRecruitmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 店员招聘服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobRecruitmentServiceImpl extends ServiceImpl<JobRecruitmentMapper, JobRecruitment> 
        implements JobRecruitmentService {
    
    private final ShopMapper shopMapper;
    
    @Override
    @Transactional
    public JobRecruitment publish(Long shopId, JobRecruitment recruitment) {
        // 获取店铺信息
        Shop shop = shopMapper.selectById(shopId);
        if (shop == null) {
            throw new RuntimeException("店铺不存在");
        }
        
        recruitment.setShopId(shopId);
        recruitment.setShopName(shop.getShopName());
        recruitment.setStatus(JobRecruitment.STATUS_PENDING);
        recruitment.setViewCount(0);
        recruitment.setCreatedAt(LocalDateTime.now());
        recruitment.setUpdatedAt(LocalDateTime.now());
        
        this.save(recruitment);
        log.info("商户 {} 发布招聘: {}", shopId, recruitment.getTitle());
        return recruitment;
    }
    
    @Override
    @Transactional
    public boolean updateByMerchant(Long shopId, JobRecruitment recruitment) {
        JobRecruitment existing = this.getById(recruitment.getId());
        if (existing == null || !existing.getShopId().equals(shopId)) {
            throw new RuntimeException("招聘信息不存在或无权限");
        }
        
        // 重新提交审核
        recruitment.setStatus(JobRecruitment.STATUS_PENDING);
        recruitment.setUpdatedAt(LocalDateTime.now());
        recruitment.setAuditRemark(null);
        recruitment.setAuditTime(null);
        
        return this.updateById(recruitment);
    }
    
    @Override
    @Transactional
    public boolean offlineByMerchant(Long shopId, Long id) {
        JobRecruitment existing = this.getById(id);
        if (existing == null || !existing.getShopId().equals(shopId)) {
            throw new RuntimeException("招聘信息不存在或无权限");
        }
        
        UpdateWrapper<JobRecruitment> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id)
               .set("status", JobRecruitment.STATUS_OFFLINE)
               .set("updated_at", LocalDateTime.now());
        
        return this.update(wrapper);
    }
    
    @Override
    public IPage<JobRecruitment> getMerchantPage(Long shopId, Integer status, int page, int size) {
        QueryWrapper<JobRecruitment> wrapper = new QueryWrapper<>();
        wrapper.eq("shop_id", shopId);
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("created_at");
        
        return this.page(new Page<>(page, size), wrapper);
    }
    
    @Override
    @Transactional
    public boolean audit(Long id, boolean approved, String remark, Long auditorId) {
        UpdateWrapper<JobRecruitment> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id)
               .set("status", approved ? JobRecruitment.STATUS_APPROVED : JobRecruitment.STATUS_REJECTED)
               .set("audit_remark", remark)
               .set("audit_time", LocalDateTime.now())
               .set("auditor_id", auditorId)
               .set("updated_at", LocalDateTime.now());
        
        boolean result = this.update(wrapper);
        log.info("审核招聘 {}: {}, remark: {}", id, approved ? "通过" : "拒绝", remark);
        return result;
    }
    
    @Override
    public IPage<JobRecruitment> getAdminPage(Integer status, String keyword, int page, int size) {
        QueryWrapper<JobRecruitment> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword)
                             .or().like("shop_name", keyword));
        }
        wrapper.orderByDesc("created_at");
        
        return this.page(new Page<>(page, size), wrapper);
    }
    
    @Override
    public IPage<JobRecruitment> getPublicPage(Long shopId, String jobType, String keyword, int page, int size) {
        QueryWrapper<JobRecruitment> wrapper = new QueryWrapper<>();
        wrapper.eq("status", JobRecruitment.STATUS_APPROVED);
        
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (StringUtils.hasText(jobType)) {
            wrapper.eq("job_type", jobType);
        }
        // 关键词搜索（标题或职位描述）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword)
                             .or().like("description", keyword)
                             .or().like("shop_name", keyword));
        }
        
        // 过滤已过期的
        wrapper.and(w -> w.isNull("expire_time").or().gt("expire_time", LocalDateTime.now()));
        wrapper.orderByDesc("created_at");
        
        IPage<JobRecruitment> resultPage = this.page(new Page<>(page, size), wrapper);
        
        // ✅ 补充店铺logo信息
        for (JobRecruitment recruitment : resultPage.getRecords()) {
            if (recruitment.getShopId() != null) {
                Shop shop = shopMapper.selectById(recruitment.getShopId());
                if (shop != null) {
                    recruitment.setShopLogo(shop.getShopLogo());
                }
            }
        }
        
        return resultPage;
    }
    
    @Override
    public void incrementViewCount(Long id) {
        UpdateWrapper<JobRecruitment> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id)
               .setSql("view_count = view_count + 1");
        this.update(wrapper);
    }
}
