package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.Shop;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 店铺Mapper接口
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {
    
    /**
     * 查询所有不重复的分类
     */
    @Select("SELECT DISTINCT category FROM shop WHERE deleted = 0 AND category IS NOT NULL ORDER BY category")
    java.util.List<String> selectDistinctCategories();
    
    /**
     * 查询所有不重复的楼层
     */
    @Select("SELECT DISTINCT floor FROM shop WHERE deleted = 0 AND floor IS NOT NULL ORDER BY floor")
    java.util.List<String> selectDistinctFloors();
    
    /**
     * 根据ID查询店铺（包括已删除的店铺）
     * 用于审核历史查看等场景
     */
    @Select("SELECT * FROM shop WHERE id = #{id}")
    Shop selectByIdIncludeDeleted(Long id);
    
    /**
     * 查询所有店铺（包括已删除的店铺）
     * 用于历史订单关联查看
     */
    @Select("SELECT * FROM shop")
    java.util.List<Shop> selectAllIncludeDeleted();
}
