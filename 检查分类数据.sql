-- 检查分类表数据
USE mall_member;

-- 查看所有分类数据
SELECT 
    id,
    name,
    parent_id,
    icon,
    sort_order,
    status,
    created_at
FROM product_category
ORDER BY parent_id, sort_order;

-- 查看具体的子分类
SELECT 
    c1.id AS parent_id,
    c1.name AS parent_name,
    c2.id AS child_id,
    c2.name AS child_name,
    c2.sort_order,
    c2.status
FROM product_category c1
LEFT JOIN product_category c2 ON c1.id = c2.parent_id
WHERE c1.parent_id = 0
ORDER BY c1.sort_order, c2.sort_order;

-- 检查name字段是否为空或异常
SELECT 
    id,
    name,
    CHAR_LENGTH(name) as name_length,
    HEX(name) as name_hex,
    parent_id
FROM product_category
WHERE parent_id > 0;
