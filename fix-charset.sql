-- 修复newbie_package表的字符集为utf8mb4
USE mall_member;

-- 修改表字符集
ALTER TABLE newbie_package CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 确保各个字段的字符集也正确
ALTER TABLE newbie_package 
  MODIFY COLUMN name VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  MODIFY COLUMN description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  MODIFY COLUMN cover_image VARCHAR(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  MODIFY COLUMN coupon_ids VARCHAR(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  MODIFY COLUMN receive_condition VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

SELECT '✅ 表字符集已修改为utf8mb4' AS 状态;

-- 验证修改结果
SELECT 
  TABLE_NAME AS '表名',
  TABLE_COLLATION AS '表排序规则'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'mall_member' 
  AND TABLE_NAME = 'newbie_package';
