-- 快速检查分类名称状态
SET NAMES utf8mb4;

SELECT '========== 当前分类数据 ==========' AS '';
SELECT 
    id,
    category_name,
    parent_id,
    CASE 
        WHEN category_name IS NULL THEN '❌ NULL'
        WHEN category_name = '' THEN '❌ 空字符串'
        WHEN LENGTH(category_name) > 0 THEN CONCAT('✅ 有值: ', category_name)
        ELSE '❌ 未知问题'
    END AS name_status
FROM product_category
ORDER BY parent_id, sort_order
LIMIT 10;

SELECT '========== 统计信息 ==========' AS '';
SELECT 
    COUNT(*) AS total,
    SUM(CASE WHEN category_name IS NULL OR category_name = '' THEN 1 ELSE 0 END) AS empty_count,
    SUM(CASE WHEN category_name IS NOT NULL AND category_name != '' THEN 1 ELSE 0 END) AS has_name_count
FROM product_category;

SELECT '========== 字符集检查 ==========' AS '';
SHOW FULL COLUMNS FROM product_category WHERE Field = 'category_name';
