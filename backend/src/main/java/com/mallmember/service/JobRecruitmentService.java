package com.mallmember.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.JobRecruitment;

/**
 * 店员招聘服务接口
 */
public interface JobRecruitmentService extends IService<JobRecruitment> {
    
    /**
     * 商户发布招聘
     */
    JobRecruitment publish(Long shopId, JobRecruitment recruitment);
    
    /**
     * 商户更新招聘
     */
    boolean updateByMerchant(Long shopId, JobRecruitment recruitment);
    
    /**
     * 商户下架招聘
     */
    boolean offlineByMerchant(Long shopId, Long id);
    
    /**
     * 商户的招聘列表
     */
    IPage<JobRecruitment> getMerchantPage(Long shopId, Integer status, int page, int size);
    
    /**
     * 后台审核
     */
    boolean audit(Long id, boolean approved, String remark, Long auditorId);
    
    /**
     * 后台招聘列表
     */
    IPage<JobRecruitment> getAdminPage(Integer status, String keyword, int page, int size);
    
    /**
     * 用户端招聘列表（仅已通过）
     */
    IPage<JobRecruitment> getPublicPage(Long shopId, String jobType, String keyword, int page, int size);
    
    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);
}
