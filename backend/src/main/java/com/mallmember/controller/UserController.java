package com.mallmember.controller;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import com.mallmember.common.Result;
import com.mallmember.context.UserContext;
import com.mallmember.entity.User;
import com.mallmember.entity.MemberUser;
import com.mallmember.mapper.MemberUserMapper;
import com.mallmember.service.IUserService;
import com.mallmember.service.MemberUserService;
import com.mallmember.service.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import com.mallmember.entity.MerchantStaff;
import com.mallmember.mapper.MerchantStaffMapper;

/**
 * 用户管理控制器
 */
@Slf4j
@Tag(name = "用户管理", description = "用户信息管理相关API")
@RestController
@RequestMapping({"/api/users", "/api/user"})
public class UserController {

    @Autowired
    private IUserService userService;
    
    @Autowired
    private MemberUserService memberUserService;
    
    @Autowired
    private MemberUserMapper memberUserMapper;
    
    @Autowired
    private PointsService pointsService;
    
    @Autowired
    private WxMaService wxMaService;
    
    @Autowired
    private MerchantStaffMapper merchantStaffMapper;

    @Operation(summary = "获取当前用户信息（小程序用）")
    @GetMapping("/info")
    public Result<Map<String, Object>> getCurrentUserInfo() {
        // 从UserContext获取当前登录用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 获取用户积分余额
        Integer points = pointsService.getPointsBalance(userId);
        
        // 从 MemberUser 表获取完整信息（包括头像）
        MemberUser memberUser = memberUserService.getById(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("nickname", memberUser != null ? memberUser.getNickname() : user.getNickname());
        result.put("avatarUrl", memberUser != null ? memberUser.getAvatarUrl() : null);
        result.put("phone", memberUser != null ? memberUser.getPhone() : user.getPhone());
        result.put("points", points != null ? points : 0);
        result.put("isMember", user.isMember());
        result.put("memberLevel", user.getMemberLevel());
        result.put("memberLevelName", user.getMemberLevelName());
        
        // ⭐ 添加商户身份信息（用于小程序验证商户身份）
        Long shopId = memberUser != null ? memberUser.getShopId() : null;
        result.put("shopId", shopId);
        result.put("isMerchant", shopId != null);
        
        // ⭐ 添加用户角色（用于核销员工作台等权限判断）
        String userRole = memberUser != null ? memberUser.getRole() : "user";
        result.put("role", userRole != null ? userRole : "user");
        result.put("hasVerifyPermission", "verifier".equals(userRole) || "admin".equals(userRole));
        
        // ⭐ 添加用户状态（用于检查是否被禁用）
        Integer status = memberUser != null ? memberUser.getStatus() : 1;
        result.put("status", status);
        
        // ⭐ 如果用户有shopId，检查员工表的状态（支持员工被禁用的场景）
        if (shopId != null) {
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MerchantStaff> staffWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            staffWrapper.eq(MerchantStaff::getShopId, shopId)
                       .eq(MerchantStaff::getUserId, userId);
            MerchantStaff staff = merchantStaffMapper.selectOne(staffWrapper);
            
            if (staff != null) {
                // 返回员工状态（如果员工被禁用，status=0）
                result.put("staffStatus", staff.getStatus());
                result.put("staffRole", staff.getRole());
                
                // 如果员工被禁用（status=0），覆盖status让前端正确处理
                if (staff.getStatus() != null && staff.getStatus() == 0) {
                    log.info("⚠️ 员工已被禁用 - userId: {}, shopId: {}, staffStatus: {}", userId, shopId, staff.getStatus());
                    result.put("status", 0);  // 设置为0让前端显示禁用提示
                }
            }
        }
        
        return Result.success(result);
    }

    // 更新用户资料已移至 UserProfileController

    @Operation(summary = "绑定手机号（微信授权）")
    @PostMapping("/bind-phone")
    public Result<Map<String, Object>> bindPhone(@RequestBody Map<String, String> params) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录或登录已过期");
        }
        
        String code = params.get("code");
        if (code == null || code.trim().isEmpty()) {
            return Result.error("缺少授权码");
        }
        
        try {
            log.info("开始绑定手机号: userId={}, code={}", userId, code);
            
            // 调用微信API获取手机号
            WxMaPhoneNumberInfo phoneInfo = wxMaService.getUserService().getPhoneNoInfo(code);
            String phoneNumber = phoneInfo.getPhoneNumber();
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                log.error("获取手机号失败: userId={}", userId);
                return Result.error("获取手机号失败，请重试");
            }
            
            log.info("成功获取手机号: userId={}, phone={}", userId, phoneNumber.substring(0, 3) + "****" + phoneNumber.substring(7));
            
            // 更新用户手机号
            MemberUser user = memberUserService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            user.setPhone(phoneNumber);
            boolean success = memberUserService.updateById(user);
            
