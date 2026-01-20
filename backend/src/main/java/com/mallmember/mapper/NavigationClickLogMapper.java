package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.NavigationClickLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 导航点击日志Mapper接口
 */
@Mapper
public interface NavigationClickLogMapper extends BaseMapper<NavigationClickLog> {
}
