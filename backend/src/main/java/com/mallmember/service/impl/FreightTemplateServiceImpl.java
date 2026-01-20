package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.FreightTemplate;
import com.mallmember.mapper.FreightTemplateMapper;
import com.mallmember.service.FreightTemplateService;
import org.springframework.stereotype.Service;

/**
 * 运费模板服务实现
 */
@Service
public class FreightTemplateServiceImpl extends ServiceImpl<FreightTemplateMapper, FreightTemplate> 
        implements FreightTemplateService {

    @Override
    public Page<FreightTemplate> getTemplatePage(Integer current, Integer size) {
        Page<FreightTemplate> page = new Page<>(current, size);
        LambdaQueryWrapper<FreightTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(FreightTemplate::getSortOrder);
        return this.page(page, wrapper);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        FreightTemplate template = new FreightTemplate();
        template.setId(id);
        template.setStatus(status);
        return this.updateById(template);
    }
}
