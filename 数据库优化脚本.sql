-- ========================================
-- 商贸城会员系统 - 数据库优化脚本
-- 用途：合并重复表，迁移数据
-- 执行前：请务必备份数据库！
-- ========================================

USE mall_member;

-- ========================================
-- 第一部分：数据备份（安全措施）
-- ========================================

-- 创建备份表
CREATE TABLE IF NOT EXISTS cart_backup AS SELECT * FROM cart;
CREATE TABLE IF NOT EXISTS points_records_backup AS SELECT * FROM points_records;
CREATE TABLE IF NOT EXISTS user_addresses_backup AS SELECT * FROM user_addresses;

SELECT '✅ 数据备份完成' AS status;

-- ========================================
-- 第二部分：数据迁移
-- ========================================

-- 1. 迁移 cart → shopping_cart
-- ========================================
SELECT '🔄 开始迁移 cart 数据...' AS status;

INSERT INTO shopping_cart (user_id, product_id, quantity, create_time, update_time)
SELECT 
    user_id, 
    product_id, 
    quantity, 
    create_time, 
    update_time
FROM cart
WHERE NOT EXISTS (
    SELECT 1 
    FROM shopping_cart sc
    WHERE sc.user_id = cart.user_id 
    AND sc.product_id = cart.product_id
);

SELECT CONCAT('✅ cart 数据迁移完成，共迁移 ', ROW_COUNT(), ' 条记录') AS status;

-- ========================================
-- 2. 迁移 points_records → points_record
-- ========================================
SELECT '🔄 开始迁移 points_records 数据...' AS status;

-- 先检查 points_record 表的 type 字段类型
-- 如果是 tinyint，需要映射字符串到数字

INSERT INTO points_record (
    user_id, 
    points, 
    type, 
    remark, 
    order_id, 
    create_time
)
SELECT 
    user_id, 
    points, 
    CASE 
        WHEN type = 'order' OR type = 'ORDER' THEN 1  -- 订单消费
        WHEN type = 'sign' OR type = 'SIGN_IN' THEN 2  -- 签到
        WHEN type = 'activity' OR type = 'ACTIVITY' THEN 3  -- 活动奖励
        WHEN type = 'register' THEN 4  -- 注册奖励
        WHEN type = 'share' THEN 5  -- 分享奖励
        ELSE 0  -- 其他
    END as type,
    description as remark,
    order_id, 
    created_at as create_time
FROM points_records
WHERE NOT EXISTS (
    SELECT 1 
    FROM points_record pr
    WHERE pr.user_id = points_records.user_id 
    AND pr.create_time = points_records.created_at
    AND pr.points = points_records.points
);

SELECT CONCAT('✅ points_records 数据迁移完成，共迁移 ', ROW_COUNT(), ' 条记录') AS status;

-- ========================================
-- 3. 迁移 user_addresses → user_address
-- ========================================
SELECT '🔄 开始迁移 user_addresses 数据...' AS status;

INSERT INTO user_address (
    user_id, 
    receiver_name, 
    receiver_phone, 
    province, 
    city, 
    district, 
    detail_address, 
    postal_code, 
    is_default, 
    create_time, 
    update_time
)
SELECT 
    user_id, 
    consignee as receiver_name,
    phone as receiver_phone,
    province, 
    city, 
    district, 
    address as detail_address,
    postal_code, 
    is_default, 
    created_at as create_time,
    updated_at as update_time
FROM user_addresses
WHERE NOT EXISTS (
    SELECT 1 
    FROM user_address ua
    WHERE ua.user_id = user_addresses.user_id 
    AND ua.receiver_phone = user_addresses.phone
    AND ua.province = user_addresses.province
    AND ua.city = user_addresses.city
);

SELECT CONCAT('✅ user_addresses 数据迁移完成，共迁移 ', ROW_COUNT(), ' 条记录') AS status;

-- ========================================
-- 第三部分：数据验证
-- ========================================

SELECT '📊 数据验证中...' AS status;

-- 验证购物车数据
SELECT 
    '购物车数据' as 表名,
    (SELECT COUNT(*) FROM cart) as 原始数据量,
    (SELECT COUNT(*) FROM shopping_cart) as 迁移后数据量,
    (SELECT COUNT(*) FROM cart_backup) as 备份数据量;

-- 验证积分记录数据
SELECT 
    '积分记录数据' as 表名,
    (SELECT COUNT(*) FROM points_records) as 原始数据量,
    (SELECT COUNT(*) FROM points_record) as 迁移后数据量,
    (SELECT COUNT(*) FROM points_records_backup) as 备份数据量;

-- 验证地址数据
SELECT 
    '用户地址数据' as 表名,
    (SELECT COUNT(*) FROM user_addresses) as 原始数据量,
    (SELECT COUNT(*) FROM user_address) as 迁移后数据量,
    (SELECT COUNT(*) FROM user_addresses_backup) as 备份数据量;

-- ========================================
-- 第四部分：删除重复表（谨慎执行！）
-- ========================================
-- ⚠️ 警告：只有在确认数据迁移成功后才执行此部分！
-- ⚠️ 建议在生产环境执行前先在测试环境验证！

/*
-- 取消下面的注释以删除重复表

SELECT '⚠️ 准备删除重复表...' AS status;

-- 删除 cart 表
DROP TABLE IF EXISTS cart;
SELECT '✅ cart 表已删除' AS status;

-- 删除 points_records 表
DROP TABLE IF EXISTS points_records;
SELECT '✅ points_records 表已删除' AS status;

-- 删除 user_addresses 表
DROP TABLE IF EXISTS user_addresses;
SELECT '✅ user_addresses 表已删除' AS status;

SELECT '🎉 数据库优化完成！' AS status;
*/

-- ========================================
-- 第五部分：回滚脚本（如果出现问题）
-- ========================================
/*
-- 如果迁移出现问题，执行以下回滚操作：

-- 恢复 cart
DROP TABLE IF EXISTS cart;
CREATE TABLE cart AS SELECT * FROM cart_backup;

-- 恢复 points_records  
DROP TABLE IF EXISTS points_records;
CREATE TABLE points_records AS SELECT * FROM points_records_backup;

-- 恢复 user_addresses
DROP TABLE IF EXISTS user_addresses;
CREATE TABLE user_addresses AS SELECT * FROM user_addresses_backup;

SELECT '✅ 数据已回滚到迁移前状态' AS status;
*/

-- ========================================
-- 执行总结
-- ========================================

SELECT '
========================================
✅ 数据迁移脚本执行完成！

📋 下一步操作：
1. 验证上面的数据量是否一致
2. 在应用中测试相关功能
3. 确认无问题后，取消注释"删除重复表"部分
4. 重新执行此脚本以删除旧表
5. 删除备份表（一周后，确认系统稳定）

⚠️ 重要提醒：
- 保留备份表至少1周
- 监控应用日志是否有错误
- 如有问题立即执行回滚脚本
========================================
' AS summary;
