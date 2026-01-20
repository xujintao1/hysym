package com.mallmember.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mallmember.entity.SysAdmin;
import com.mallmember.mapper.SysAdminMapper;
import com.mallmember.service.SysAdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 管理员服务实现类
 */
@Slf4j
@Service
public class SysAdminServiceImpl extends ServiceImpl<SysAdminMapper, SysAdmin> implements SysAdminService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Page<SysAdmin> getPageList(int current, int size, String username, String realName, Integer status) {
        Page<SysAdmin> page = new Page<>(current, size);
        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysAdmin::getUsername, username);
        }
        if (realName != null && !realName.isEmpty()) {
            wrapper.like(SysAdmin::getRealName, realName);
        }
        if (status != null) {
            wrapper.eq(SysAdmin::getStatus, status);
        }
        
        wrapper.orderByDesc(SysAdmin::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public SysAdmin getByUsername(String username) {
        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAdmin::getUsername, username);
        return this.getOne(wrapper);
    }

    @Override
    public boolean resetPassword(Long id, String newPassword) {
        try {
            SysAdmin admin = this.getById(id);
            if (admin == null) {
                return false;
            }
            
            // 加密新密码
            String encodedPassword = passwordEncoder.encode(newPassword);
            admin.setPassword(encodedPassword);
            
            return this.updateById(admin);
        } catch (Exception e) {
            log.error("重置密码失败", e);
            return false;
        }
    }

    @Override
    public boolean changePassword(Long id, String oldPassword, String newPassword) {
        try {
            SysAdmin admin = this.getById(id);
            if (admin == null) {
                return false;
            }
            
            // 验证旧密码
            if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
                log.warn("旧密码错误: adminId={}", id);
                return false;
            }
            
            // 加密新密码
            String encodedPassword = passwordEncoder.encode(newPassword);
            admin.setPassword(encodedPassword);
            
            return this.updateById(admin);
        } catch (Exception e) {
            log.error("修改密码失败", e);
            return false;
        }
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        try {
            SysAdmin admin = this.getById(id);
            if (admin == null) {
                return false;
            }
            
            admin.setStatus(status);
            return this.updateById(admin);
        } catch (Exception e) {
            log.error("更新状态失败", e);
            return false;
        }
    }
}
