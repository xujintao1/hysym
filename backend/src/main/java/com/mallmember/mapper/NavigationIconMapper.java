package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.NavigationIcon;
import org.apache.ibatis.annotations.Mapper;

/**
 * 导航图标库Mapper接口
 */
@Mapper
public interface NavigationIconMapper extends BaseMapper<NavigationIcon> {
    // MyBatis-Plus提供基础CRUD
}
