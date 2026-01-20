-- 检查所有分类数据的详细情况
SELECT 
    id,
    category_name,
    parent_id,
    icon,
    sort_order,
    status,
    CASE 
        WHEN category_name IS NULL THEN 'NULL'
        WHEN category_name = '' THEN '空字符串'
        WHEN LENGTH(category_name) = 0 THEN '长度为0'
        ELSE CONCAT('有值(长度:', LENGTH(category_name), ')')
    END AS name_status
FROM product_category
ORDER BY id;

-- 统计分类名称情况
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN category_name IS NULL THEN 1 ELSE 0 END) AS null_count,
    SUM(CASE WHEN category_name = '' THEN 1 ELSE 0 END) AS empty_count,
    SUM(CASE WHEN category_name IS NOT NULL AND category_name != '' THEN 1 ELSE 0 END) AS has_name_count
FROM product_category;

-- 查看具体哪些记录有名称，哪些没有
SELECT 
    id,
    category_name,
    parent_id,
    '有名称' AS status
FROM product_category
WHERE category_name IS NOT NULL AND category_name != ''
UNION ALL
SELECT 
    id,
    category_name,
    parent_id,
    '无名称' AS status
FROM product_category
WHERE category_name IS NULL OR category_name = ''
ORDER BY status, id;
