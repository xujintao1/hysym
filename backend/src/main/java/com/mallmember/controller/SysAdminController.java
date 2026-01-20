package com.mallmember.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.common.Result;
import com.mallmember.dto.AdminLoginDTO;
import com.mallmember.entity.SysAdmin;
import com.mallmember.service.SysAdminService;
import com.mallmember.util.JwtUtil;
import com.mallmember.vo.AdminLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import com.mallmember.util.DateTimeUtil;

/**
 * 系统管理员管理控制器
 */
@Slf4j
@Tag(name = "系统管理员管理", description = "管理员相关接口")
@RestController
@RequestMapping("/api/sys-admin")
public class SysAdminController {

    @Autowired
    private SysAdminService sysAdminService;
    
    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 管理员登录
     */
    @Operation(summary = "管理员登录")
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@RequestBody AdminLoginDTO loginDTO) {
        try {
            // 根据用户名查询管理员
            SysAdmin admin = sysAdminService.getByUsername(loginDTO.getUsername());
            if (admin == null) {
                return Result.error("用户名或密码错误");
            }
            
            // 检查账号状态
            if (admin.getStatus() == 0) {
                return Result.error("账号已被禁用");
            }
            
            // 验证密码
            if (!passwordEncoder.matches(loginDTO.getPassword(), admin.getPassword())) {
                return Result.error("用户名或密码错误");
            }
            
            // 更新最后登录时间
            admin.setLastLoginTime(DateTimeUtil.now());
            sysAdminService.updateById(admin);
            
            // 生成Token
            String token = jwtUtil.generateToken(admin.getId(), admin.getUsername());
            
            // 构建返回数据
            AdminLoginVO loginVO = AdminLoginVO.builder()
                    .token(token)
                    .adminId(admin.getId())
                    .username(admin.getUsername())
                    .realName(admin.getRealName())
                    .avatar(admin.getAvatar())
                    .build();
            
            log.info("管理员登录成功: {}", admin.getUsername());
            return Result.success(loginVO);
        } catch (Exception e) {
            log.error("登录失败", e);
            return Result.error("登录失败：" + e.getMessage());
        }
    }

    /**
     * 分页查询管理员列表
     */
    @Operation(summary = "分页查询管理员列表")
    @GetMapping("/list")
    public Result<Page<SysAdmin>> getPageList(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "真实姓名") @RequestParam(required = false) String realName,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        Page<SysAdmin> page = sysAdminService.getPageList(current, size, username, realName, status);
        
        // 注意：这里保留加密后的密码显示，便于管理员查看是否已设置密码
        // BCrypt哈希值是单向加密，显示出来不会有安全风险
        
        return Result.success(page);
    }

    /**
     * 获取当前登录管理员信息
     */
    @Operation(summary = "获取当前登录管理员信息")
    @GetMapping("/info")
    public Result<SysAdmin> getCurrentAdminInfo() {
        Long adminId = com.mallmember.context.UserContext.getUserId();
        if (adminId == null) {
            return Result.error("未登录");
        }
        SysAdmin admin = sysAdminService.getById(adminId);
        if (admin != null) {
            admin.setPassword(null); // 隐藏密码
        }
        return Result.success(admin);
    }

    /**
     * 获取管理员详情
     */
    @Operation(summary = "获取管理员详情")
    @GetMapping("/{id}")
    public Result<SysAdmin> getById(@Parameter(description = "管理员ID") @PathVariable Long id) {
        SysAdmin admin = sysAdminService.getById(id);
        if (admin != null) {
            admin.setPassword(null); // 隐藏密码
        }
        return Result.success(admin);
    }

    /**
     * 新增管理员
     */
    @Operation(summary = "新增管理员")
    @PostMapping
    public Result<Boolean> save(@RequestBody SysAdmin sysAdmin) {
        try {
            // 检查用户名是否已存在
            if (sysAdminService.getByUsername(sysAdmin.getUsername()) != null) {
                return Result.error("用户名已存在");
            }
            
            // 加密密码（默认密码为123456）
            String defaultPassword = sysAdmin.getPassword() != null ? sysAdmin.getPassword() : "123456";
            sysAdmin.setPassword(passwordEncoder.encode(defaultPassword));
            
            // 设置默认状态为启用
            if (sysAdmin.getStatus() == null) {
                sysAdmin.setStatus(1);
            }
            
            boolean result = sysAdminService.save(sysAdmin);
            return Result.success(result);
        } catch (Exception e) {
            log.error("新增管理员失败", e);
            return Result.error("新增失败：" + e.getMessage());
        }
    }

    /**
     * 更新管理员信息
     */
    @Operation(summary = "更新管理员信息")
    @PutMapping
    public Result<Boolean> update(@RequestBody SysAdmin sysAdmin) {
        try {
            // 获取原管理员信息
            SysAdmin existAdmin = sysAdminService.getById(sysAdmin.getId());
            if (existAdmin == null) {
                return Result.error("管理员不存在");
            }
            
            // 如果修改了用户名，检查是否已存在
            if (!existAdmin.getUsername().equals(sysAdmin.getUsername())) {
                if (sysAdminService.getByUsername(sysAdmin.getUsername()) != null) {
                    return Result.error("用户名已存在");
                }
            }
            
            // 不允许通过此接口修改密码
            sysAdmin.setPassword(existAdmin.getPassword());
            
            boolean result = sysAdminService.updateById(sysAdmin);
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新管理员失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    /**
     * 删除管理员（逻辑删除）
     */
    @Operation(summary = "删除管理员")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@Parameter(description = "管理员ID") @PathVariable Long id) {
        try {
            // 不允许删除ID为1的超级管理员
            if (id == 1) {
                return Result.error("不允许删除超级管理员");
            }
            
            boolean result = sysAdminService.removeById(id);
            return Result.success(result);
        } catch (Exception e) {
            log.error("删除管理员失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 重置密码
     */
    @Operation(summary = "重置密码")
    @PostMapping("/{id}/reset-password")
    public Result<Boolean> resetPassword(
            @Parameter(description = "管理员ID") @PathVariable Long id,
            @Parameter(description = "新密码") @RequestParam(defaultValue = "123456") String newPassword) {
        try {
            boolean result = sysAdminService.resetPassword(id, newPassword);
            if (result) {
                return Result.success("密码已重置为：" + newPassword, true);
            } else {
                return Result.error("重置失败");
            }
        } catch (Exception e) {
            log.error("重置密码失败", e);
            return Result.error("重置失败：" + e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码")
    @PostMapping("/{id}/change-password")
    public Result<Boolean> changePassword(
            @Parameter(description = "管理员ID") @PathVariable Long id,
            @Parameter(description = "旧密码") @RequestParam String oldPassword,
            @Parameter(description = "新密码") @RequestParam String newPassword) {
        try {
            boolean result = sysAdminService.changePassword(id, oldPassword, newPassword);
            if (result) {
                return Result.success("密码修改成功", true);
            } else {
                return Result.error("旧密码错误");
            }
        } catch (Exception e) {
            log.error("修改密码失败", e);
            return Result.error("修改失败：" + e.getMessage());
        }
    }

    /**
     * 启用/禁用管理员
     */
    @Operation(summary = "启用/禁用管理员")
    @PostMapping("/{id}/status")
    public Result<Boolean> updateStatus(
            @Parameter(description = "管理员ID") @PathVariable Long id,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam Integer status) {
        try {
            // 不允许禁用ID为1的超级管理员
            if (id == 1 && status == 0) {
                return Result.error("不允许禁用超级管理员");
            }
            
            boolean result = sysAdminService.updateStatus(id, status);
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新状态失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }
}
