package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.ThemeTag;
import java.util.List;

/**
 * 主题标签Service接口
 */
public interface IThemeTagService extends IService<ThemeTag> {
    
    /**
     * 根据区域获取启用的标签列表
     * @param section 区域标识（anime, lifestyle, food等）
     * @return 标签列表
     */
    List<ThemeTag> getTagsBySection(String section);
}
