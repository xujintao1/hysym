-- 检查数据库和表的字符集
USE mall_member;

-- 1. 查看数据库字符集
SELECT 
  DEFAULT_CHARACTER_SET_NAME AS '数据库字符集',
  DEFAULT_COLLATION_NAME AS '数据库排序规则'
FROM information_schema.SCHEMATA 
WHERE SCHEMA_NAME = 'mall_member';

-- 2. 查看newbie_package表的字符集
SELECT 
  TABLE_NAME AS '表名',
  TABLE_COLLATION AS '表排序规则'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'mall_member' 
  AND TABLE_NAME = 'newbie_package';

-- 3. 查看newbie_package表各字段的字符集
SELECT 
  COLUMN_NAME AS '字段名',
  COLUMN_TYPE AS '类型',
  CHARACTER_SET_NAME AS '字符集',
  COLLATION_NAME AS '排序规则'
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'mall_member' 
  AND TABLE_NAME = 'newbie_package'
  AND CHARACTER_SET_NAME IS NOT NULL;

-- 4. 如果字符集不是utf8mb4，需要修改表结构
SELECT '如果上面显示的字符集不是utf8mb4，请执行下面的ALTER TABLE语句' AS '提示';
