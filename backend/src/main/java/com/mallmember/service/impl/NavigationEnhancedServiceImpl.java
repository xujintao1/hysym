package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mallmember.entity.NavigationClickLog;
import com.mallmember.entity.NavigationItem;
import com.mallmember.mapper.NavigationClickLogMapper;
import com.mallmember.mapper.NavigationItemMapper;
import com.mallmember.service.INavigationEnhancedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 导航增强服务实现类
 */
@Service
public class NavigationEnhancedServiceImpl implements INavigationEnhancedService {

    @Autowired
    private NavigationItemMapper navigationItemMapper;

    @Autowired
    private NavigationClickLogMapper clickLogMapper;

    @Override
    public List<Map<String, Object>> getNavigationTree(Boolean activeOnly) {
        QueryWrapper<NavigationItem> wrapper = new QueryWrapper<>();
        
        if (activeOnly) {
            wrapper.eq("status", 1);
        }
        
        wrapper.orderByAsc("sort_order");
        List<NavigationItem> items = navigationItemMapper.selectList(wrapper);

        // 转换为树形结构（目前是扁平结构，可根据需要扩展为多级）
        List<Map<String, Object>> tree = new ArrayList<>();
        for (NavigationItem item : items) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", item.getId());
            node.put("name", item.getName());
            node.put("icon", item.getIcon());
            node.put("type", item.getType());
            node.put("target", item.getTarget());
            node.put("badge", item.getBadge());
            node.put("sortOrder", item.getSortOrder());
            node.put("status", item.getStatus());
            node.put("children", new ArrayList<>()); // 预留子节点
            tree.add(node);
        }

        return tree;
    }

    @Override
    @Transactional
    public void batchUpdateSort(List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            return;
        }

        for (Map<String, Object> item : items) {
            Long id = Long.parseLong(item.get("id").toString());
            Integer sortOrder = Integer.parseInt(item.get("sortOrder").toString());

            NavigationItem navigation = navigationItemMapper.selectById(id);
            if (navigation != null) {
                navigation.setSortOrder(sortOrder);
                navigationItemMapper.updateById(navigation);
            }
        }
    }

    @Override
    public List<Map<String, Object>> getClickStatistics(LocalDate startDate, LocalDate endDate, Long navigationId) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(23, 59, 59);

        QueryWrapper<NavigationClickLog> wrapper = new QueryWrapper<>();
        wrapper.between("click_time", startTime, endTime);
        
        if (navigationId != null) {
            wrapper.eq("navigation_id", navigationId);
        }
        
        List<NavigationClickLog> logs = clickLogMapper.selectList(wrapper);

        // 按导航ID分组统计
        Map<Long, List<NavigationClickLog>> groupedLogs = logs.stream()
                .collect(Collectors.groupingBy(NavigationClickLog::getNavigationId));

        List<Map<String, Object>> statistics = new ArrayList<>();
        for (Map.Entry<Long, List<NavigationClickLog>> entry : groupedLogs.entrySet()) {
            Long navId = entry.getKey();
            List<NavigationClickLog> navLogs = entry.getValue();

            // 获取导航信息
            NavigationItem navigation = navigationItemMapper.selectById(navId);
            if (navigation == null) {
                continue;
            }

            Map<String, Object> stat = new HashMap<>();
            stat.put("navigationId", navId);
            stat.put("navigationName", navigation.getName());
            stat.put("clickCount", navLogs.size());
            
            // 去重用户数
            long uniqueUsers = navLogs.stream()
                    .map(NavigationClickLog::getUserId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .count();
            
            stat.put("uniqueUsers", uniqueUsers);
            
            // 平均每日点击
            long days = endDate.toEpochDay() - startDate.toEpochDay() + 1;
            double avgClicksPerDay = days > 0 ? (double) navLogs.size() / days : 0;
            stat.put("avgClicksPerDay", Math.round(avgClicksPerDay * 10) / 10.0);

            statistics.add(stat);
        }

        // 按点击次数降序排序
        statistics.sort((a, b) -> 
            Integer.compare((Integer) b.get("clickCount"), (Integer) a.get("clickCount"))
        );

        return statistics;
    }

    @Override
    @Async
    public void recordClick(Long navigationId, Long userId, String ipAddress) {
        NavigationClickLog log = new NavigationClickLog();
        log.setNavigationId(navigationId);
        log.setUserId(userId);
        log.setIpAddress(ipAddress);
        log.setClickTime(DateTimeUtil.now());
        
        clickLogMapper.insert(log);
    }

    @Override
    public List<Map<String, Object>> getHotNavigations(Integer limit, Integer days) {
        LocalDateTime startTime = DateTimeUtil.now().minusDays(days);

        QueryWrapper<NavigationClickLog> wrapper = new QueryWrapper<>();
        wrapper.ge("click_time", startTime);
        List<NavigationClickLog> logs = clickLogMapper.selectList(wrapper);

        // 按导航ID分组统计点击次数
        Map<Long, Long> clickCounts = logs.stream()
                .collect(Collectors.groupingBy(
                        NavigationClickLog::getNavigationId,
                        Collectors.counting()
                ));

        // 排序并限制数量
        List<Map.Entry<Long, Long>> sortedEntries = clickCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toList());

        // 组装返回结果
        List<Map<String, Object>> hotList = new ArrayList<>();
        int rank = 1;
        for (Map.Entry<Long, Long> entry : sortedEntries) {
            NavigationItem navigation = navigationItemMapper.selectById(entry.getKey());
            if (navigation != null) {
                Map<String, Object> hot = new HashMap<>();
                hot.put("rank", rank++);
                hot.put("navigationId", navigation.getId());
                hot.put("navigationName", navigation.getName());
                hot.put("icon", navigation.getIcon());
                hot.put("clickCount", entry.getValue());
                hot.put("badge", navigation.getBadge());
                hotList.add(hot);
            }
        }

        return hotList;
    }
}
