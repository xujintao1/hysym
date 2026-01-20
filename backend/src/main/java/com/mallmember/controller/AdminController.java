package com.mallmember.controller;

import com.mallmember.common.Result;
import com.mallmember.entity.SysAdmin;
import com.mallmember.service.SysAdminService;
import com.mallmember.context.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 当前登录管理员操作控制器
 */
@Slf4j
@Tag(name = "管理员个人操作", description = "当前登录管理员的个人信息和密码管理")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private SysAdminService sysAdminService;

    /**
     * 获取当前登录管理员信息
     */
    @Operation(summary = "获取当前管理员信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        try {
            Long adminId = UserContext.getUserId();
            if (adminId == null) {
                return Result.error("未登录");
            }
            
            SysAdmin admin = sysAdminService.getById(adminId);
            if (admin == null) {
                return Result.error("管理员不存在");
            }
            
            Map<String, Object> info = new HashMap<>();
            info.put("id", admin.getId());
            info.put("username", admin.getUsername());
            info.put("realName", admin.getRealName());
            info.put("phone", admin.getPhone());
            info.put("email", admin.getEmail());
            info.put("avatar", admin.getAvatar());
            // 根据 roleId 判断角色类型
            String role = (admin.getRoleId() != null && admin.getRoleId() == 1L) ? "admin" : "user";
            info.put("role", role);
            info.put("roleId", admin.getRoleId());
            info.put("status", admin.getStatus());
            
            if (admin.getLastLoginTime() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                info.put("lastLoginTime", admin.getLastLoginTime().format(formatter));
            }
            
            return Result.success(info);
        } catch (Exception e) {
            log.error("获取管理员信息失败", e);
            return Result.error("获取信息失败：" + e.getMessage());
        }
    }

    /**
     * 修改当前管理员密码
     */
    @Operation(summary = "修改密码")
    @PostMapping("/change-password")
    public Result<Boolean> changePassword(@RequestBody ChangePasswordDTO dto) {
        try {
            Long adminId = UserContext.getUserId();
            if (adminId == null) {
                return Result.error("未登录");
            }
            
            boolean result = sysAdminService.changePassword(adminId, dto.getOldPassword(), dto.getNewPassword());
            if (result) {
                return Result.success("密码修改成功", true);
            } else {
                return Result.error("原密码错误");
            }
        } catch (Exception e) {
            log.error("修改密码失败", e);
            return Result.error("修改失败：" + e.getMessage());
        }
    }

    /**
     * 更新当前管理员信息
     */
    @Operation(summary = "更新个人信息")
    @PutMapping("/info")
    public Result<Boolean> updateInfo(@RequestBody UpdateInfoDTO dto) {
        try {
            Long adminId = UserContext.getUserId();
            if (adminId == null) {
                return Result.error("未登录");
            }
            
            SysAdmin admin = sysAdminService.getById(adminId);
            if (admin == null) {
                return Result.error("管理员不存在");
            }
            
            // 只允许修改部分信息
            if (dto.getRealName() != null) {
                admin.setRealName(dto.getRealName());
            }
            if (dto.getPhone() != null) {
                admin.setPhone(dto.getPhone());
            }
            if (dto.getEmail() != null) {
                admin.setEmail(dto.getEmail());
            }
            if (dto.getAvatar() != null) {
                admin.setAvatar(dto.getAvatar());
            }
            
            boolean result = sysAdminService.updateById(admin);
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新信息失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    @Data
    public static class ChangePasswordDTO {
        private String oldPassword;
        private String newPassword;
    }

    @Data
    public static class UpdateInfoDTO {
        private String realName;
        private String phone;
        private String email;
        private String avatar;
    }
}
