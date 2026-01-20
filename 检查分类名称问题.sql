-- 检查分类表数据
SELECT 
    id,
    category_name,
    parent_id,
    icon,
    sort_order,
    status,
    create_time
FROM product_category
ORDER BY parent_id, sort_order;

-- 检查是否有category_name为NULL的记录
SELECT 
    id,
    category_name,
    parent_id,
    CASE 
        WHEN category_name IS NULL THEN '名称为NULL'
        WHEN category_name = '' THEN '名称为空字符串'
        ELSE '名称正常'
    END AS name_status
FROM product_category
WHERE category_name IS NULL OR category_name = ''
ORDER BY parent_id, id;

-- 检查子分类的名称情况
SELECT 
    c1.id AS parent_id,
    c1.category_name AS parent_name,
    c2.id AS child_id,
    c2.category_name AS child_name,
    CASE 
        WHEN c2.category_name IS NULL THEN 'NULL'
        WHEN c2.category_name = '' THEN '空字符串'
        ELSE c2.category_name
    END AS child_name_status
FROM product_category c1
LEFT JOIN product_category c2 ON c2.parent_id = c1.id
WHERE c1.parent_id = 0
ORDER BY c1.sort_order, c2.sort_order;
