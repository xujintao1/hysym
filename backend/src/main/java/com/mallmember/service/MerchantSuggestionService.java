package com.mallmember.service;

import com.mallmember.entity.MerchantSuggestion;
import java.util.List;
import java.util.Map;

public interface MerchantSuggestionService {
    
    /**
     * 提交建议
     */
    Long submitSuggestion(MerchantSuggestion suggestion);
    
    /**
     * 获取建议详情
     */
    MerchantSuggestion getSuggestionById(Long id);
    
    /**
     * 获取商户的建议列表
     */
    Map<String, Object> getMerchantSuggestions(Long merchantId, int page, int size);
    
    /**
     * 处理建议（管理员）
     */
    void handleSuggestion(Long id, Integer status, String replyContent, Long handlerId, String handlerName);
    
    /**
     * 获取所有建议列表（管理员）
     */
    Map<String, Object> getAllSuggestions(int page, int size, Integer status);
    
    /**
     * 删除建议记录
     */
    void deleteSuggestion(Long id);
}
