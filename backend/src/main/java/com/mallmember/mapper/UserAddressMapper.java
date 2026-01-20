package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户地址Mapper接口
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
    
    /**
     * 取消用户的所有默认地址
     */
    int cancelDefaultByUserId(@Param("userId") Long userId);
    
    /**
     * 获取用户的默认地址
     */
    UserAddress selectDefaultByUserId(@Param("userId") Long userId);
}
