package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.MemberCardTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 会员卡交易记录Mapper
 */
@Mapper
public interface MemberCardTransactionMapper extends BaseMapper<MemberCardTransaction> {

    /**
     * 分页查询用户交易记录
     */
    @Select("<script>" +
            "SELECT * FROM member_card_transaction WHERE user_id = #{userId} " +
            "<if test='transactionType != null'> AND transaction_type = #{transactionType} </if>" +
            "ORDER BY created_at DESC" +
            "</script>")
    Page<MemberCardTransaction> selectPageByUserId(Page<MemberCardTransaction> page, 
                                                    @Param("userId") Long userId,
                                                    @Param("transactionType") Integer transactionType);

    /**
     * 查询用户最近的交易记录
     */
    @Select("SELECT * FROM member_card_transaction WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<MemberCardTransaction> selectRecentByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
}
