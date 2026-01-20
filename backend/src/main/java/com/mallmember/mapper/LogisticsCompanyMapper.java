package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.LogisticsCompany;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物流公司Mapper接口
 */
@Mapper
public interface LogisticsCompanyMapper extends BaseMapper<LogisticsCompany> {
    // MyBatis-Plus提供基础CRUD
}
