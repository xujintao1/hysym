package com.mallmember.service.impl;

import com.mallmember.entity.MerchantSuggestion;
import com.mallmember.mapper.MerchantSuggestionMapper;
import com.mallmember.service.MerchantSuggestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class MerchantSuggestionServiceImpl implements MerchantSuggestionService {
    
    @Autowired
    private MerchantSuggestionMapper suggestionMapper;
    
    @Override
    public Long submitSuggestion(MerchantSuggestion suggestion) {
        suggestion.setStatus(0); // 待处理
        suggestionMapper.insert(suggestion);
        log.info("商户提交建议：merchantId={}, title={}", 
                 suggestion.getMerchantId(), suggestion.getTitle());
        return suggestion.getId();
    }
    
    @Override
    public MerchantSuggestion getSuggestionById(Long id) {
        return suggestionMapper.selectById(id);
    }
    
    @Override
    public Map<String, Object> getMerchantSuggestions(Long merchantId, int page, int size) {
        int offset = (page - 1) * size;
        List<MerchantSuggestion> list = suggestionMapper.selectByMerchantId(merchantId, offset, size);
        int total = suggestionMapper.countByMerchantId(merchantId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("hasMore", (page * size) < total);
        
        return result;
    }
    
    @Override
    public void handleSuggestion(Long id, Integer status, String replyContent, Long handlerId, String handlerName) {
        MerchantSuggestion suggestion = new MerchantSuggestion();
        suggestion.setId(id);
        suggestion.setStatus(status);
        suggestion.setReplyContent(replyContent);
        suggestion.setHandlerId(handlerId);
        suggestion.setHandlerName(handlerName);
        suggestion.setHandleTime(LocalDateTime.now());
        
        suggestionMapper.updateStatus(suggestion);
        log.info("处理建议：id={}, status={}, handlerId={}", id, status, handlerId);
    }
    
    @Override
    public Map<String, Object> getAllSuggestions(int page, int size, Integer status) {
        int offset = (page - 1) * size;
        List<MerchantSuggestion> list;
        int total;
        
        if (status != null) {
            list = suggestionMapper.selectByStatus(status, offset, size);
            total = suggestionMapper.countAll();
        } else {
            list = suggestionMapper.selectAll(offset, size);
            total = suggestionMapper.countAll();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("hasMore", (page * size) < total);
        
        return result;
    }
    
    @Override
    public void deleteSuggestion(Long id) {
        suggestionMapper.deleteById(id);
        log.info("删除建议记录：id={}", id);
    }
}
