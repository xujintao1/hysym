package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品分类Mapper接口
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 查询顶级分类
     */
    @Select("SELECT * FROM product_category WHERE parent_id = 0 AND status = 1 ORDER BY sort_order ASC")
    List<Category> selectTopCategories();

    /**
     * 根据父分类ID查询子分类
     */
    @Select("SELECT * FROM product_category WHERE parent_id = #{parentId} ORDER BY sort_order ASC")
    List<Category> selectByParentId(@Param("parentId") Long parentId);

    /**
     * 统计子分类数量
     */
    @Select("SELECT COUNT(*) FROM product_category WHERE parent_id = #{categoryId}")
    int countChildren(@Param("categoryId") Long categoryId);

    /**
     * 统计关联商品数量
     */
    @Select("SELECT COUNT(*) FROM product WHERE category_id = #{categoryId}")
    int countRelatedProducts(@Param("categoryId") Long categoryId);
}
