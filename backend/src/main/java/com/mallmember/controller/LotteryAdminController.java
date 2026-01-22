package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.common.Result;
import com.mallmember.entity.LotteryConfig;
import com.mallmember.entity.LotteryPrize;
import com.mallmember.entity.LotteryRecord;
import com.mallmember.mapper.LotteryConfigMapper;
import com.mallmember.mapper.LotteryPrizeMapper;
import com.mallmember.mapper.LotteryRecordMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 抽奖后台管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/lottery/admin")
@Tag(name = "抽奖后台管理", description = "抽奖活动后台管理接口")
@CrossOrigin
public class LotteryAdminController {
    
    @Autowired
    private LotteryConfigMapper configMapper;
    
    @Autowired
    private LotteryPrizeMapper prizeMapper;
    
    @Autowired
    private LotteryRecordMapper recordMapper;
    
    /**
     * 获取所有活动列表
     */
    @GetMapping("/activities")
    @Operation(summary = "获取活动列表")
    public Result<List<Map<String, Object>>> getActivities() {
        LambdaQueryWrapper<LotteryConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(LotteryConfig::getStatus)
               .orderByDesc(LotteryConfig::getId);
        List<LotteryConfig> configs = configMapper.selectList(wrapper);
        
        // 添加奖品数量统计
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (LotteryConfig config : configs) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", config.getId());
            item.put("name", config.getName());
            item.put("description", config.getDescription());
            item.put("costPoints", config.getCostPoints());
            item.put("totalLimit", config.getTotalLimit());
            item.put("dailyLimit", config.getDailyLimit());
            item.put("status", config.getStatus());
            item.put("createdAt", config.getCreatedAt());
            
            // 统计奖品数量
            LambdaQueryWrapper<LotteryPrize> prizeWrapper = new LambdaQueryWrapper<>();
            prizeWrapper.eq(LotteryPrize::getLotteryId, config.getId());
            Long prizeCount = prizeMapper.selectCount(prizeWrapper);
            item.put("prizeCount", prizeCount);
            
            result.add(item);
        }
        
