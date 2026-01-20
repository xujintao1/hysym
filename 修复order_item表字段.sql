-- 修复order_item表缺失的字段
USE mall_member;

-- 添加sku_id字段
ALTER TABLE `order_item` ADD COLUMN `sku_id` BIGINT COMMENT 'SKU ID' AFTER `product_image`;

-- 添加sku_name字段
ALTER TABLE `order_item` ADD COLUMN `sku_name` VARCHAR(100) COMMENT 'SKU名称/规格' AFTER `sku_id`;

-- 重命名字段以匹配实体类
ALTER TABLE `order_item` CHANGE COLUMN `product_price` `price` DECIMAL(10,2) NOT NULL COMMENT '商品单价';
ALTER TABLE `order_item` CHANGE COLUMN `total_price` `total_amount` DECIMAL(10,2) NOT NULL COMMENT '小计金额';

-- 验证字段
DESCRIBE order_item;
