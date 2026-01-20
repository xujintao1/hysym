package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.SystemIcon;
import com.mallmember.mapper.SystemIconMapper;
import com.mallmember.service.SystemIconService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统图标Service实现类
 */
@Service
@Slf4j
public class SystemIconServiceImpl extends ServiceImpl<SystemIconMapper, SystemIcon> implements SystemIconService {

    @Override
    public List<SystemIcon> getAllActiveIcons() {
        LambdaQueryWrapper<SystemIcon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemIcon::getIsActive, 1)
               .orderByAsc(SystemIcon::getIconGroup)
               .orderByAsc(SystemIcon::getSortOrder);
        return list(wrapper);
    }

    @Override
    public List<SystemIcon> getIconsByGroup(String group) {
        LambdaQueryWrapper<SystemIcon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemIcon::getIconGroup, group)
               .eq(SystemIcon::getIsActive, 1)
               .orderByAsc(SystemIcon::getSortOrder);
        return list(wrapper);
    }

    @Override
    public Map<String, SystemIcon> getIconsMapByGroup(String group) {
        List<SystemIcon> icons = getIconsByGroup(group);
        return icons.stream()
                .collect(Collectors.toMap(SystemIcon::getIconKey, icon -> icon));
    }

    @Override
    public Map<String, List<SystemIcon>> getAllIconsGrouped() {
        List<SystemIcon> allIcons = getAllActiveIcons();
        return allIcons.stream()
                .collect(Collectors.groupingBy(SystemIcon::getIconGroup));
    }

    @Override
    public SystemIcon getByIconKey(String iconKey) {
        LambdaQueryWrapper<SystemIcon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemIcon::getIconKey, iconKey);
        return getOne(wrapper);
    }

    @Override
    public boolean updateIconUrl(String iconKey, String iconUrl) {
        LambdaUpdateWrapper<SystemIcon> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SystemIcon::getIconKey, iconKey)
               .set(SystemIcon::getIconUrl, iconUrl);
        return update(wrapper);
    }
}
