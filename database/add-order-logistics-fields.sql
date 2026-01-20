-- 为订单表添加物流相关字段（缺失的字段）
-- 执行时间：2025-11-20
-- 注：logistics_company 和 logistics_no 字段已存在，只需添加 delivery_type 和 pickup_code

USE mall_member;

-- 添加配送方式字段
ALTER TABLE `order` 
ADD COLUMN `delivery_type` INT(11) DEFAULT 1 COMMENT '配送方式：1-快递配送，2-到店自提' AFTER `receiver_address`;

-- 添加提货码字段
ALTER TABLE `order` 
ADD COLUMN `pickup_code` VARCHAR(50) DEFAULT NULL COMMENT '提货码' AFTER `logistics_no`;

-- 查看表结构确认
DESC `order`;

SELECT 'Order表字段更新完成！已添加 delivery_type 和 pickup_code 字段' AS message;
