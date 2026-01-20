package com.mallmember.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mallmember.entity.MemberService;

import java.util.List;
import java.util.Map;

/**
 * 会员服务Service接口
 */
public interface MemberServiceService extends IService<MemberService> {
    
    /**
     * 分页查询
     */
    Page<MemberService> getPage(Integer current, Integer size, String category, Integer status);
    
    /**
     * 按分类获取服务
     */
    Map<String, List<MemberService>> getServicesByCategory();
    
    /**
     * 获取启用的服务列表
     */
    List<MemberService> getActiveServices(String category);
    
    /**
     * 更新状态
     */
    boolean updateStatus(Long id, Integer status);
    
    /**
     * 增加使用次数
     */
    boolean incrementUsageCount(Long id);
    
    /**
     * 批量更新排序
     */
    boolean updateSortOrder(List<Map<String, Object>> sortData);
}
