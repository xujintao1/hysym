package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.NewbiePackage;

import java.util.List;

/**
 * 新人福利礼包服务接口
 */
public interface NewbiePackageService extends IService<NewbiePackage> {
    
    /**
     * 分页查询礼包列表
     */
    Page<NewbiePackage> getPackagePage(Integer current, Integer size, Integer status);
    
    /**
     * 获取启用的礼包列表
     */
    List<NewbiePackage> getActivePackages();
    
    /**
     * 更新礼包状态
     */
    boolean updateStatus(Long id, Integer status);
    
    /**
     * 增加领取次数
     */
    boolean incrementReceiveCount(Long id);
    
    /**
     * 增加使用次数
     */
    boolean incrementUseCount(Long id);
}
