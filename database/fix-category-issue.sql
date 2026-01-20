-- 修复分类问题

-- 1. 查询product_category表（这才是正确的分类表！）
SELECT id, name, parent_id, level, status 
FROM product_category 
WHERE id IN (8, 12, 33)
ORDER BY id;

-- 2. 查询"裤装"相关的分类
SELECT id, name, parent_id, level, status 
FROM product_category 
WHERE name LIKE '%裤%'
ORDER BY id;

-- 3. 查询所有二级分类（parent_id不为0且不为NULL）
SELECT id, name, parent_id, level, status 
FROM product_category 
WHERE parent_id > 0 AND level = 2
ORDER BY parent_id, id;

-- 4. 查看分类33的信息
SELECT id, name, parent_id, level, status 
FROM product_category 
WHERE id = 33;

-- 5. 查看分类33的父分类
SELECT id, name, parent_id, level, status 
FROM product_category 
WHERE id = (SELECT parent_id FROM product_category WHERE id = 33);

-- 6. 恢复商品的分类ID为33
UPDATE product SET category_id = 33 WHERE shop_id = 39;

-- 7. 验证修改
SELECT id, product_name, category_id, shop_id 
FROM product 
WHERE shop_id = 39;

-- 8. 查看店铺详情页应该显示哪些分类
-- 假设店铺的一级分类是"男装"，查询其所有二级分类
SELECT c.id, c.name, c.parent_id
FROM product_category c
WHERE c.parent_id = (
    SELECT id FROM product_category WHERE name LIKE '%男装%' LIMIT 1
)
ORDER BY c.id;
