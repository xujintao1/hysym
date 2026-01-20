-- ========================================
-- 删除重复表和备份表脚本
-- 执行前请确认数据已迁移完成
-- ========================================

USE mall_member;

-- 显示当前所有表
SELECT '========== 删除前的表列表 ==========' AS status;
SHOW TABLES;

-- ========================================
-- 第一步：删除旧表（重复表）
-- ========================================

SELECT '正在删除旧表...' AS status;

-- 删除购物车旧表
DROP TABLE IF EXISTS cart;
SELECT '✅ cart 表已删除' AS status;

-- 删除积分记录旧表
DROP TABLE IF EXISTS points_records;
SELECT '✅ points_records 表已删除' AS status;

-- 删除用户地址旧表
DROP TABLE IF EXISTS user_addresses;
SELECT '✅ user_addresses 表已删除' AS status;

-- ========================================
-- 第二步：删除备份表（可选，建议保留1周）
-- ========================================

SELECT '正在删除备份表...' AS status;

-- 删除购物车备份表
DROP TABLE IF EXISTS cart_backup;
SELECT '✅ cart_backup 表已删除' AS status;

-- 删除积分记录备份表
DROP TABLE IF EXISTS points_records_backup;
SELECT '✅ points_records_backup 表已删除' AS status;

-- 删除用户地址备份表
DROP TABLE IF EXISTS user_addresses_backup;
SELECT '✅ user_addresses_backup 表已删除' AS status;

-- ========================================
-- 第三步：验证删除结果
-- ========================================

SELECT '========== 删除后的表列表 ==========' AS status;
SHOW TABLES;

-- 确认旧表不存在
SELECT 
    '旧表验证' AS 类型,
    (SELECT COUNT(*) FROM information_schema.tables 
     WHERE table_schema='mall_member' AND table_name IN ('cart', 'points_records', 'user_addresses')) AS 旧表数量,
    '应该为0' AS 预期结果;

-- 确认备份表不存在
SELECT 
    '备份表验证' AS 类型,
    (SELECT COUNT(*) FROM information_schema.tables 
     WHERE table_schema='mall_member' AND table_name LIKE '%backup%') AS 备份表数量,
    '应该为0' AS 预期结果;

-- 确认新表存在且有数据
SELECT '========== 新表数据验证 ==========' AS status;
SELECT 'shopping_cart' AS 表名, COUNT(*) AS 数据量 FROM shopping_cart
UNION ALL
SELECT 'points_record', COUNT(*) FROM points_record
UNION ALL
SELECT 'user_address', COUNT(*) FROM user_address;

SELECT '
========================================
✅ 表清理完成！

保留的表：
- shopping_cart (购物车)
- points_record (积分记录)
- user_address (用户地址)

已删除的表：
- cart ❌
- points_records ❌
- user_addresses ❌
- cart_backup ❌
- points_records_backup ❌
- user_addresses_backup ❌
========================================
' AS 总结;
