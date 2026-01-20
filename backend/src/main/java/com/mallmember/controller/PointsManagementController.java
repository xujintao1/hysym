package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.dto.AdjustPointsDTO;
import com.mallmember.dto.PointsRuleDTO;
import com.mallmember.entity.PointsRecord;
import com.mallmember.entity.PointsRule;
import com.mallmember.service.PointsManagementService;
import com.mallmember.service.PointsService;
import com.mallmember.vo.PointsStatsVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 积分管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsManagementController {
    
    private final PointsManagementService pointsManagementService;
    private final PointsService pointsService;
    
    /**
     * 获取积分规则列表
     */
    @GetMapping("/rules")
    public Result<Page<PointsRule>> getRuleList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String ruleName,
            @RequestParam(required = false) String ruleType
    ) {
        Page<PointsRule> page = pointsManagementService.getRuleList(current, size, ruleName, ruleType);
        return Result.success(page);
    }
    
    /**
     * 获取积分规则详情
     */
    @GetMapping("/rules/{id}")
    public Result<PointsRule> getRuleById(@PathVariable Long id) {
        PointsRule rule = pointsManagementService.getRuleById(id);
        return Result.success(rule);
    }
    
    /**
     * 创建积分规则
     */
    @PostMapping("/rules")
    public Result<Long> createRule(@RequestBody @Valid PointsRuleDTO dto) {
        Long id = pointsManagementService.createRule(dto);
        return Result.success(id);
    }
    
    /**
     * 更新积分规则
     */
    @PutMapping("/rules/{id}")
    public Result<String> updateRule(@PathVariable Long id, @RequestBody @Valid PointsRuleDTO dto) {
        pointsManagementService.updateRule(id, dto);
        return Result.success("更新成功");
    }
    
    /**
     * 删除积分规则
     */
    @DeleteMapping("/rules/{id}")
    public Result<String> deleteRule(@PathVariable Long id) {
        pointsManagementService.deleteRule(id);
        return Result.success("删除成功");
    }
    
    /**
     * 切换规则状态
     */
    @PutMapping("/rules/{id}/status")
    public Result<String> toggleRuleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        pointsManagementService.toggleRuleStatus(id, status);
        return Result.success("状态更新成功");
    }
    
    /**
     * 获取积分统计
     */
    @GetMapping("/statistics")
    public Result<PointsStatsVO> getStatistics() {
        PointsStatsVO stats = pointsManagementService.getPointsStatistics();
        return Result.success(stats);
    }
    
    /**
     * 调整用户积分（增加或减少）
     */
    @PostMapping("/adjust")
    public Result<PointsRecord> adjustPoints(@RequestBody @Valid AdjustPointsDTO dto) {
        try {
            PointsRecord record;
            if (dto.getType() == 1) {
                // 增加积分
                record = pointsService.addPoints(
                    dto.getUserId(),
                    dto.getPoints(),
                    "MANUAL_ADD",
                    dto.getReason(),
                    null
                );
            } else if (dto.getType() == 2) {
                // 减少积分
                record = pointsService.deductPoints(
                    dto.getUserId(),
                    dto.getPoints(),
                    "MANUAL_DEDUCT",
                    dto.getReason()
                );
            } else {
                return Result.error("无效的类型，1=增加，2=减少");
            }
            log.info("积分调整成功: userId={}, points={}, type={}", dto.getUserId(), dto.getPoints(), dto.getType());
            return Result.success(record);
        } catch (Exception e) {
            log.error("积分调整失败", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 导出积分记录
     */
    @GetMapping("/records/export")
    public void exportPointsRecords(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer changeType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            jakarta.servlet.http.HttpServletResponse response
    ) {
        try {
            // 查询积分记录（使用pointsService获取记录）
            java.util.Map<String, Object> result = pointsService.getPointsRecords(null, 1, 10000);
            @SuppressWarnings("unchecked")
            java.util.List<PointsRecord> records = (java.util.List<PointsRecord>) result.get("records");
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=points_records_" + 
                java.time.LocalDate.now().toString() + ".xlsx");
            
            // 创建Excel
            org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.xssf.usermodel.XSSFSheet sheet = workbook.createSheet("积分记录");
            
            // 创建表头
            org.apache.poi.xssf.usermodel.XSSFRow headerRow = sheet.createRow(0);
            String[] headers = {"用户ID", "积分变动", "变动类型", "备注说明", "来源", "操作时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            
            // 填充数据
            int rowNum = 1;
            for (PointsRecord record : records) {
                org.apache.poi.xssf.usermodel.XSSFRow row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(record.getUserId() != null ? record.getUserId().toString() : "");
                row.createCell(1).setCellValue(record.getPoints() != null ? record.getPoints() : 0);
                row.createCell(2).setCellValue(record.getType() != null ? String.valueOf(record.getType()) : "");
                row.createCell(3).setCellValue(record.getRemark() != null ? record.getRemark() : "");
                row.createCell(4).setCellValue(record.getSource() != null ? record.getSource() : "");
                row.createCell(5).setCellValue(record.getCreateTime() != null ? 
                    record.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 输出
            workbook.write(response.getOutputStream());
            workbook.close();
        } catch (Exception e) {
            log.error("导出积分记录失败", e);
            try {
                response.setContentType("application/json");
                response.getWriter().write("{\"code\":500,\"message\":\"导出失败\"}");
            } catch (java.io.IOException ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }
}
