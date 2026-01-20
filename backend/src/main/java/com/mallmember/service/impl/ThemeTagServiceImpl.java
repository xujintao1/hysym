package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.ThemeTag;
import com.mallmember.mapper.ThemeTagMapper;
import com.mallmember.service.IThemeTagService;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 主题标签Service实现类
 */
@Service
public class ThemeTagServiceImpl extends ServiceImpl<ThemeTagMapper, ThemeTag> implements IThemeTagService {

    @Override
    public List<ThemeTag> getTagsBySection(String section) {
        QueryWrapper<ThemeTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("section", section);
        queryWrapper.eq("status", 1);  // 只查询启用的标签
        queryWrapper.orderByDesc("sort_order");  // 按排序权重降序
        queryWrapper.orderByAsc("id");
        return list(queryWrapper);
    }
}
