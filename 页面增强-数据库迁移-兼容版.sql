-- ========================================
-- 后台管理页面增强 - 数据库迁移脚本（兼容版）
-- ========================================
-- 适用于 MySQL 5.7+ 所有版本
-- 执行方式：复制到 MySQL 客户端执行

USE mall_member;

-- ========================================
-- 1. 优惠券表增强
-- ========================================

-- 添加详细描述字段
ALTER TABLE coupon ADD COLUMN `description` VARCHAR(200) DEFAULT '' COMMENT '详细描述' AFTER `coupon_name`;

-- 添加品牌Logo字段
ALTER TABLE coupon ADD COLUMN `brand_logo` VARCHAR(255) DEFAULT '' COMMENT '品牌Logo图片URL' AFTER `description`;

-- 添加封面图片字段
ALTER TABLE coupon ADD COLUMN `cover_image` VARCHAR(255) DEFAULT '' COMMENT '封面图片URL' AFTER `brand_logo`;

-- 添加适用分类字段
ALTER TABLE coupon ADD COLUMN `applicable_category` VARCHAR(255) DEFAULT '' COMMENT '适用分类（逗号分隔）' AFTER `status`;

-- 添加优先级字段
ALTER TABLE coupon ADD COLUMN `priority` INT DEFAULT 0 COMMENT '优先级（数字越大优先级越高）' AFTER `applicable_category`;

-- 添加排序字段
ALTER TABLE coupon ADD COLUMN `sort_order` INT DEFAULT 0 COMMENT '排序（数字越小越靠前）' AFTER `priority`;

-- ========================================
-- 2. 拼团表增强
-- ========================================

-- 添加活动名称字段
ALTER TABLE group_buying ADD COLUMN `activity_name` VARCHAR(100) DEFAULT '' COMMENT '活动名称' AFTER `id`;

-- 添加商品名称字段
ALTER TABLE group_buying ADD COLUMN `product_name` VARCHAR(100) DEFAULT '' COMMENT '商品名称' AFTER `product_id`;

-- 添加商品图片字段
ALTER TABLE group_buying ADD COLUMN `product_image` VARCHAR(255) DEFAULT '' COMMENT '商品图片URL' AFTER `product_name`;

-- 添加原价字段
ALTER TABLE group_buying ADD COLUMN `original_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '商品原价' AFTER `product_image`;

-- 添加库存字段
ALTER TABLE group_buying ADD COLUMN `stock` INT DEFAULT 0 COMMENT '库存数量' AFTER `group_price`;

-- 添加总销量字段
ALTER TABLE group_buying ADD COLUMN `total_sold` INT DEFAULT 0 COMMENT '总销量' AFTER `stock`;

-- ========================================
-- 3. 为现有数据设置默认值
-- ========================================

-- 优惠券：设置默认优先级和排序
UPDATE coupon SET priority = 0, sort_order = 0 WHERE priority IS NULL OR sort_order IS NULL;

-- 拼团：设置默认库存和销量
UPDATE group_buying SET stock = 100, total_sold = 0 WHERE stock IS NULL OR total_sold IS NULL;

-- ========================================
-- 4. 添加索引以提升查询性能
-- ========================================

-- 优惠券：为优先级和排序添加索引
ALTER TABLE coupon ADD INDEX idx_priority (priority);
ALTER TABLE coupon ADD INDEX idx_sort_order (sort_order);

-- 拼团：为库存添加索引
ALTER TABLE group_buying ADD INDEX idx_stock (stock);

-- ========================================
-- 5. 验证迁移结果
-- ========================================

-- 查看优惠券表结构
SELECT '优惠券表结构：' AS info;
DESC coupon;

-- 查看拼团表结构
SELECT '拼团表结构：' AS info;
DESC group_buying;

-- 统计现有数据
SELECT '数据统计：' AS info;
SELECT 
    'coupon' AS table_name,
    COUNT(*) AS total_records,
    SUM(CASE WHEN brand_logo IS NOT NULL AND brand_logo != '' THEN 1 ELSE 0 END) AS with_brand_logo,
    SUM(CASE WHEN cover_image IS NOT NULL AND cover_image != '' THEN 1 ELSE 0 END) AS with_cover_image
FROM coupon
UNION ALL
SELECT 
    'group_buying' AS table_name,
    COUNT(*) AS total_records,
    SUM(CASE WHEN activity_name IS NOT NULL AND activity_name != '' THEN 1 ELSE 0 END) AS with_activity_name,
    SUM(CASE WHEN product_image IS NOT NULL AND product_image != '' THEN 1 ELSE 0 END) AS with_product_image
FROM group_buying;

-- ========================================
-- 完成提示
-- ========================================
SELECT '✅ 数据库迁移完成！' AS status, '优惠券表和拼团表已成功增强' AS message;
