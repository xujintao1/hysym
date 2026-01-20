-- 修复user表的积分字段
-- 此脚本可以安全地重复执行

USE `mall_member`;

-- 检查并添加total_points字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = 'mall_member' AND table_name = 'user' AND column_name = 'total_points');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `user` ADD COLUMN `total_points` INT DEFAULT 0 COMMENT ''累计积分''', 
    'SELECT ''total_points字段已存在'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加available_points字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = 'mall_member' AND table_name = 'user' AND column_name = 'available_points');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `user` ADD COLUMN `available_points` INT DEFAULT 0 COMMENT ''可用积分''', 
    'SELECT ''available_points字段已存在'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加last_sign_date字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = 'mall_member' AND table_name = 'user' AND column_name = 'last_sign_date');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `user` ADD COLUMN `last_sign_date` DATE COMMENT ''最后签到日期''', 
    'SELECT ''last_sign_date字段已存在'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加continuous_sign_days字段
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
    WHERE table_schema = 'mall_member' AND table_name = 'user' AND column_name = 'continuous_sign_days');

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `user` ADD COLUMN `continuous_sign_days` INT DEFAULT 0 COMMENT ''连续签到天数''', 
    'SELECT ''continuous_sign_days字段已存在'' as message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '✓ user表积分字段检查完成' as result;
