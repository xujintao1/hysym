package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.common.Result;
import com.mallmember.entity.MerchantStaff;
import com.mallmember.mapper.MerchantStaffMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理后台-商户员工管理控制器
 */
@Slf4j
@Tag(name = "管理后台-商户员工管理", description = "商户员工统计和管理接口")
@RestController
@RequestMapping("/api/admin/merchant-staff")
@RequiredArgsConstructor
public class AdminMerchantStaffController {

    private final MerchantStaffMapper staffMapper;

    /**
     * 获取商户员工统计数据
     */
    @Operation(summary = "获取商户员工统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStaffStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计所有有效员工（status=1）
        LambdaQueryWrapper<MerchantStaff> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(MerchantStaff::getStatus, 1);
        long total = staffMapper.selectCount(totalWrapper);
        stats.put("total", total);
        
        // 统计店主数量
        LambdaQueryWrapper<MerchantStaff> ownerWrapper = new LambdaQueryWrapper<>();
        ownerWrapper.eq(MerchantStaff::getStatus, 1)
                    .eq(MerchantStaff::getRole, "owner");
        long owners = staffMapper.selectCount(ownerWrapper);
        stats.put("owners", owners);
        
        // 统计管理员数量
        LambdaQueryWrapper<MerchantStaff> managerWrapper = new LambdaQueryWrapper<>();
        managerWrapper.eq(MerchantStaff::getStatus, 1)
                      .eq(MerchantStaff::getRole, "manager");
        long managers = staffMapper.selectCount(managerWrapper);
        stats.put("managers", managers);
        
        // 统计店员数量
        LambdaQueryWrapper<MerchantStaff> staffWrapper = new LambdaQueryWrapper<>();
        staffWrapper.eq(MerchantStaff::getStatus, 1)
                    .eq(MerchantStaff::getRole, "staff");
        long staff = staffMapper.selectCount(staffWrapper);
        stats.put("staff", staff);
        
        return Result.success(stats);
    }
}
