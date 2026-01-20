package com.mallmember.mapper;

import com.mallmember.entity.MerchantSuggestion;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface MerchantSuggestionMapper {
    
    @Insert("INSERT INTO merchant_suggestion (merchant_id, shop_id, shop_name, suggestion_type, title, content, " +
            "images, contact_info, status) " +
            "VALUES (#{merchantId}, #{shopId}, #{shopName}, #{suggestionType}, #{title}, #{content}, " +
            "#{images}, #{contactInfo}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MerchantSuggestion suggestion);
    
    @Select("SELECT * FROM merchant_suggestion WHERE id = #{id}")
    MerchantSuggestion selectById(Long id);
    
    @Select("SELECT * FROM merchant_suggestion WHERE merchant_id = #{merchantId} " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<MerchantSuggestion> selectByMerchantId(@Param("merchantId") Long merchantId, 
                                                  @Param("offset") int offset, 
                                                  @Param("limit") int limit);
    
    @Select("SELECT COUNT(*) FROM merchant_suggestion WHERE merchant_id = #{merchantId}")
    int countByMerchantId(Long merchantId);
    
    @Update("UPDATE merchant_suggestion SET status = #{status}, handler_id = #{handlerId}, " +
            "handler_name = #{handlerName}, handle_time = #{handleTime}, reply_content = #{replyContent} " +
            "WHERE id = #{id}")
    int updateStatus(MerchantSuggestion suggestion);
    
    @Select("SELECT * FROM merchant_suggestion ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<MerchantSuggestion> selectAll(@Param("offset") int offset, @Param("limit") int limit);
    
    @Select("SELECT COUNT(*) FROM merchant_suggestion")
    int countAll();
    
    @Select("SELECT * FROM merchant_suggestion WHERE status = #{status} " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<MerchantSuggestion> selectByStatus(@Param("status") Integer status, 
                                             @Param("offset") int offset, 
                                             @Param("limit") int limit);
    
    @Delete("DELETE FROM merchant_suggestion WHERE id = #{id}")
    int deleteById(Long id);
}
