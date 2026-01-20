-- 修复数据库中的占位图片URL
-- 将无效的cdn.example.com替换为placeholder图片服务

USE mall_member;

-- 1. 修复店铺Logo
UPDATE shop 
SET shop_logo = 'https://via.placeholder.com/200x200/4A90E2/ffffff?text=Shop+Logo'
WHERE shop_logo LIKE '%cdn.example.com%';

-- 2. 修复品牌Logo
UPDATE brand 
SET brand_logo = 'https://via.placeholder.com/150x150/999999/ffffff?text=Brand'
WHERE brand_logo LIKE '%cdn.example.com%';

-- 3. 修复分类图标
UPDATE product_category 
SET icon = 'https://via.placeholder.com/64x64/CCCCCC/ffffff?text=Category'
WHERE icon LIKE '%cdn.example.com%';

-- 4. 修复商品主图
UPDATE product 
SET main_image = 'https://via.placeholder.com/400x400/999999/ffffff?text=Product'
WHERE main_image LIKE '%cdn.example.com%';

-- 5. 修复商品详情图
UPDATE product 
SET images = NULL
WHERE images LIKE '%cdn.example.com%';

-- 6. 修复轮播图
UPDATE banner 
SET image_url = 'https://via.placeholder.com/750x400/CCCCCC/ffffff?text=Banner'
WHERE image_url LIKE '%cdn.example.com%';

-- 7. 修复导航图标
UPDATE navigation 
SET icon = 'https://via.placeholder.com/64x64/CCCCCC/ffffff?text=Nav'
WHERE icon LIKE '%cdn.example.com%';

-- 8. 修复物流公司Logo
UPDATE logistics_company 
SET logo = 'https://via.placeholder.com/100x50/999999/ffffff?text=Logistics'
WHERE logo LIKE '%cdn.example.com%';

-- 9. 修复订单商品图片
UPDATE order_item 
SET product_image = 'https://via.placeholder.com/100x100/999999/ffffff?text=Product'
WHERE product_image LIKE '%cdn.example.com%';

-- 10. 购物车表没有图片字段，跳过

-- 验证修复结果
SELECT 'Image URL fix completed!' AS status;
