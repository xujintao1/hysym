package com.mallmember.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 导航增强服务接口
 */
public interface INavigationEnhancedService {

    /**
     * 获取导航树形结构
     * @param activeOnly 是否只返回启用的导航
     */
    List<Map<String, Object>> getNavigationTree(Boolean activeOnly);

    /**
     * 批量更新导航排序
     * @param items 排序项列表 [{id, sortOrder}, ...]
     */
    void batchUpdateSort(List<Map<String, Object>> items);

    /**
     * 获取导航点击统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param navigationId 导航ID（可选）
     */
    List<Map<String, Object>> getClickStatistics(LocalDate startDate, LocalDate endDate, Long navigationId);

    /**
     * 记录导航点击
     * @param navigationId 导航ID
     * @param userId 用户ID（可选）
     * @param ipAddress IP地址（可选）
     */
    void recordClick(Long navigationId, Long userId, String ipAddress);

    /**
     * 获取热门导航
     * @param limit 返回数量
     * @param days 统计天数
     */
    List<Map<String, Object>> getHotNavigations(Integer limit, Integer days);
}
