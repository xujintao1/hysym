package com.mallmember.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.MerchantStaff;
import com.mallmember.entity.MemberUser;
import com.mallmember.entity.Shop;
import com.mallmember.mapper.MerchantStaffMapper;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 商户员工管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant/staff")
@RequiredArgsConstructor
@Tag(name = "商户员工管理")
public class MerchantStaffController {

    private final MerchantStaffMapper staffMapper;
    private final MemberUserMapper userMapper;
    private final MerchantService merchantService;

    /**
     * 获取员工列表
     */
    @Operation(summary = "获取店铺员工列表")
    @GetMapping("/list")
    public Result<List<MerchantStaff>> getStaffList() {
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("您不是商户用户");
        }

        List<MerchantStaff> staffList = staffMapper.getStaffByShopId(shop.getId());
        log.info("📋 获取员工列表 - shopId: {}, 员工数: {}", shop.getId(), staffList.size());
        
        // 填充用户信息
        for (MerchantStaff staff : staffList) {
            log.info("🔍 填充用户信息 - staffId: {}, userId: {}", staff.getId(), staff.getUserId());
            MemberUser user = userMapper.selectById(staff.getUserId());
            if (user != null) {
                staff.setUserInfo(user);
                // ✅ 同时设置nickname和phone字段，方便前端直接使用
                staff.setNickname(user.getNickname());
                staff.setPhone(user.getPhone());
                log.info("✅ 用户信息已填充 - nickname: {}, phone: {}", user.getNickname(), user.getPhone());
            } else {
                log.warn("⚠️ 用户不存在 - userId: {}", staff.getUserId());
            }
        }
        
