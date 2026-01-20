-- 优惠券系统升级：添加店铺券类型
-- 执行时间：2025-11-25

-- 1. 添加shopId字段到coupon表
ALTER TABLE `coupon` 
ADD COLUMN `shop_id` BIGINT(20) NULL COMMENT '关联店铺ID（店铺券专用）' AFTER `category_id`,
ADD INDEX `idx_shop_id` (`shop_id`);

-- 2. 添加shopName字段（冗余存储，提升查询性能）
ALTER TABLE `coupon` 
ADD COLUMN `shop_name` VARCHAR(100) NULL COMMENT '店铺名称（冗余）' AFTER `shop_id`;

-- 3. 修改couponCategory字段注释
ALTER TABLE `coupon` 
MODIFY COLUMN `coupon_category` VARCHAR(20) NULL COMMENT '优惠券分类：SHOP-店铺券, BRAND-品牌券, CATEGORY-品类券, UNIVERSAL-通用券';

-- 4. 添加applicableType字段（新增，用于明确适用范围）
ALTER TABLE `coupon` 
ADD COLUMN `applicable_type` VARCHAR(20) NULL DEFAULT 'ALL' COMMENT '适用商品类型：ALL-全部商品, SPECIFIC_PRODUCTS-指定商品' AFTER `shop_name`;

-- 5. 添加applicableProductIds字段（用于存储指定商品ID列表）
ALTER TABLE `coupon` 
ADD COLUMN `applicable_product_ids` TEXT NULL COMMENT '适用商品ID列表（JSON数组格式）' AFTER `applicable_type`;

-- 验证表结构
SHOW FULL COLUMNS FROM `coupon`;

-- 查看索引
SHOW INDEX FROM `coupon`;

-- 统计现有优惠券
SELECT 
    coupon_category,
    COUNT(*) as count,
    SUM(received_count) as total_received,
    SUM(used_count) as total_used
FROM coupon
GROUP BY coupon_category;

SELECT '✅ 优惠券表结构升级完成！' as status;
