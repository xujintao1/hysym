package com.mallmember.mapper;

import com.mallmember.entity.ProductSku;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 商品SKU Mapper接口
 */
@Mapper
public interface ProductSkuMapper {
    
    @Insert("INSERT INTO product_sku (product_id, sku_code, sku_name, price, original_price, cost_price, " +
            "stock, sales_count, specs, image, status, create_time, update_time) " +
            "VALUES (#{productId}, #{skuCode}, #{skuName}, #{price}, #{originalPrice}, #{costPrice}, " +
            "#{stock}, #{salesCount}, #{specs}, #{image}, #{status}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProductSku sku);
    
    @Select("SELECT * FROM product_sku WHERE id = #{id}")
    ProductSku selectById(Long id);
    
    @Select("SELECT * FROM product_sku WHERE product_id = #{productId}")
    List<ProductSku> selectByProductId(Long productId);
    
    @Select("SELECT * FROM product_sku WHERE sku_code = #{skuCode}")
    ProductSku selectBySkuCode(String skuCode);
    
    @Update("UPDATE product_sku SET sku_name = #{skuName}, price = #{price}, " +
            "original_price = #{originalPrice}, cost_price = #{costPrice}, stock = #{stock}, " +
            "specs = #{specs}, image = #{image}, status = #{status}, update_time = NOW() WHERE id = #{id}")
    int update(ProductSku sku);
    
    @Update("UPDATE product_sku SET stock = stock + #{quantity} WHERE id = #{id}")
    int increaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Update("UPDATE product_sku SET stock = stock - #{quantity}, sales_count = sales_count + #{quantity} " +
            "WHERE id = #{id} AND stock >= #{quantity}")
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Delete("DELETE FROM product_sku WHERE id = #{id}")
    int deleteById(Long id);
    
    @Select("SELECT * FROM product_sku WHERE status = 1 ORDER BY sales_count DESC LIMIT #{limit}")
    List<ProductSku> selectTopSales(int limit);
}
