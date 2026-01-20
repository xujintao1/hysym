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
     * 获取当前活动配置
     */
    @GetMapping("/config")
    @Operation(summary = "获取活动配置")
    public Result<LotteryConfig> getConfig() {
        LambdaQueryWrapper<LotteryConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(LotteryConfig::getId).last("LIMIT 1");
        LotteryConfig config = configMapper.selectOne(wrapper);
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
            configMapper.insert(config);
        }
        return Result.success("保存成功");
    }
    
    /**
     * 获取奖品列表
     */
    @GetMapping("/prizes")
    @Operation(summary = "获取奖品列表")
    public Result<List<LotteryPrize>> getPrizes() {
        LambdaQueryWrapper<LotteryPrize> wrapper = new LambdaQueryWrapper<>();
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
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String prizeType
    ) {
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        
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
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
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
