package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.Navigation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 导航管理Mapper接口
 */
@Mapper
public interface NavigationMapper extends BaseMapper<Navigation> {
    // MyBatis-Plus提供基础CRUD
    // 可根据需要添加自定义方法
}
