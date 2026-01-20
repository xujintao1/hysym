package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.ShopPendingChanges;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商户待审核资料变更Mapper
 */
@Mapper
public interface ShopPendingChangesMapper extends BaseMapper<ShopPendingChanges> {
}
