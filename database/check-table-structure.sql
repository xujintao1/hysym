-- 检查实际的表结构

-- 1. 查看shop表结构
DESC shop;

-- 2. 查看product表结构  
DESC product;

-- 3. 查看所有表
SHOW TABLES;

-- 4. 查看店铺39的商品（使用正确的字段名）
SELECT * FROM product WHERE shop_id = 39;

-- 5. 查看这个商品的分类ID是33
-- 我们需要把它改为8或12
UPDATE product SET category_id = 8 WHERE shop_id = 39;

-- 6. 再次查询确认
SELECT * FROM product WHERE shop_id = 39;

-- 7. 如果需要更多商品，插入测试数据（使用正确的字段名）
-- 先查看product表有哪些字段，然后插入
