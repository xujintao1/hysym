-- 检查店铺39的商品数据

-- 1. 检查店铺39的基本信息
SELECT id, shop_name, category_id, status 
FROM shop 
WHERE id = 39;

-- 2. 检查店铺39的所有商品（不限制分类）
SELECT id, name, shop_id, category_id, status, sell_price
FROM product 
WHERE shop_id = 39;

-- 3. 检查分类8和12的信息
SELECT id, name, parent_id, status 
FROM category 
WHERE id IN (8, 12);

-- 4. 检查店铺39在分类8下的商品
SELECT id, name, shop_id, category_id, status, sell_price
FROM product 
WHERE shop_id = 39 AND category_id = 8;

-- 5. 检查店铺39在分类12下的商品
SELECT id, name, shop_id, category_id, status, sell_price
FROM product 
WHERE shop_id = 39 AND category_id = 12;

-- 6. 检查所有商品的分类分布
SELECT category_id, COUNT(*) as product_count
FROM product
WHERE shop_id = 39
GROUP BY category_id;

-- 7. 检查所有上架商品
SELECT id, name, shop_id, category_id, status
FROM product
WHERE shop_id = 39 AND status = 1;

-- ==========================================
-- 如果发现问题，使用以下SQL修复数据
-- ==========================================

-- 场景1: 如果商品存在但shop_id不对，修复shop_id
-- UPDATE product SET shop_id = 39 WHERE id IN (商品ID列表);

-- 场景2: 如果商品存在但category_id不对，修复category_id
-- UPDATE product SET category_id = 8 WHERE id IN (商品ID列表);
-- UPDATE product SET category_id = 12 WHERE id IN (商品ID列表);

-- 场景3: 如果商品存在但status不是1（未上架），修改为上架
-- UPDATE product SET status = 1 WHERE shop_id = 39;

-- 场景4: 如果没有商品，插入测试数据
-- INSERT INTO product (name, shop_id, category_id, sell_price, market_price, stock, status, description, main_image)
-- VALUES 
-- ('测试商品1', 39, 8, 29.90, 39.90, 100, 1, '这是测试商品1', 'https://img.yzcdn.cn/vant/apple-1.jpg'),
-- ('测试商品2', 39, 8, 39.90, 49.90, 100, 1, '这是测试商品2', 'https://img.yzcdn.cn/vant/apple-2.jpg'),
-- ('测试商品3', 39, 12, 49.90, 59.90, 100, 1, '这是测试商品3', 'https://img.yzcdn.cn/vant/apple-3.jpg'),
-- ('测试商品4', 39, 12, 59.90, 69.90, 100, 1, '这是测试商品4', 'https://img.yzcdn.cn/vant/apple-4.jpg');
