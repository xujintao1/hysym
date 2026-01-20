-- 为 shop_apply 表添加楼层、地址、详细位置字段
ALTER TABLE `shop_apply` ADD COLUMN `floor` VARCHAR(20) COMMENT '楼层' AFTER `category_id`;
ALTER TABLE `shop_apply` ADD COLUMN `address` VARCHAR(255) COMMENT '店铺地址' AFTER `floor`;
ALTER TABLE `shop_apply` ADD COLUMN `detail_location` VARCHAR(100) COMMENT '详细位置' AFTER `address`;
