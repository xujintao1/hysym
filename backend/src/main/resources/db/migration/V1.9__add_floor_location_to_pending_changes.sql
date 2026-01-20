-- 为 shop_pending_changes 表添加楼层和详细位置字段
ALTER TABLE `shop_pending_changes` ADD COLUMN `floor` VARCHAR(20) COMMENT '楼层' AFTER `address`;
ALTER TABLE `shop_pending_changes` ADD COLUMN `location` VARCHAR(100) COMMENT '详细位置' AFTER `floor`;
