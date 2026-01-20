-- 检查MySQL服务器字符集配置
SHOW VARIABLES LIKE 'character%';
SHOW VARIABLES LIKE 'collation%';

-- 检查数据库字符集
SELECT 
    SCHEMA_NAME,
    DEFAULT_CHARACTER_SET_NAME,
    DEFAULT_COLLATION_NAME
FROM information_schema.SCHEMATA 
WHERE SCHEMA_NAME = 'mall_member';

-- 检查表字符集
SELECT 
    TABLE_NAME,
    TABLE_COLLATION,
    CHARACTER_SET_NAME
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'mall_member'
  AND TABLE_NAME = 'product_category';

-- 检查字段字符集
SHOW FULL COLUMNS FROM product_category;
