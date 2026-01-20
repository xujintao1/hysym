-- 检查运费模板数据
SET NAMES utf8mb4;

SELECT '========== 检查运费模板表结构 ==========' AS '';
SHOW CREATE TABLE freight_template;

SELECT '========== 检查运费模板数据 ==========' AS '';
SELECT 
    id,
    template_name AS '模板名称',
    template_type AS '计费方式',
    default_first_unit AS '首件',
    default_first_fee AS '首费',
    status AS '状态',
    CASE 
        WHEN template_name IS NULL THEN '❌ NULL'
        WHEN template_name = '' THEN '❌ 空字符串'
        WHEN LENGTH(template_name) = 0 THEN '❌ 长度为0'
        ELSE CONCAT('✅ 有值: ', template_name)
    END AS '名称状态',
    HEX(template_name) AS '十六进制'
FROM freight_template
ORDER BY id;

SELECT '========== 统计信息 ==========' AS '';
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN template_name IS NULL THEN 1 ELSE 0 END) AS null_count,
    SUM(CASE WHEN template_name = '' THEN 1 ELSE 0 END) AS empty_count,
    SUM(CASE WHEN template_name IS NOT NULL AND template_name != '' THEN 1 ELSE 0 END) AS has_name_count
FROM freight_template;

SELECT '========== 检查字符集 ==========' AS '';
SELECT 
    TABLE_NAME AS '表名',
    TABLE_COLLATION AS 'Collation',
    CHARACTER_SET_NAME AS '字符集'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'mall_member'
  AND TABLE_NAME = 'freight_template';

SELECT '========== 检查字段字符集 ==========' AS '';
SHOW FULL COLUMNS FROM freight_template WHERE Field = 'template_name';
