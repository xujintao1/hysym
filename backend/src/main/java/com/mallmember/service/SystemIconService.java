package com.mallmember.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.SystemIcon;

import java.util.List;
import java.util.Map;

/**
 * 系统图标Service接口
 */
public interface SystemIconService extends IService<SystemIcon> {

    /**
     * 获取所有启用的图标配置
     */
    List<SystemIcon> getAllActiveIcons();

    /**
     * 按分组获取图标配置
     */
    List<SystemIcon> getIconsByGroup(String group);

    /**
     * 按分组获取图标配置（Map形式，key为iconKey）
     */
    Map<String, SystemIcon> getIconsMapByGroup(String group);

    /**
     * 获取所有图标配置（按分组整理）
     */
    Map<String, List<SystemIcon>> getAllIconsGrouped();

    /**
     * 根据iconKey获取图标
     */
    SystemIcon getByIconKey(String iconKey);

    /**
     * 更新图标URL
     */
    boolean updateIconUrl(String iconKey, String iconUrl);
}
