package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.entity.Shop;
import com.mallmember.entity.ShopApply;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.ShopApplyMapper;
import com.mallmember.mapper.ShopMapper;
import com.mallmember.mapper.MemberUserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import com.mallmember.entity.MerchantStaff;
import com.mallmember.mapper.MerchantStaffMapper;

/**
 * 商户入驻申请管理控制器（后台）
 */
@Slf4j
@Tag(name = "商户入驻审核", description = "后台管理-商户入驻申请审核")
@RestController
@RequestMapping("/api/admin/shop-apply")
@RequiredArgsConstructor
public class ShopApplyController {
    
    private final ShopApplyMapper shopApplyMapper;
    private final ShopMapper shopMapper;
    private final MemberUserMapper memberUserMapper;
    private final MerchantStaffMapper merchantStaffMapper;
    
    /**
     * 获取申请列表
     */
    @Operation(summary = "获取入驻申请列表")
    @GetMapping("/list")
    public Result<Page<ShopApply>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "店铺名称") @RequestParam(required = false) String shopName) {
        
        Page<ShopApply> pageParam = new Page<>(page, pageSize);
        QueryWrapper<ShopApply> queryWrapper = new QueryWrapper<>();
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        if (shopName != null && !shopName.trim().isEmpty()) {
            queryWrapper.like("shop_name", shopName);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        Page<ShopApply> result = shopApplyMapper.selectPage(pageParam, queryWrapper);
        return Result.success(result);
    }
    
    /**
     * 获取统计数据
     */
    @Operation(summary = "获取申请统计")
    @GetMapping("/stats")
    public Result<Map<String, Long>> stats() {
        Map<String, Long> stats = new HashMap<>();
        
        // 待审核
        QueryWrapper<ShopApply> pendingQuery = new QueryWrapper<>();
        pendingQuery.eq("status", 0);
        stats.put("pending", shopApplyMapper.selectCount(pendingQuery));
        
        // 已通过
        QueryWrapper<ShopApply> approvedQuery = new QueryWrapper<>();
        approvedQuery.eq("status", 1);
        stats.put("approved", shopApplyMapper.selectCount(approvedQuery));
        
        // 已拒绝
        QueryWrapper<ShopApply> rejectedQuery = new QueryWrapper<>();
        rejectedQuery.eq("status", 2);
        stats.put("rejected", shopApplyMapper.selectCount(rejectedQuery));
        
        // 已解除
        QueryWrapper<ShopApply> removedQuery = new QueryWrapper<>();
        removedQuery.eq("status", 3);
        stats.put("removed", shopApplyMapper.selectCount(removedQuery));
        
        return Result.success(stats);
    }
    
    /**
     * 获取申请详情
     */
    @Operation(summary = "获取申请详情")
    @GetMapping("/{id}")
    public Result<ShopApply> detail(@PathVariable Long id) {
        ShopApply apply = shopApplyMapper.selectById(id);
        if (apply == null) {
            return Result.error("申请不存在");
        }
        return Result.success(apply);
    }
    
    /**
     * 审核通过
     */
    @Operation(summary = "审核通过")
    @PostMapping("/{id}/approve")
    @Transactional
    public Result<String> approve(@PathVariable Long id) {
        ShopApply apply = shopApplyMapper.selectById(id);
        if (apply == null) {
            return Result.error("申请不存在");
        }
        
        if (apply.getStatus() != 0) {
            return Result.error("该申请已处理");
        }
        
        // 1. 创建店铺
        Shop shop = new Shop();
        shop.setShopName(apply.getShopName());
        shop.setShopDesc(apply.getDescription());
        // 优先使用店铺Logo，如果没有则用门头照
        shop.setShopLogo(apply.getShopLogo() != null ? apply.getShopLogo() : apply.getStorefrontImage());
        
        // 地址相关字段
        shop.setFloor(apply.getFloor());
        shop.setAddress(apply.getAddress());
        shop.setLocation(apply.getDetailLocation());
        shop.setContactPhone(apply.getPhone());
        shop.setCategory(apply.getCategory());
        // 🔧 修复：同时复制分类ID（需要类型转换 Integer -> Long）
        if (apply.getCategoryId() != null) {
            shop.setCategoryId(apply.getCategoryId().longValue());
        }
        shop.setBusinessHours(apply.getBusinessHours());
        
        // 复制商户资质信息
        shop.setBusinessLicense(apply.getBusinessLicense());
        shop.setStorefrontImage(apply.getStorefrontImage());
        shop.setContactName(apply.getContactName());
        shop.setIdCard(apply.getIdCard());
        
        // 判断是否是管理员批量导入（userId=0）
        boolean isBatchImport = (apply.getUserId() == null || apply.getUserId() == 0);
        shop.setOwnerUserId(isBatchImport ? null : apply.getUserId());
        
        shop.setStatus(1); // 正常营业
        shop.setDeleted(0);
        shop.setCreateTime(LocalDateTime.now());
        shop.setUpdateTime(LocalDateTime.now());
        
        shopMapper.insert(shop);
        
        // 2. 只有非批量导入时才更新用户信息和创建员工记录
        if (!isBatchImport) {
            // 更新用户的shop_id和角色
            MemberUser user = memberUserMapper.selectById(apply.getUserId());
            if (user != null) {
                user.setShopId(shop.getId());
                user.setRole("owner");  // 设置用户角色为店主
                memberUserMapper.updateById(user);
                
                // 3. 创建店主员工记录到merchant_staff表
                MerchantStaff ownerStaff = new MerchantStaff();
                ownerStaff.setShopId(shop.getId());
                ownerStaff.setUserId(apply.getUserId());
                ownerStaff.setRole("owner");  // 角色：店主
                ownerStaff.setNickname(user.getNickname() != null ? user.getNickname() : apply.getContactName());
                ownerStaff.setPhone(apply.getPhone());
                ownerStaff.setStatus(1);  // 正常状态
                ownerStaff.setJoinedAt(LocalDateTime.now());
                ownerStaff.setCreatedAt(LocalDateTime.now());
                ownerStaff.setUpdatedAt(LocalDateTime.now());
                merchantStaffMapper.insert(ownerStaff);
                log.info("✅ 已创建店主员工记录 - userId: {}, shopId: {}, staffId: {}", 
                        apply.getUserId(), shop.getId(), ownerStaff.getId());
            }
        } else {
            log.info("⚠️ 批量导入的申请审核通过，店铺已创建但暂未绑定用户 - shopId: {}, shopName: {}", 
                    shop.getId(), shop.getShopName());
        }
        
        // 4. 更新申请状态
        apply.setStatus(1);
        apply.setShopId(shop.getId());
        apply.setAuditTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());
        shopApplyMapper.updateById(apply);
        
        log.info("商户入驻审核通过 - applyId: {}, userId: {}, shopId: {}, shopName: {}", 
                id, apply.getUserId(), shop.getId(), apply.getShopName());
        
        return Result.success("审核通过，店铺已创建");
    }
    
    /**
     * 审核拒绝
     */
    @Operation(summary = "审核拒绝")
    @PostMapping("/{id}/reject")
    public Result<String> reject(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        
        ShopApply apply = shopApplyMapper.selectById(id);
        if (apply == null) {
            return Result.error("申请不存在");
        }
        
        if (apply.getStatus() != 0) {
            return Result.error("该申请已处理");
        }
        
        String reason = params.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            reason = "申请信息不符合要求";
        }
        
        apply.setStatus(2);
        apply.setRejectReason(reason);
        apply.setAuditTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());
        shopApplyMapper.updateById(apply);
        
        log.info("商户入驻审核拒绝 - applyId: {}, userId: {}, reason: {}", 
                id, apply.getUserId(), reason);
        
        return Result.success("已拒绝申请");
    }
    
    /**
     * 删除申请
     */
    @Operation(summary = "删除申请")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        ShopApply apply = shopApplyMapper.selectById(id);
        if (apply == null) {
            return Result.error("申请不存在");
        }
        
        // 如果是已通过的申请，检查店铺是否存在
        if (apply.getStatus() == 1 && apply.getShopId() != null) {
            Shop shop = shopMapper.selectById(apply.getShopId());
            if (shop != null && shop.getDeleted() == 0) {
                return Result.error("店铺仍然存在，请先删除店铺");
            }
        }
        
        shopApplyMapper.deleteById(id);
        log.info("删除入驻申请 - applyId: {}, shopName: {}, status: {}", id, apply.getShopName(), apply.getStatus());
        
        return Result.success("删除成功");
    }
    
    /**
     * 修改申请信息
     */
    @Operation(summary = "修改申请信息")
    @PutMapping("/{id}")
    public Result<String> update(
            @PathVariable Long id,
            @RequestBody ShopApply applyData) {
        
        ShopApply apply = shopApplyMapper.selectById(id);
        if (apply == null) {
            return Result.error("申请不存在");
        }
        
        // 只能修改待审核的申请
        if (apply.getStatus() != 0) {
            return Result.error("只能修改待审核的申请");
        }
        
        // 更新基本信息
        if (applyData.getShopName() != null) {
            apply.setShopName(applyData.getShopName());
        }
        if (applyData.getCategory() != null) {
            apply.setCategory(applyData.getCategory());
        }
        if (applyData.getCategoryId() != null) {
            apply.setCategoryId(applyData.getCategoryId());
        }
        if (applyData.getAddress() != null) {
            apply.setAddress(applyData.getAddress());
        }
        if (applyData.getFloor() != null) {
            apply.setFloor(applyData.getFloor());
        }
        if (applyData.getDetailLocation() != null) {
            apply.setDetailLocation(applyData.getDetailLocation());
        }
        if (applyData.getLocation() != null) {
            apply.setLocation(applyData.getLocation());
        }
        if (applyData.getPhone() != null) {
            apply.setPhone(applyData.getPhone());
        }
        if (applyData.getBusinessHours() != null) {
            apply.setBusinessHours(applyData.getBusinessHours());
        }
        if (applyData.getDescription() != null) {
            apply.setDescription(applyData.getDescription());
        }
        if (applyData.getBusinessLicense() != null) {
            apply.setBusinessLicense(applyData.getBusinessLicense());
        }
        if (applyData.getStorefrontImage() != null) {
            apply.setStorefrontImage(applyData.getStorefrontImage());
        }
        if (applyData.getShopLogo() != null) {
            apply.setShopLogo(applyData.getShopLogo());
        }
        if (applyData.getContactName() != null) {
            apply.setContactName(applyData.getContactName());
        }
        if (applyData.getIdCard() != null) {
            apply.setIdCard(applyData.getIdCard());
        }
        
        apply.setUpdateTime(LocalDateTime.now());
        shopApplyMapper.updateById(apply);
        
        log.info("修改入驻申请 - applyId: {}, shopName: {}", id, apply.getShopName());
        
        return Result.success("修改成功");
    }
}