        return Result.success(result);
    }
    
    /**
     * 获取当前活动配置（兼容旧接口）
     */
    @GetMapping("/config")
    @Operation(summary = "获取活动配置")
    public Result<LotteryConfig> getConfig(@RequestParam(required = false) Long id) {
        if (id != null) {
            LotteryConfig config = configMapper.selectById(id);
            return Result.success(config);
        }
        // 获取启用的活动，如果没有则获取最新的
        LambdaQueryWrapper<LotteryConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryConfig::getStatus, 1).last("LIMIT 1");
        LotteryConfig config = configMapper.selectOne(wrapper);
        if (config == null) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(LotteryConfig::getId).last("LIMIT 1");
            config = configMapper.selectOne(wrapper);
        }
        return Result.success(config);
    }
    
    /**
     * 保存活动配置
     */
    @PostMapping("/config")
    @Operation(summary = "保存活动配置")
    public Result<String> saveConfig(@RequestBody LotteryConfig config) {
        config.setUpdatedAt(LocalDateTime.now());
        if (config.getId() != null) {
            configMapper.updateById(config);
        } else {
            config.setCreatedAt(LocalDateTime.now());
            // 新建活动默认不启用
            if (config.getStatus() == null) {
                config.setStatus(0);
            }
            configMapper.insert(config);
        }
        return Result.success("保存成功");
    }
    
    /**
     * 启用活动（同时停用其他活动）
     */
    @PutMapping("/activities/{id}/enable")
    @Operation(summary = "启用活动")
    public Result<String> enableActivity(@PathVariable Long id) {
        // 先停用所有活动
        LambdaQueryWrapper<LotteryConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryConfig::getStatus, 1);
        List<LotteryConfig> activeConfigs = configMapper.selectList(wrapper);
        for (LotteryConfig config : activeConfigs) {
            config.setStatus(0);
            config.setUpdatedAt(LocalDateTime.now());
            configMapper.updateById(config);
        }
        
        // 启用指定活动
        LotteryConfig config = configMapper.selectById(id);
        if (config == null) {
            return Result.error("活动不存在");
        }
        config.setStatus(1);
        config.setUpdatedAt(LocalDateTime.now());
        configMapper.updateById(config);
        
        return Result.success("启用成功");
    }
    
    /**
     * 停用活动
     */
    @PutMapping("/activities/{id}/disable")
    @Operation(summary = "停用活动")
    public Result<String> disableActivity(@PathVariable Long id) {
        LotteryConfig config = configMapper.selectById(id);
        if (config == null) {
            return Result.error("活动不存在");
        }
        config.setStatus(0);
        config.setUpdatedAt(LocalDateTime.now());
        configMapper.updateById(config);
        return Result.success("停用成功");
    }
    
    /**
     * 删除活动
     */
    @DeleteMapping("/activities/{id}")
    @Operation(summary = "删除活动")
    public Result<String> deleteActivity(@PathVariable Long id) {
        LotteryConfig config = configMapper.selectById(id);
        if (config == null) {
            return Result.error("活动不存在");
        }
        if (config.getStatus() == 1) {
            return Result.error("不能删除已启用的活动，请先停用");
        }
        
        // 删除关联的奖品
        LambdaQueryWrapper<LotteryPrize> prizeWrapper = new LambdaQueryWrapper<>();
        prizeWrapper.eq(LotteryPrize::getLotteryId, id);
        prizeMapper.delete(prizeWrapper);
        
        // 删除活动
        configMapper.deleteById(id);
        return Result.success("删除成功");
    }
    
    /**
     * 获取奖品列表（支持按活动ID筛选）
     */
    @GetMapping("/prizes")
    @Operation(summary = "获取奖品列表")
    public Result<List<LotteryPrize>> getPrizes(
            @RequestParam(required = false) Long lotteryId
    ) {
        LambdaQueryWrapper<LotteryPrize> wrapper = new LambdaQueryWrapper<>();
        if (lotteryId != null) {
            wrapper.eq(LotteryPrize::getLotteryId, lotteryId);
        }
        wrapper.orderByAsc(LotteryPrize::getSortOrder);
        List<LotteryPrize> list = prizeMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    /**
     * 添加奖品
     */
    @PostMapping("/prizes")
    @Operation(summary = "添加奖品")
    public Result<String> addPrize(@RequestBody LotteryPrize prize) {
        prize.setCreatedAt(LocalDateTime.now());
        prize.setUpdatedAt(LocalDateTime.now());
        prize.setUsedCount(0);
        prizeMapper.insert(prize);
        return Result.success("添加成功");
    }
    
    /**
     * 更新奖品
     */
    @PutMapping("/prizes/{id}")
    @Operation(summary = "更新奖品")
    public Result<String> updatePrize(@PathVariable Long id, @RequestBody LotteryPrize prize) {
        prize.setId(id);
        prize.setUpdatedAt(LocalDateTime.now());
        prizeMapper.updateById(prize);
        return Result.success("更新成功");
    }
    
    /**
     * 删除奖品
     */
    @DeleteMapping("/prizes/{id}")
    @Operation(summary = "删除奖品")
    public Result<String> deletePrize(@PathVariable Long id) {
        prizeMapper.deleteById(id);
        return Result.success("删除成功");
    }
    
    /**
     * 获取抽奖记录
     */
    @GetMapping("/records")
    @Operation(summary = "获取抽奖记录")
    public Result<Map<String, Object>> getRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long lotteryId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String prizeType
    ) {
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        
        // 按活动筛选
        if (lotteryId != null) {
            wrapper.eq(LotteryRecord::getLotteryId, lotteryId);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(LotteryRecord::getCreatedAt, LocalDate.parse(startDate).atStartOfDay());
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(LotteryRecord::getCreatedAt, LocalDate.parse(endDate).plusDays(1).atStartOfDay());
        }
        if (prizeType != null && !prizeType.isEmpty()) {
            if ("THANKS".equals(prizeType)) {
                wrapper.isNull(LotteryRecord::getPrizeType);
            } else {
                wrapper.eq(LotteryRecord::getPrizeType, prizeType);
            }
        }
        
        wrapper.orderByDesc(LotteryRecord::getCreatedAt);
        
        // 查询总数
        Long total = recordMapper.selectCount(wrapper);
        
        // 分页查询
        wrapper.last("LIMIT " + (page - 1) * size + ", " + size);
        List<LotteryRecord> list = recordMapper.selectList(wrapper);
        
        // 查询所有活动，用于关联名称
        List<LotteryConfig> allConfigs = configMapper.selectList(null);
        Map<Long, String> configNameMap = new HashMap<>();
        for (LotteryConfig config : allConfigs) {
            configNameMap.put(config.getId(), config.getName());
        }
        
        // 构建返回结果，添加活动名称
        List<Map<String, Object>> recordList = new java.util.ArrayList<>();
        for (LotteryRecord record : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", record.getId());
            item.put("lotteryId", record.getLotteryId());
            item.put("lotteryName", configNameMap.getOrDefault(record.getLotteryId(), "未知活动"));
            item.put("userId", record.getUserId());
            item.put("prizeId", record.getPrizeId());
            item.put("prizeName", record.getPrizeName());
            item.put("prizeType", record.getPrizeType());
            item.put("prizeValue", record.getPrizeValue());
            item.put("costPoints", record.getCostPoints());
            item.put("status", record.getStatus());
            item.put("createdAt", record.getCreatedAt());
            recordList.add(item);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", recordList);
        result.put("total", total);
        
        return Result.success(result);
    }
    
    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    @Operation(summary = "获取统计数据")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总抽奖次数
        Long totalDraws = recordMapper.selectCount(null);
        stats.put("totalDraws", totalDraws != null ? totalDraws : 0);
        
        // 中奖次数
        LambdaQueryWrapper<LotteryRecord> winWrapper = new LambdaQueryWrapper<>();
        winWrapper.isNotNull(LotteryRecord::getPrizeId);
        Long totalWins = recordMapper.selectCount(winWrapper);
        stats.put("totalWins", totalWins != null ? totalWins : 0);
        
        // 消耗积分
        // 简单计算：抽奖次数 * 默认消耗积分
        stats.put("totalPointsConsumed", (totalDraws != null ? totalDraws : 0) * 10);
        
        // 今日抽奖
        LambdaQueryWrapper<LotteryRecord> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(LotteryRecord::getCreatedAt, LocalDate.now().atStartOfDay());
        Long todayDraws = recordMapper.selectCount(todayWrapper);
        stats.put("todayDraws", todayDraws != null ? todayDraws : 0);
        
        return Result.success(stats);
    }
}
