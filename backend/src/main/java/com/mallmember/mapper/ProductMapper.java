package com.mallmember.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mallmember.entity.Product;
import com.mallmember.vo.ProductVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 商品Mapper接口
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    
    /**
     * 分页查询商品列表（带关联信息）
     */
    @Select("<script>" +
            "SELECT " +
            "  p.id, p.product_name, p.product_code, p.main_image, p.images, " +
            "  p.price, p.original_price, p.stock, p.sales_count, " +
            "  p.description, p.status, p.is_recommend, p.is_hot, p.is_new, " +
            "  p.shop_id, s.shop_name, s.address AS shop_address, " +
            "  p.category_id, c.category_name, " +
            "  p.brand_id, b.brand_name, " +
            "  p.create_time, p.update_time " +
            "FROM product p " +
            "LEFT JOIN shop s ON p.shop_id = s.id " +
            "LEFT JOIN product_category c ON p.category_id = c.id " +
            "LEFT JOIN brand b ON p.brand_id = b.id " +
            "WHERE p.deleted = 0 " +
            "<if test='productName != null and productName != \"\"'>" +
            "  AND (p.product_name LIKE CONCAT('%', #{productName}, '%') OR p.product_code LIKE CONCAT('%', #{productName}, '%')) " +
            "</if>" +
            "<if test='categoryId != null'>" +
            "  AND p.category_id = #{categoryId} " +
            "</if>" +
            "<if test='brandId != null'>" +
            "  AND p.brand_id = #{brandId} " +
            "</if>" +
            "<if test='shopId != null'>" +
            "  AND p.shop_id = #{shopId} " +
            "</if>" +
            "<if test='status != null'>" +
            "  AND p.status = #{status} " +
            "</if>" +
            "ORDER BY p.create_time DESC" +
            "</script>")
    Page<ProductVO> selectProductVOPage(
            Page<ProductVO> page,
            @Param("productName") String productName,
            @Param("categoryId") Long categoryId,
            @Param("brandId") Long brandId,
            @Param("shopId") Long shopId,
            @Param("status") Integer status
    );
    
    /**
     * 分页查询商品列表（支持多个分类ID，用于递归查询子分类商品，支持审核状态筛选）
     * 增加父分类信息查询（二级分类）
     */
    @Select("<script>" +
            "SELECT " +
            "  p.id, p.product_name, p.product_code, p.main_image, p.images, " +
            "  p.price, p.original_price, p.stock, p.sales_count, " +
            "  p.description, p.specifications, p.status, p.is_recommend, p.is_hot, p.is_new, " +
            "  p.audit_status, p.audit_remark, p.audit_time, " +
            "  p.shop_id, s.shop_name, s.address AS shop_address, " +
            "  p.category_id, c.category_name, " +
            "  c.parent_id AS parent_category_id, pc.category_name AS parent_category_name, " +
            "  p.brand_id, b.brand_name, " +
            "  p.create_time, p.update_time " +
            "FROM product p " +
            "LEFT JOIN shop s ON p.shop_id = s.id " +
            "LEFT JOIN product_category c ON p.category_id = c.id " +
            "LEFT JOIN product_category pc ON c.parent_id = pc.id " +
            "LEFT JOIN brand b ON p.brand_id = b.id " +
            "WHERE p.deleted = 0 " +
            "<if test='productName != null and productName != \"\"'>" +
            "  AND (p.product_name LIKE CONCAT('%', #{productName}, '%') OR p.product_code LIKE CONCAT('%', #{productName}, '%')) " +
            "</if>" +
            "<if test='categoryIds != null and categoryIds.size() > 0'>" +
            "  AND p.category_id IN " +
            "  <foreach collection='categoryIds' item='id' open='(' separator=',' close=')'>" +
            "    #{id}" +
            "  </foreach>" +
            "</if>" +
            "<if test='brandId != null'>" +
            "  AND p.brand_id = #{brandId} " +
            "</if>" +
            "<if test='shopId != null'>" +
            "  AND p.shop_id = #{shopId} " +
            "</if>" +
            "<if test='status != null'>" +
            "  AND p.status = #{status} " +
            "</if>" +
            "<if test='auditStatus != null'>" +
            "  AND p.audit_status = #{auditStatus} " +
            "</if>" +
            "ORDER BY p.create_time DESC" +
            "</script>")
    Page<ProductVO> selectProductVOPageWithCategories(
            Page<ProductVO> page,
            @Param("productName") String productName,
            @Param("categoryIds") java.util.List<Long> categoryIds,
            @Param("brandId") Long brandId,
            @Param("shopId") Long shopId,
            @Param("status") Integer status,
            @Param("auditStatus") Integer auditStatus
    );
    
    /**
     * 根据ID查询商品详情（带关联信息）
     */
    @Select("SELECT " +
            "  p.id, p.product_name, p.product_code, p.main_image, p.images, p.specifications, " +
            "  p.price, p.original_price, p.stock, p.sales_count, " +
            "  p.description, p.status, p.is_recommend, p.is_hot, p.is_new, " +
            "  p.audit_status, p.audit_remark, " +
            "  p.shop_id, s.shop_name, s.shop_logo, s.address AS shop_address, " +
            "  p.category_id, c.category_name, " +
            "  p.brand_id, b.brand_name, " +
            "  p.create_time, p.update_time " +
            "FROM product p " +
            "LEFT JOIN shop s ON p.shop_id = s.id " +
            "LEFT JOIN product_category c ON p.category_id = c.id " +
            "LEFT JOIN brand b ON p.brand_id = b.id " +
            "WHERE p.id = #{id} AND p.deleted = 0")
    ProductVO selectProductVOById(@Param("id") Long id);
}
