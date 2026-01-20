-- 验证分类数据插入情况

-- 1. 统计总数
SELECT '总分类数量' as 说明, COUNT(*) as 数量 FROM product_category;

-- 2. 按层级统计
SELECT 
    CASE 
        WHEN parent_id = 0 THEN '一级分类'
        WHEN parent_id IN (SELECT id FROM product_category WHERE parent_id = 0) THEN '二级分类'
        ELSE '三级分类'
    END as 层级,
    COUNT(*) as 数量
FROM product_category
GROUP BY 
    CASE 
        WHEN parent_id = 0 THEN '一级分类'
        WHEN parent_id IN (SELECT id FROM product_category WHERE parent_id = 0) THEN '二级分类'
        ELSE '三级分类'
    END;

-- 3. 查看一级分类
SELECT id, name, sort_order, status 
FROM product_category 
WHERE parent_id = 0 
ORDER BY sort_order;

-- 4. 查看示例：女装分类树
SELECT 
    c1.name as 一级分类,
    c2.name as 二级分类,
    c3.name as 三级分类
FROM product_category c1
LEFT JOIN product_category c2 ON c2.parent_id = c1.id
LEFT JOIN product_category c3 ON c3.parent_id = c2.id
WHERE c1.name = '女装' AND c1.parent_id = 0
ORDER BY c1.sort_order, c2.sort_order, c3.sort_order
LIMIT 20;