        return Result.success(staffList);
    }

    // === 邀请码相关接口（已禁用，改用手机号添加员工）2026-01-06 ===
    // 如需恢复，取消注释 @PostMapping 注解即可
    
    // @Operation(summary = "生成员工邀请码")
    // @PostMapping("/invite-code")
    @SuppressWarnings("unused")
    private Result<Map<String, Object>> generateInviteCode() {
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("您不是商户用户");
        }

        // 检查是否是店主或管理员
        String role = staffMapper.getRoleInShop(shop.getId(), userId);
        if (role == null) {
            // 兼容旧数据：检查是否是店铺owner
            if (!userId.equals(shop.getOwnerUserId())) {
                return Result.error("只有店主或管理员可以邀请员工");
            }
        } else if (!"owner".equals(role) && !"manager".equals(role)) {
            return Result.error("只有店主或管理员可以邀请员工");
        }

        // 生成唯一的6位邀请码
        String inviteCode;
        int maxRetries = 10;
        int retries = 0;
        do {
            inviteCode = generateCode();
            retries++;
            if (retries > maxRetries) {
                return Result.error("生成邀请码失败，请稍后重试");
            }
        } while (staffMapper.getByInviteCode(inviteCode) != null);
        
        // 创建待激活的员工记录
        MerchantStaff staff = new MerchantStaff();
        staff.setShopId(shop.getId());
        staff.setRole("staff");
        staff.setStatus(0); // 待激活
        staff.setInviteCode(inviteCode);
        staff.setCreatedAt(LocalDateTime.now());
        staffMapper.insert(staff);

        Map<String, Object> result = new HashMap<>();
        result.put("inviteCode", inviteCode);
        result.put("shopName", shop.getShopName());
        result.put("expireTime", "24小时内有效");
        
        return Result.success(result);
    }

    // @Operation(summary = "通过邀请码加入店铺")
    // @PostMapping("/join")
    @SuppressWarnings("unused")
    private Result<String> joinByInviteCode(String inviteCode) {
        Long userId = UserContext.getUserId();
        
        // 查找邀请码对应的记录
        MerchantStaff invite = staffMapper.getByInviteCode(inviteCode);
        if (invite == null) {
            return Result.error("邀请码无效或已过期");
        }
        
        // 检查邀请码是否已过期（24小时）
        if (invite.getCreatedAt() != null) {
            LocalDateTime expireTime = invite.getCreatedAt().plusHours(24);
            if (LocalDateTime.now().isAfter(expireTime)) {
                return Result.error("邀请码已过期");
            }
        }
        
        // 检查邀请码是否已被使用
        if (invite.getUserId() != null) {
            return Result.error("该邀请码已被使用");
        }
        
        // 检查用户是否已是该店铺员工
        int exists = staffMapper.checkUserInShop(invite.getShopId(), userId);
        if (exists > 0) {
            return Result.error("您已是该店铺员工");
        }
        
        // 激活员工记录
        invite.setUserId(userId);
        invite.setStatus(1);
        invite.setJoinedAt(LocalDateTime.now());
        invite.setUpdatedAt(LocalDateTime.now());
        staffMapper.updateById(invite);
        
        // 同时更新用户表的shop_id（兼容旧逻辑）
        MemberUser user = userMapper.selectById(userId);
        if (user != null && user.getShopId() == null) {
            user.setShopId(invite.getShopId());
            userMapper.updateById(user);
        }
        
        log.info("员工加入店铺成功 - userId: {}, shopId: {}", userId, invite.getShopId());
        return Result.success("加入成功");
    }
    // === 邀请码相关接口结束 ===

    /**
     * 通过手机号查询用户（用于添加员工前的确认）
     */
    @Operation(summary = "通过手机号查询用户")
    @GetMapping("/search-by-phone")
    public Result<Map<String, Object>> searchUserByPhone(@RequestParam String phone) {
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("您不是商户用户");
        }

        // 查询手机号对应的用户
        MemberUser user = userMapper.selectByPhone(phone);
        if (user == null) {
            return Result.error("该手机号用户未注册，请让对方先登录小程序");
        }

        // 检查用户是否已是该店铺员工
        int exists = staffMapper.checkUserInShop(shop.getId(), user.getId());
        if (exists > 0) {
            return Result.error("该用户已是您的店铺员工");
        }

        // 检查用户是否已是其他店铺员工
        if (user.getShopId() != null && !user.getShopId().equals(shop.getId())) {
            return Result.error("该用户已加入其他店铺");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("nickname", user.getNickname());
        result.put("avatarUrl", user.getAvatarUrl());
        result.put("phone", phone.substring(0, 3) + "****" + phone.substring(7)); // 脱敏显示
        
        return Result.success(result);
    }

    /**
     * 通过手机号直接添加员工
     */
    @Operation(summary = "通过手机号添加员工")
    @PostMapping("/add-by-phone")
    public Result<String> addStaffByPhone(@RequestParam String phone, 
                                          @RequestParam(defaultValue = "staff") String role) {
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("您不是商户用户");
        }

        // 检查是否是店主或管理员
        String myRole = staffMapper.getRoleInShop(shop.getId(), userId);
        if (myRole == null) {
            // 兼容旧数据：检查是否是店铺owner
            if (!userId.equals(shop.getOwnerUserId())) {
                return Result.error("只有店主或管理员可以添加员工");
            }
        } else if (!"owner".equals(myRole) && !"manager".equals(myRole)) {
            return Result.error("只有店主或管理员可以添加员工");
        }

        // 查询手机号对应的用户
        MemberUser user = userMapper.selectByPhone(phone);
        if (user == null) {
            return Result.error("该手机号用户未注册，请让对方先登录小程序");
        }

        // 检查用户是否已是该店铺员工
        int exists = staffMapper.checkUserInShop(shop.getId(), user.getId());
        if (exists > 0) {
            return Result.error("该用户已是您的店铺员工");
        }

        // 检查用户是否已是其他店铺员工
        if (user.getShopId() != null && !user.getShopId().equals(shop.getId())) {
            return Result.error("该用户已加入其他店铺");
        }

        // 角色校验（只能是manager或staff）
        if (!"manager".equals(role) && !"staff".equals(role)) {
            role = "staff";
        }

        // ✅ 修复：检查是否存在已禁用的员工记录，如果有则重新激活
        LambdaQueryWrapper<MerchantStaff> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MerchantStaff::getShopId, shop.getId())
               .eq(MerchantStaff::getUserId, user.getId());
        MerchantStaff existingStaff = staffMapper.selectOne(wrapper);
        
        if (existingStaff != null) {
            // 已有记录（status=0），重新激活
            existingStaff.setRole(role);
            existingStaff.setStatus(1);
            existingStaff.setJoinedAt(LocalDateTime.now());
            existingStaff.setUpdatedAt(LocalDateTime.now());
            staffMapper.updateById(existingStaff);
            log.info("重新激活已禁用的员工记录 - staffId: {}, userId: {}", existingStaff.getId(), user.getId());
        } else {
            // 创建新员工记录
            MerchantStaff staff = new MerchantStaff();
            staff.setShopId(shop.getId());
            staff.setUserId(user.getId());
            staff.setRole(role);
            staff.setStatus(1); // 直接激活
            staff.setJoinedAt(LocalDateTime.now());
            staff.setCreatedAt(LocalDateTime.now());
            staffMapper.insert(staff);
        }

        // 更新用户表的shop_id和role字段
        user.setShopId(shop.getId());
        user.setRole("merchant_" + role);  // 设置角色：merchant_manager 或 merchant_staff
        userMapper.updateById(user);

        log.info("通过手机号添加员工成功 - phone: {}, userId: {}, shopId: {}, role: {}", 
                 phone, user.getId(), shop.getId(), role);
        return Result.success("添加成功");
    }

    /**
     * 移除员工
     */
    @Operation(summary = "移除员工")
    @DeleteMapping("/{staffId}")
    public Result<String> removeStaff(@PathVariable Long staffId) {
        Long userId = UserContext.getUserId();
        Shop shop = merchantService.getMerchantShop(userId);
        if (shop == null) {
            return Result.error("您不是商户用户");
        }

        MerchantStaff staff = staffMapper.selectById(staffId);
        if (staff == null || !staff.getShopId().equals(shop.getId())) {
            return Result.error("员工不存在");
        }
        
        // 不能移除店主
        if ("owner".equals(staff.getRole())) {
            return Result.error("不能移除店主");
        }
        
        // 只有店主可以移除员工
        String myRole = staffMapper.getRoleInShop(shop.getId(), userId);
        if (myRole == null && !userId.equals(shop.getOwnerUserId())) {
            return Result.error("只有店主可以移除员工");
        }
        if (myRole != null && !"owner".equals(myRole)) {
            return Result.error("只有店主可以移除员工");
        }
        
        // 移除员工
        staff.setStatus(0);
        staff.setUpdatedAt(LocalDateTime.now());
        staffMapper.updateById(staff);
        
        // ✅ 修复：使用UpdateWrapper显式设置null值（updateById不会更新null字段）
        if (staff.getUserId() != null) {
            com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<MemberUser> updateWrapper = 
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
            updateWrapper.eq("id", staff.getUserId())
                         .eq("shop_id", shop.getId())  // 只清除属于该店铺的用户
                         .set("shop_id", null)
                         .set("role", null);
            userMapper.update(null, updateWrapper);
            log.info("✅ 已清除用户商户身份 - userId: {}", staff.getUserId());
        }
        
        log.info("移除员工成功 - staffId: {}, userId: {}", staffId, staff.getUserId());
        return Result.success("移除成功");
    }

    /**
     * 生成6位随机邀请码
     */
    private String generateCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
