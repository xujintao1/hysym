package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mallmember.entity.ShopCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 店铺分类Mapper
 */
@Mapper
public interface ShopCategoryMapper extends BaseMapper<ShopCategory> {

    /**
     * 获取所有启用的分类
     */
    @Select("SELECT * FROM shop_category WHERE deleted = 0 AND status = 1 ORDER BY sort_order ASC, id ASC")
    List<ShopCategory> selectAllEnabled();

    /**
     * 获取所有分类（包括禁用的）
     */
    @Select("SELECT * FROM shop_category WHERE deleted = 0 ORDER BY sort_order ASC, id ASC")
    List<ShopCategory> selectAll();

    /**
     * 根据父ID获取子分类
     */
    @Select("SELECT * FROM shop_category WHERE parent_id = #{parentId} AND deleted = 0 ORDER BY sort_order ASC")
    List<ShopCategory> selectByParentId(@Param("parentId") Long parentId);

    /**
     * 统计某分类下的店铺数量
     */
    @Select("SELECT COUNT(*) FROM shop WHERE category_id = #{categoryId} AND deleted = 0")
    Integer countShopsByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 统计多个分类下的店铺总数（用于统计分类及其子分类）
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM shop WHERE deleted = 0 AND category_id IN " +
            "<foreach item='id' collection='categoryIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    Integer countShopsByCategoryIds(@Param("categoryIds") List<Long> categoryIds);

    /**
     * 检查分类名称是否存在
     */
    @Select("SELECT COUNT(*) FROM shop_category WHERE name = #{name} AND deleted = 0 AND id != #{excludeId}")
    Integer countByNameExcludeId(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * 获取有店铺的分类名称列表（只返回有营业中店铺的分类）
     */
    @Select("SELECT DISTINCT category FROM shop WHERE deleted = 0 AND status = 1 AND category IS NOT NULL AND category != '' ORDER BY category")
    List<String> selectCategoriesWithShops();
}
