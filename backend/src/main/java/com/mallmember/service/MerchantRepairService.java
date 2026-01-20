package com.mallmember.service;

import com.mallmember.entity.MerchantRepair;
import java.util.List;
import java.util.Map;

public interface MerchantRepairService {
    
    /**
     * 提交报修
     */
    Long submitRepair(MerchantRepair repair);
    
    /**
     * 获取报修详情
     */
    MerchantRepair getRepairById(Long id);
    
    /**
     * 获取商户的报修列表
     */
    Map<String, Object> getMerchantRepairs(Long merchantId, int page, int size);
    
    /**
     * 获取店铺的报修列表
     */
    Map<String, Object> getShopRepairs(Long shopId, int page, int size);
    
    /**
     * 处理报修（管理员）
     */
    void handleRepair(Long id, Integer status, String replyContent, Long handlerId, String handlerName);
    
    /**
     * 获取所有报修列表（管理员）
     */
    Map<String, Object> getAllRepairs(int page, int size, Integer status);
    
    /**
     * 删除报修记录
     */
    void deleteRepair(Long id);
}
