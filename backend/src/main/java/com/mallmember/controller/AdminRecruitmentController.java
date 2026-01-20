package com.mallmember.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mallmember.common.Result;
import com.mallmember.entity.JobRecruitment;
import com.mallmember.service.JobRecruitmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 招聘审核管理控制器（后台管理）
 */
@Tag(name = "招聘审核管理", description = "后台招聘审核接口")
@RestController
@RequestMapping("/api/admin/recruitment")
@RequiredArgsConstructor
public class AdminRecruitmentController {
    
    private final JobRecruitmentService recruitmentService;
    
    @Operation(summary = "招聘列表")
    @GetMapping
    public Result<IPage<JobRecruitment>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        IPage<JobRecruitment> result = recruitmentService.getAdminPage(status, keyword, page, size);
        return Result.success(result);
    }
    
    @Operation(summary = "招聘统计")
    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> statistics() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        // 总数
        long total = recruitmentService.count();
        // 待审核
        long pending = recruitmentService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<JobRecruitment>()
                .eq(JobRecruitment::getStatus, 0));
        // 已通过
        long approved = recruitmentService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<JobRecruitment>()
                .eq(JobRecruitment::getStatus, 1));
        // 已拒绝
        long rejected = recruitmentService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<JobRecruitment>()
                .eq(JobRecruitment::getStatus, 2));
        
        stats.put("total", total);
        stats.put("pending", pending);
        stats.put("approved", approved);
        stats.put("rejected", rejected);
        return Result.success(stats);
    }
    
    @Operation(summary = "招聘详情")
    @GetMapping("/{id}")
    public Result<JobRecruitment> detail(@PathVariable Long id) {
        JobRecruitment recruitment = recruitmentService.getById(id);
        return Result.success(recruitment);
    }
    
    @Operation(summary = "审核招聘")
    @PostMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody AuditDTO dto) {
        // TODO: 从登录信息获取审核人ID
        Long auditorId = 1L;
        
        boolean result = recruitmentService.audit(id, dto.getApproved(), dto.getRemark(), auditorId);
        return result ? Result.success() : Result.error("审核失败");
    }
    
    @Operation(summary = "删除招聘")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean result = recruitmentService.removeById(id);
        return result ? Result.success() : Result.error("删除失败");
    }
    
    @Data
    public static class AuditDTO {
        private Boolean approved;
        private String remark;
    }
}
