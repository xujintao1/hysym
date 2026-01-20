-- 修复数据库中的图片路径
-- 将 localhost:8080/uploads/ 替换为 /uploads/

-- 1. 检查哪些表包含错误的图片路径
-- 运行以下查询查看需要修复的数据

-- 商品表
SELECT id, name, image_url 
FROM product 
WHERE image_url LIKE '%localhost:8080%';

-- 轮播图表
SELECT id, title, image_url 
FROM banner 
WHERE image_url LIKE '%localhost:8080%';

-- 品牌表
SELECT id, name, logo 
FROM brand 
WHERE logo LIKE '%localhost:8080%';

-- 店铺表
SELECT id, name, logo, banner_image 
FROM shop 
WHERE logo LIKE '%localhost:8080%' 
   OR banner_image LIKE '%localhost:8080%';

-- 优惠券表
SELECT id, name, image_url 
FROM coupon 
WHERE image_url LIKE '%localhost:8080%';

-- 2. 修复图片路径
-- 确认上面的查询结果后,运行以下UPDATE语句

-- 修复商品表
UPDATE product 
SET image_url = REPLACE(image_url, 'localhost:8080/uploads/', '/uploads/')
WHERE image_url LIKE '%localhost:8080%';

UPDATE product 
SET image_url = REPLACE(image_url, 'http://localhost:8080/uploads/', '/uploads/')
WHERE image_url LIKE '%http://localhost:8080%';

-- 修复轮播图表
UPDATE banner 
SET image_url = REPLACE(image_url, 'localhost:8080/uploads/', '/uploads/')
WHERE image_url LIKE '%localhost:8080%';

UPDATE banner 
SET image_url = REPLACE(image_url, 'http://localhost:8080/uploads/', '/uploads/')
WHERE image_url LIKE '%http://localhost:8080%';

-- 修复品牌表
UPDATE brand 
SET logo = REPLACE(logo, 'localhost:8080/uploads/', '/uploads/')
WHERE logo LIKE '%localhost:8080%';

UPDATE brand 
SET logo = REPLACE(logo, 'http://localhost:8080/uploads/', '/uploads/')
WHERE logo LIKE '%http://localhost:8080%';

-- 修复店铺表
UPDATE shop 
SET logo = REPLACE(logo, 'localhost:8080/uploads/', '/uploads/'),
    banner_image = REPLACE(banner_image, 'localhost:8080/uploads/', '/uploads/')
WHERE logo LIKE '%localhost:8080%' 
   OR banner_image LIKE '%localhost:8080%';

UPDATE shop 
SET logo = REPLACE(logo, 'http://localhost:8080/uploads/', '/uploads/'),
    banner_image = REPLACE(banner_image, 'http://localhost:8080/uploads/', '/uploads/')
WHERE logo LIKE '%http://localhost:8080%' 
   OR banner_image LIKE '%http://localhost:8080%';

-- 修复优惠券表
UPDATE coupon 
SET image_url = REPLACE(image_url, 'localhost:8080/uploads/', '/uploads/')
WHERE image_url LIKE '%localhost:8080%';

UPDATE coupon 
SET image_url = REPLACE(image_url, 'http://localhost:8080/uploads/', '/uploads/')
WHERE image_url LIKE '%http://localhost:8080%';

-- 3. 验证修复结果
-- 运行以下查询确认没有遗漏

SELECT 'product' as table_name, COUNT(*) as count 
FROM product 
WHERE image_url LIKE '%localhost:8080%'
UNION ALL
SELECT 'banner', COUNT(*) 
FROM banner 
WHERE image_url LIKE '%localhost:8080%'
UNION ALL
SELECT 'brand', COUNT(*) 
FROM brand 
WHERE logo LIKE '%localhost:8080%'
UNION ALL
SELECT 'shop', COUNT(*) 
FROM shop 
WHERE logo LIKE '%localhost:8080%' OR banner_image LIKE '%localhost:8080%'
UNION ALL
SELECT 'coupon', COUNT(*) 
FROM coupon 
WHERE image_url LIKE '%localhost:8080%';

-- 应该所有count都是0
