-- 检查所有店铺的分类信息

-- 1. 查看所有店铺及其分类
SELECT id, shop_name, category, floor, location 
FROM shop 
WHERE status = 1
ORDER BY id;

-- 2. 查看"鞋类"相关的分类
SELECT id, category_name, parent_id 
FROM product_category 
WHERE category_name LIKE '%鞋%'
ORDER BY id;

-- 3. 查看所有一级分类（parent_id=0或很小）
SELECT id, category_name, parent_id 
FROM product_category 
WHERE parent_id <= 1
ORDER BY id;

-- 4. 查看所有二级分类及其父分类
SELECT c.id, c.category_name, c.parent_id, p.category_name as parent_name
FROM product_category c
LEFT JOIN product_category p ON c.parent_id = p.id
WHERE c.parent_id > 0 AND c.parent_id < 100
ORDER BY c.parent_id, c.id
LIMIT 50;

-- 5. 如果找到鞋类分类，查看其所有子分类
-- 假设鞋类的分类ID是X，替换下面的X
-- SELECT id, category_name, parent_id 
-- FROM product_category 
-- WHERE parent_id = X
-- ORDER BY sort_order;
