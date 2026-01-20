package com.mallmember.mapper;

import com.mallmember.entity.MerchantRepair;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface MerchantRepairMapper {
    
    @Insert("INSERT INTO merchant_repair (merchant_id, shop_id, shop_name, repair_type, title, content, " +
            "images, contact_name, contact_phone, status) " +
            "VALUES (#{merchantId}, #{shopId}, #{shopName}, #{repairType}, #{title}, #{content}, " +
            "#{images}, #{contactName}, #{contactPhone}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(MerchantRepair repair);
    
    @Select("SELECT * FROM merchant_repair WHERE id = #{id}")
    MerchantRepair selectById(Long id);
    
    @Select("SELECT * FROM merchant_repair WHERE merchant_id = #{merchantId} " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<MerchantRepair> selectByMerchantId(@Param("merchantId") Long merchantId, 
                                             @Param("offset") int offset, 
                                             @Param("limit") int limit);
    
    @Select("SELECT COUNT(*) FROM merchant_repair WHERE merchant_id = #{merchantId}")
    int countByMerchantId(Long merchantId);
    
    @Select("SELECT * FROM merchant_repair WHERE shop_id = #{shopId} " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<MerchantRepair> selectByShopId(@Param("shopId") Long shopId, 
                                         @Param("offset") int offset, 
                                         @Param("limit") int limit);
    
    @Update("UPDATE merchant_repair SET status = #{status}, handler_id = #{handlerId}, " +
            "handler_name = #{handlerName}, handle_time = #{handleTime}, reply_content = #{replyContent} " +
            "WHERE id = #{id}")
    int updateStatus(MerchantRepair repair);
    
    @Select("SELECT * FROM merchant_repair ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<MerchantRepair> selectAll(@Param("offset") int offset, @Param("limit") int limit);
    
    @Select("SELECT COUNT(*) FROM merchant_repair")
    int countAll();
    
    @Select("SELECT * FROM merchant_repair WHERE status = #{status} " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<MerchantRepair> selectByStatus(@Param("status") Integer status, 
                                         @Param("offset") int offset, 
                                         @Param("limit") int limit);
    
    @Delete("DELETE FROM merchant_repair WHERE id = #{id}")
    int deleteById(Long id);
}
