package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.ShopAuditLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商户资料审核日志Mapper
 */
@Mapper
public interface ShopAuditLogMapper extends BaseMapper<ShopAuditLog> {
}
