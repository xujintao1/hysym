-- 快速验证分类数据
SET NAMES utf8mb4;

SELECT '========== 前5个分类（应该都有名称） ==========' AS '';
SELECT 
    id,
    category_name AS '分类名称',
    parent_id AS '父ID',
    CASE 
        WHEN category_name IS NULL OR category_name = '' THEN '❌ 空'
        ELSE '✅ 有值'
    END AS '状态'
FROM product_category
ORDER BY parent_id, sort_order
LIMIT 10;

SELECT '========== 统计 ==========' AS '';
SELECT 
    COUNT(*) AS '总数',
    SUM(CASE WHEN category_name IS NULL OR category_name = '' THEN 1 ELSE 0 END) AS '空名称数',
    SUM(CASE WHEN category_name IS NOT NULL AND category_name != '' THEN 1 ELSE 0 END) AS '有名称数'
FROM product_category;
