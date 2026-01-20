-- ========================================
-- 清空订单数据SQL
-- ⚠️ 警告：此操作不可逆，请谨慎执行！
-- ========================================

-- 1. 先备份当前订单数据（可选，建议执行）
-- CREATE TABLE order_backup_20241124 AS SELECT * FROM `order`;
-- CREATE TABLE order_item_backup_20241124 AS SELECT * FROM order_item;

-- 2. 清空订单相关表数据
USE mall_member;

-- 禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- 清空订单商品项表
TRUNCATE TABLE order_item;

-- 清空订单日志表（如果有）
TRUNCATE TABLE order_log;

-- 清空订单物流表（如果有）
TRUNCATE TABLE order_logistics;

-- 清空订单取消申请表（如果有）
TRUNCATE TABLE order_cancel_request;

-- 清空订单主表
TRUNCATE TABLE `order`;

-- 启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 3. 验证清空结果
SELECT COUNT(*) as order_count FROM `order`;
SELECT COUNT(*) as order_item_count FROM order_item;

-- ========================================
-- 如果只想删除特定用户的订单
-- ========================================

-- DELETE FROM order_item WHERE order_id IN (SELECT id FROM `order` WHERE user_id = 14);
-- DELETE FROM order_log WHERE order_id IN (SELECT id FROM `order` WHERE user_id = 14);
-- DELETE FROM order_logistics WHERE order_id IN (SELECT id FROM `order` WHERE user_id = 14);
-- DELETE FROM `order` WHERE user_id = 14;

-- ========================================
-- 重置自增ID（可选）
-- ========================================

-- ALTER TABLE `order` AUTO_INCREMENT = 1;
-- ALTER TABLE order_item AUTO_INCREMENT = 1;
-- ALTER TABLE order_log AUTO_INCREMENT = 1;
-- ALTER TABLE order_logistics AUTO_INCREMENT = 1;
