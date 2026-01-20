package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.dto.ShopAuditDTO;
import com.mallmember.entity.Shop;
import com.mallmember.entity.ShopAuditLog;
import com.mallmember.service.ShopAuditService;
import com.mallmember.service.ShopService;
import com.mallmember.vo.ShopInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员-商户管理控制器
 */
@Slf4j
@Tag(name = "管理员-商户管理", description = "商户资料审核相关接口")
@RestController
@RequestMapping("/api/admin/shops")
@RequiredArgsConstructor
public class AdminShopController {

    private final ShopService shopService;
    private final ShopAuditService shopAuditService;
    private final com.mallmember.mapper.MemberUserMapper memberUserMapper;
    private final com.mallmember.mapper.MerchantStaffMapper merchantStaffMapper;
    private final com.mallmember.mapper.ShopApplyMapper shopApplyMapper;
    private final com.mallmember.mapper.ShopMapper shopMapper;

    /**
     * 获取商户列表
     */
    @Operation(summary = "获取商户列表")
    @GetMapping("/list")
    public Result<Page<Shop>> getShopList(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "审核状态：0-待审核，1-已通过，2-已拒绝") @RequestParam(required = false) Integer auditStatus,
            @Parameter(description = "营业状态：0-停业，1-营业") @RequestParam(required = false) Integer status,
            @Parameter(description = "分类") @RequestParam(required = false) String category,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<Shop> shopPage = new Page<>(page, pageSize);
        QueryWrapper<Shop> queryWrapper = new QueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like("shop_name", keyword);
        }

        if (auditStatus != null) {
            queryWrapper.eq("audit_status", auditStatus);
        }

        if (status != null) {
            queryWrapper.eq("status", status);
        }

        if (category != null && !category.trim().isEmpty()) {
            queryWrapper.eq("category", category);
        }

        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByDesc("create_time");

        Page<Shop> result = shopService.page(shopPage, queryWrapper);
        return Result.success(result);
    }

    /**
     * 获取商户详情（包含待审核变更）
     */
    @Operation(summary = "获取商户详情")
    @GetMapping("/{shopId}/detail")
    public Result<ShopInfoVO> getShopDetail(
            @Parameter(description = "店铺ID") @PathVariable Long shopId) {

        try {
            ShopInfoVO shopInfo = shopAuditService.getShopInfo(shopId);
            return Result.success(shopInfo);
        } catch (Exception e) {
            log.error("获取商户详情失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取待审核商户列表
     */
    @Operation(summary = "获取待审核商户列表")
    @GetMapping("/pending-audit")
    public Result<Page<ShopAuditLog>> getPendingAuditList(
            @Parameter(description = "审核类型：CREATE-新建，UPDATE-修改") @RequestParam(required = false) String auditType,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer pageSize) {

        try {
            Page<ShopAuditLog> result = shopAuditService.getPendingAuditList(auditType, page, pageSize);
            
            // 填充店铺名称等信息（包含已删除的店铺，用于审核历史查看）
            result.getRecords().forEach(auditLog -> {
                // 使用原生SQL方法绕过@TableLogic，查询包含已删除的店铺
                Shop shop = shopMapper.selectByIdIncludeDeleted(auditLog.getShopId());
                if (shop != null) {
                    auditLog.setShopName(shop.getShopName());
                }
            });
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("获取待审核列表失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 审核商户资料
     */
    @Operation(summary = "审核商户资料")
    @PostMapping("/audit")
    public Result<String> auditShop(@RequestBody ShopAuditDTO dto) {
        Long auditorId = UserContext.getUserId();

        try {
            shopAuditService.auditShop(dto, auditorId);
            
            String message = dto.getApproved() ? "审核通过" : "审核拒绝";
            log.info("商户审核操作 - shopId: {}, auditLogId: {}, approved: {}, auditorId: {}",
                    dto.getShopId(), dto.getAuditLogId(), dto.getApproved(), auditorId);
            
            return Result.success(message);
        } catch (Exception e) {
            log.error("审核商户失败", e);
            return Result.error("审核失败：" + e.getMessage());
        }
    }

    /**
     * 获取审核统计数据
     */
    @Operation(summary = "获取审核统计")
    @GetMapping("/audit-stats")
    public Result<Map<String, Object>> getAuditStats() {
        try {
            // 获取所有审核记录，然后在内存中统计（简化实现）
            Page<ShopAuditLog> allRecords = shopAuditService.getPendingAuditList(null, 1, 1000);
            
            long pendingCount = 0;
            long todayApprovedCount = 0;
            long todayRejectedCount = 0;
            
            java.time.LocalDate today = java.time.LocalDate.now();
            
            for (ShopAuditLog log : allRecords.getRecords()) {
                if (log.getAuditStatus() == 0) {
                    pendingCount++;
                } else if (log.getAuditStatus() == 1 && log.getAuditTime() != null &&
                           log.getAuditTime().toLocalDate().equals(today)) {
                    todayApprovedCount++;
                } else if (log.getAuditStatus() == 2 && log.getAuditTime() != null &&
                           log.getAuditTime().toLocalDate().equals(today)) {
                    todayRejectedCount++;
                }
            }
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("pendingCount", pendingCount);
            stats.put("todayApprovedCount", todayApprovedCount);
            stats.put("todayRejectedCount", todayRejectedCount);
            stats.put("totalCount", allRecords.getTotal());
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取审核统计失败", e);
            return Result.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 启用/禁用商户
     */
    @Operation(summary = "启用/禁用商户")
    @PutMapping("/{shopId}/status")
    public Result<String> updateShopStatus(
            @Parameter(description = "店铺ID") @PathVariable Long shopId,
            @Parameter(description = "状态：0-停业，1-营业") @RequestParam Integer status) {

        try {
            Shop shop = shopService.getById(shopId);
            if (shop == null) {
                return Result.error("商户不存在");
            }

            shop.setStatus(status);
            shopService.updateById(shop);

            String statusText = status == 1 ? "启用" : "禁用";
            log.info("商户状态变更 - shopId: {}, status: {}", shopId, statusText);

            return Result.success("商户已" + statusText);
        } catch (Exception e) {
            log.error("更新商户状态失败", e);
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 删除商户
     */
    @Operation(summary = "删除商户")
    @DeleteMapping("/{shopId}")
    public Result<String> deleteShop(
            @Parameter(description = "店铺ID") @PathVariable Long shopId) {

        try {
            Shop shop = shopService.getById(shopId);
            if (shop == null) {
                return Result.error("商户不存在");
            }

            // 1. 清除所有关联用户的 shop_id（将商户用户降级为普通用户）
            com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<com.mallmember.entity.MemberUser> updateWrapper = 
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<>();
            updateWrapper.eq(com.mallmember.entity.MemberUser::getShopId, shopId)
                         .set(com.mallmember.entity.MemberUser::getShopId, null);
            memberUserMapper.update(null, updateWrapper);
            log.info("已清除店铺关联用户的shopId - shopId: {}", shopId);

            // 2. 删除关联的申请记录（避免用户再次登录时仍显示已通过）
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.mallmember.entity.ShopApply> applyQueryWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            applyQueryWrapper.eq("shop_id", shopId).eq("status", 1); // 只删除已通过的申请
            shopApplyMapper.delete(applyQueryWrapper);
            log.info("已删除店铺的申请记录 - shopId: {}", shopId);

            // 3. 软删除店铺
            shopService.removeById(shopId);

            log.info("商户已删除 - shopId: {}", shopId);

            return Result.success("商户已删除");
        } catch (Exception e) {
            log.error("删除商户失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取店铺员工列表（管理后台用）
     */
    @Operation(summary = "获取店铺员工列表")
    @GetMapping("/{shopId}/staff")
    public Result<java.util.List<com.mallmember.entity.MerchantStaff>> getShopStaff(
            @Parameter(description = "店铺ID") @PathVariable Long shopId) {
        try {
            // 查询该店铺的所有员工（包括禁用的，用于后台管理显示）
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.mallmember.entity.MerchantStaff> wrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(com.mallmember.entity.MerchantStaff::getShopId, shopId)
                   .orderByAsc(com.mallmember.entity.MerchantStaff::getStatus)  // 先显示正常的，再显示禁用的
                   .orderByAsc(com.mallmember.entity.MerchantStaff::getRole);
            
            java.util.List<com.mallmember.entity.MerchantStaff> staffList = merchantStaffMapper.selectList(wrapper);
            
            // 填充用户信息
            for (com.mallmember.entity.MerchantStaff staff : staffList) {
                if (staff.getUserId() != null) {
                    com.mallmember.entity.MemberUser user = memberUserMapper.selectById(staff.getUserId());
                    if (user != null) {
                        staff.setUserInfo(user);
                        staff.setNickname(user.getNickname());
                        staff.setPhone(user.getPhone());
                    }
                }
            }
            
            return Result.success(staffList);
        } catch (Exception e) {
            log.error("获取店铺员工列表失败 - shopId: {}", shopId, e);
            return Result.error("获取员工列表失败");
        }
    }
    
    /**
     * 批量导入商户
     * 直接创建Shop记录（已审核通过状态），ownerUserId为空待认领
     */
    @Operation(summary = "批量导入商户")
    @PostMapping("/batch-import")
    public Result<Map<String, Object>> batchImportShops(
            @RequestBody java.util.List<com.mallmember.dto.ShopImportDTO> shops) {
        
        if (shops == null || shops.isEmpty()) {
            return Result.error("导入数据不能为空");
        }
        
        Long adminId = UserContext.getUserId();
        int successCount = 0;
        int failCount = 0;
        java.util.List<String> errors = new java.util.ArrayList<>();
        java.util.List<Long> createdShopIds = new java.util.ArrayList<>();
        
        for (int i = 0; i < shops.size(); i++) {
            com.mallmember.dto.ShopImportDTO dto = shops.get(i);
            try {
                // 验证必填字段
                if (dto.getShopName() == null || dto.getShopName().trim().isEmpty()) {
                    errors.add("第" + (i + 1) + "行：店铺名称不能为空");
                    failCount++;
                    continue;
                }
                if (dto.getContactPhone() == null || dto.getContactPhone().trim().isEmpty()) {
                    errors.add("第" + (i + 1) + "行：联系电话不能为空");
                    failCount++;
                    continue;
                }
                if (dto.getContactName() == null || dto.getContactName().trim().isEmpty()) {
                    errors.add("第" + (i + 1) + "行：负责人姓名不能为空");
                    failCount++;
                    continue;
                }
                
                // 店铺名称允许重复，已移除唯一性检查
                
                // 只创建ShopApply记录，不创建Shop
                // 商户补充图片后，后台审核通过时才创建Shop记录
                String detailLocation = dto.getDetailLocation() != null ? dto.getDetailLocation().trim() : "";
                String location = (dto.getFloor() != null ? dto.getFloor() : "") + " " + detailLocation;
                
                com.mallmember.entity.ShopApply apply = new com.mallmember.entity.ShopApply();
                apply.setUserId(0L);  // 管理员代录入，待商户认领
                apply.setShopName(dto.getShopName().trim());
                apply.setCategory(dto.getCategory());
                apply.setFloor(dto.getFloor());
                apply.setAddress(dto.getAddress());
                apply.setDetailLocation(detailLocation);
                apply.setLocation(location.trim());
                apply.setPhone(dto.getContactPhone().trim());
                apply.setContactName(dto.getContactName().trim());
                apply.setBusinessHours(dto.getBusinessHours());
                apply.setDescription(dto.getDescription());
                apply.setIdCard(dto.getIdCard());
                apply.setStatus(0);  // 待审核（等待商户补充图片）
                apply.setShopId(null);  // 审核通过后创建Shop并设置shopId
                // 图片字段为空，等待商户在小程序补充
                apply.setBusinessLicense(null);
                apply.setStorefrontImage(null);
                apply.setShopLogo(null);
                apply.setCreateTime(java.time.LocalDateTime.now());
                apply.setUpdateTime(java.time.LocalDateTime.now());
                
                shopApplyMapper.insert(apply);
                createdShopIds.add(apply.getId());  // 返回ShopApply的ID
                
                successCount++;
                log.info("批量导入商户申请成功 - applyId: {}, shopName: {}", apply.getId(), apply.getShopName());
                
            } catch (Exception e) {
                errors.add("第" + (i + 1) + "行：" + e.getMessage());
                failCount++;
                log.error("批量导入商户失败 - row: {}, shopName: {}", i + 1, dto.getShopName(), e);
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", shops.size());
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);
        result.put("createdShopIds", createdShopIds);
        
        log.info("批量导入商户完成 - total: {}, success: {}, fail: {}", shops.size(), successCount, failCount);
        
        return Result.success(result);
    }
    
    /**
     * 获取待认领店铺列表
     */
    @Operation(summary = "获取待认领店铺列表")
    @GetMapping("/unclaimed")
    public Result<java.util.List<Shop>> getUnclaimedShops() {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Shop> wrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.isNull("owner_user_id")
               .eq("deleted", 0)
               .eq("audit_status", 1)
               .orderByDesc("create_time");
        
        java.util.List<Shop> shops = shopMapper.selectList(wrapper);
        return Result.success(shops);
    }
    
    /**
     * 手动绑定店铺到用户
     */
    @Operation(summary = "手动绑定店铺到用户")
    @PostMapping("/{shopId}/bind-user/{userId}")
    public Result<Void> bindShopToUser(
            @PathVariable Long shopId,
            @PathVariable Long userId) {
        try {
            // 检查店铺是否存在
            Shop shop = shopMapper.selectById(shopId);
            if (shop == null) {
                return Result.error("店铺不存在");
            }
            if (shop.getOwnerUserId() != null) {
                return Result.error("该店铺已被认领");
            }
            
            // 检查用户是否存在
            com.mallmember.entity.MemberUser user = memberUserMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            if (user.getShopId() != null) {
                return Result.error("该用户已绑定其他店铺，请先解绑");
            }
            
            // 绑定
            shop.setOwnerUserId(userId);
            shopMapper.updateById(shop);
            
            user.setShopId(shopId);
            user.setRole("merchant_owner");
            memberUserMapper.updateById(user);
            
            // 创建merchant_staff记录
            com.mallmember.entity.MerchantStaff staff = new com.mallmember.entity.MerchantStaff();
            staff.setShopId(shopId);
            staff.setUserId(userId);
            staff.setRole("owner");
            staff.setStatus(1);
            staff.setJoinedAt(java.time.LocalDateTime.now());
            staff.setCreatedAt(java.time.LocalDateTime.now());
            merchantStaffMapper.insert(staff);
            
            log.info("手动绑定店铺成功 - shopId: {}, userId: {}", shopId, userId);
            return Result.success();
            
        } catch (Exception e) {
            log.error("绑定店铺失败 - shopId: {}, userId: {}", shopId, userId, e);
            return Result.error("绑定失败：" + e.getMessage());
        }
    }
}
