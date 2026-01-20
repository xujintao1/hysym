package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.FreightTemplate;

/**
 * 运费模板服务接口
 */
public interface FreightTemplateService extends IService<FreightTemplate> {
    
    /**
     * 分页查询运费模板
     */
    Page<FreightTemplate> getTemplatePage(Integer current, Integer size);
    
    /**
     * 更新模板状态
     */
    boolean updateStatus(Long id, Integer status);
}
