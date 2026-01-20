-- 优惠券表升级脚本
-- 添加品类券和品牌券支持

USE mall_member;

-- 1. 添加优惠券编码字段
ALTER TABLE `coupon` ADD COLUMN `coupon_code` VARCHAR(50) UNIQUE COMMENT '优惠券编码' AFTER `coupon_name`;

-- 2. 添加优惠券分类字段
ALTER TABLE `coupon` ADD COLUMN `coupon_category` VARCHAR(20) NOT NULL DEFAULT 'BRAND' COMMENT '优惠券分类：CATEGORY-品类券/BRAND-品牌券' AFTER `coupon_code`;

-- 3. 添加品类相关字段
ALTER TABLE `coupon` ADD COLUMN `category_id` BIGINT COMMENT '品类ID（品类券使用）' AFTER `coupon_category`;
ALTER TABLE `coupon` ADD COLUMN `category_name` VARCHAR(50) COMMENT '品类名称' AFTER `category_id`;

-- 4. 添加品牌相关字段  
ALTER TABLE `coupon` ADD COLUMN `brand_id` BIGINT COMMENT '品牌ID（品牌券使用）' AFTER `category_name`;
ALTER TABLE `coupon` ADD COLUMN `brand_name` VARCHAR(50) COMMENT '品牌名称' AFTER `brand_id`;

-- 5. 修改coupon_type字段类型（从tinyint改为varchar）
ALTER TABLE `coupon` MODIFY COLUMN `coupon_type` VARCHAR(20) NOT NULL DEFAULT 'CASH' COMMENT '类型：CASH-代金券/DISCOUNT-折扣券';

-- 6. 添加有效期类型字段
ALTER TABLE `coupon` ADD COLUMN `validity_type` VARCHAR(20) DEFAULT 'FIXED' COMMENT '有效期类型：FIXED-固定日期/RELATIVE-相对天数' AFTER `end_time`;
ALTER TABLE `coupon` ADD COLUMN `valid_days` INT COMMENT '有效天数（相对天数）' AFTER `validity_type`;

-- 7. 添加使用规则字段
ALTER TABLE `coupon` ADD COLUMN `scope` VARCHAR(200) COMMENT '使用范围描述' AFTER `valid_days`;
ALTER TABLE `coupon` ADD COLUMN `rules` TEXT COMMENT '使用规则（JSON格式）' AFTER `scope`;

-- 8. 添加展示控制字段
ALTER TABLE `coupon` ADD COLUMN `is_shown` TINYINT DEFAULT 1 COMMENT '是否在领券中心展示' AFTER `status`;

-- 9. 重命名字段以保持一致性
ALTER TABLE `coupon` CHANGE COLUMN `coupon_name` `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称';
ALTER TABLE `coupon` CHANGE COLUMN `coupon_type` `type` VARCHAR(20) NOT NULL DEFAULT 'CASH' COMMENT '类型：CASH-代金券/DISCOUNT-折扣券';
ALTER TABLE `coupon` CHANGE COLUMN `receive_count` `received_count` INT DEFAULT 0 COMMENT '已领取数量';
ALTER TABLE `coupon` CHANGE COLUMN `per_limit` `limit_per_user` INT DEFAULT 1 COMMENT '每人限领数量';

-- 10. 添加索引
CREATE INDEX `idx_category` ON `coupon` (`coupon_category`);
CREATE INDEX `idx_brand` ON `coupon` (`brand_id`);
CREATE INDEX `idx_category_id` ON `coupon` (`category_id`);
CREATE INDEX `idx_status_shown` ON `coupon` (`status`, `is_shown`);

-- 11. 显示升级后的表结构
DESC `coupon`;

-- 12. 查看现有数据
SELECT COUNT(*) as total_coupons FROM `coupon`;