            if (success) {
                Map<String, Object> result = new HashMap<>();
                result.put("phone", phoneNumber);
                log.info("手机号绑定成功: userId={}", userId);
                return Result.success(result);
            } else {
                log.error("更新手机号失败: userId={}", userId);
                return Result.error("绑定失败，请重试");
            }
            
        } catch (Exception e) {
            log.error("绑定手机号异常: userId={}, error={}", userId, e.getMessage(), e);
            return Result.error("系统异常：" + e.getMessage());
        }
    }

    @Operation(summary = "获取用户统计信息")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getUserStatistics() {
        Map<String, Object> statistics = userService.getUserStatistics();
        return Result.success(statistics);
    }

    @Operation(summary = "分页查询用户列表")
    @GetMapping("/list")
    public Result<Map<String, Object>> getUserList(
            @Parameter(description = "会员等级") @RequestParam(required = false) Integer memberLevel,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "10") Integer size
    ) {
        Map<String, Object> result = userService.getUsersByMemberLevel(memberLevel, page, size);
        return Result.success(result);
    }
    
    @Operation(summary = "分页查询会员用户列表（后台核销员管理用）")
    @GetMapping("/page")
    public Result<Map<String, Object>> getMemberUserPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "角色") @RequestParam(required = false) String role
    ) {
        // 使用MemberUserService查询
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<MemberUser> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 关键字搜索
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("nickname", keyword)
                              .or().like("phone", keyword)
                              .or().eq("id", keyword.matches("\\d+") ? Long.parseLong(keyword) : -1));
        }
        
        // 角色筛选
        if (role != null && !role.isEmpty()) {
            wrapper.eq("role", role);
        }
        
        wrapper.orderByDesc("create_time");
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<MemberUser> pageParam = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size);
        com.baomidou.mybatisplus.core.metadata.IPage<MemberUser> result = memberUserService.page(pageParam, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    @Operation(summary = "根据ID获取用户信息")
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @Operation(summary = "更新用户会员等级")
    @PutMapping("/{id}/member-level")
    public Result<String> updateMemberLevel(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request
    ) {
        Integer memberLevel = request.get("memberLevel");
        boolean success = userService.updateMemberLevel(id, memberLevel);
        return success ? Result.success("会员等级更新成功") : Result.error("更新失败");
    }

    @Operation(summary = "给用户增加积分")
    @PutMapping("/{id}/points")
    public Result<String> addPoints(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request
    ) {
        Integer points = request.get("points");
        boolean success = userService.addPoints(id, points);
        return success ? Result.success("积分添加成功") : Result.error("添加失败");
    }

    @Operation(summary = "微信登录")
    @PostMapping("/wechat-login")
    public Result<User> wechatLogin(@RequestBody Map<String, String> request) {
        String openid = request.get("openid");
        String nickname = request.get("nickname");
        String avatar = request.get("avatar");
        
        User user = userService.wechatLogin(openid, nickname, avatar);
        return Result.success(user);
    }

    @Operation(summary = "用户注册成为会员")
    @PostMapping("/{id}/register-member")
    public Result<String> registerAsMember(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> request
    ) {
        String phone = request != null ? request.get("phone") : null;
        boolean success = userService.registerAsMember(id, phone);
        if (success) {
            return Result.success("恭喜您成为会员！已赠送100积分");
        }
        return Result.error("注册失败");
    }

    @Operation(summary = "检查用户是否是会员")
    @GetMapping("/{id}/is-member")
    public Result<Map<String, Object>> checkIsMember(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Map<String, Object> result = Map.of(
            "isMember", user.isMember(),
            "memberLevel", user.getMemberLevel(),
            "memberLevelName", user.getMemberLevelName()
        );
        return Result.success(result);
    }
    
    @Operation(summary = "更新用户角色")
    @PutMapping("/{id}/role")
    public Result<String> updateUserRole(
            @PathVariable Long id,
            @RequestParam String role
    ) {
        // 验证角色值
        if (!role.equals("user") && !role.equals("verifier") && !role.equals("admin")) {
            return Result.error("无效的角色值");
        }
        
        MemberUser user = memberUserService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setRole(role);
        boolean success = memberUserService.updateById(user);
        
        if (success) {
            log.info("✅ 用户角色更新成功 - 用户ID: {}, 新角色: {}", id, role);
            return Result.success("角色更新成功");
        }
        return Result.error("角色更新失败");
    }
    
    @Operation(summary = "获取当前用户角色")
    @GetMapping("/role")
    public Result<Map<String, Object>> getCurrentUserRole() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error("未登录");
        }
        
        MemberUser user = memberUserService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("role", user.getRole() != null ? user.getRole() : "user");
        result.put("hasVerifyPermission", "verifier".equals(user.getRole()) || "admin".equals(user.getRole()));
        
        return Result.success(result);
    }

    /**
     * 物理删除用户（后台管理用）
     * 注意：此操作不可恢复，会永久删除用户数据
     */
    @Operation(summary = "删除用户（物理删除）")
    @DeleteMapping("/member/{id}/delete")
    public Result<String> deleteUser(@PathVariable Long id) {
        log.info("删除用户请求 - userId: {}", id);
        
        MemberUser user = memberUserService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // ✅ 执行真正的物理删除（绕过MyBatis Plus的逻辑删除）
        // removeById会使用逻辑删除（SET deleted=1），这里需要真正删除记录
        int deleted = memberUserMapper.physicalDeleteById(id);
        if (deleted > 0) {
            log.info("用户物理删除成功 - userId: {}, phone: {}", id, user.getPhone());
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}
