package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.SysAdmin;

/**
 * 管理员服务接口
 */
public interface SysAdminService extends IService<SysAdmin> {
    
    /**
     * 分页查询管理员列表
     */
    Page<SysAdmin> getPageList(int current, int size, String username, String realName, Integer status);
    
    /**
     * 根据用户名查询管理员
     */
    SysAdmin getByUsername(String username);
    
    /**
     * 重置密码
     */
    boolean resetPassword(Long id, String newPassword);
    
    /**
     * 修改密码
     */
    boolean changePassword(Long id, String oldPassword, String newPassword);
    
    /**
     * 启用/禁用管理员
     */
    boolean updateStatus(Long id, Integer status);
}
