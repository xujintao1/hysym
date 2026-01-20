-- 修复分类名称为空的问题
USE mall_member;

-- 先查看当前数据
SELECT id, category_name, parent_id, sort_order FROM product_category ORDER BY parent_id, sort_order;

-- 删除所有空名称的分类
DELETE FROM product_category WHERE category_name IS NULL OR category_name = '';

-- 重新插入正确的测试数据
-- 一级分类
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('服装鞋帽', 0, 'https://cdn.example.com/icons/clothes.svg', 1, 1),
('数码电器', 0, 'https://cdn.example.com/icons/digital.svg', 2, 1),
('美妆护肤', 0, 'https://cdn.example.com/icons/beauty.svg', 3, 1),
('食品生鲜', 0, 'https://cdn.example.com/icons/food.svg', 4, 1),
('家居生活', 0, 'https://cdn.example.com/icons/home.svg', 5, 1);

-- 获取一级分类ID（假设从1开始）
SET @clothes_id = (SELECT id FROM product_category WHERE category_name = '服装鞋帽' LIMIT 1);
SET @digital_id = (SELECT id FROM product_category WHERE category_name = '数码电器' LIMIT 1);
SET @beauty_id = (SELECT id FROM product_category WHERE category_name = '美妆护肤' LIMIT 1);
SET @food_id = (SELECT id FROM product_category WHERE category_name = '食品生鲜' LIMIT 1);
SET @home_id = (SELECT id FROM product_category WHERE category_name = '家居生活' LIMIT 1);

-- 二级分类 - 服装鞋帽
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('男装', @clothes_id, 'https://cdn.example.com/icons/men.svg', 1, 1),
('女装', @clothes_id, 'https://cdn.example.com/icons/women.svg', 2, 1),
('童装', @clothes_id, 'https://cdn.example.com/icons/kids.svg', 3, 1),
('鞋类', @clothes_id, 'https://cdn.example.com/icons/shoes.svg', 4, 1),
('箱包', @clothes_id, 'https://cdn.example.com/icons/bags.svg', 5, 1);

-- 二级分类 - 数码电器
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('手机通讯', @digital_id, 'https://cdn.example.com/icons/phone.svg', 1, 1),
('电脑办公', @digital_id, 'https://cdn.example.com/icons/computer.svg', 2, 1),
('数码配件', @digital_id, 'https://cdn.example.com/icons/accessories.svg', 3, 1),
('智能设备', @digital_id, 'https://cdn.example.com/icons/smart.svg', 4, 1),
('家用电器', @digital_id, 'https://cdn.example.com/icons/appliance.svg', 5, 1);

-- 二级分类 - 美妆护肤
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('面部护肤', @beauty_id, 'https://cdn.example.com/icons/skincare.svg', 1, 1),
('彩妆香水', @beauty_id, 'https://cdn.example.com/icons/makeup.svg', 2, 1),
('身体护理', @beauty_id, 'https://cdn.example.com/icons/bodycare.svg', 3, 1);

-- 二级分类 - 食品生鲜
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('新鲜水果', @food_id, 'https://cdn.example.com/icons/fruit.svg', 1, 1),
('蔬菜蛋品', @food_id, 'https://cdn.example.com/icons/vegetable.svg', 2, 1),
('休闲零食', @food_id, 'https://cdn.example.com/icons/snack.svg', 3, 1);

-- 二级分类 - 家居生活
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('家纺布艺', @home_id, 'https://cdn.example.com/icons/textile.svg', 1, 1),
('厨房用品', @home_id, 'https://cdn.example.com/icons/kitchen.svg', 2, 1),
('清洁用品', @home_id, 'https://cdn.example.com/icons/cleaning.svg', 3, 1);

-- 验证结果
SELECT '修复完成！' AS status;
SELECT 
    c1.id AS parent_id,
    c1.category_name AS parent_name,
    c2.id AS child_id,
    c2.category_name AS child_name,
    c2.sort_order
FROM product_category c1
LEFT JOIN product_category c2 ON c1.id = c2.parent_id
WHERE c1.parent_id = 0
ORDER BY c1.sort_order, c2.sort_order;
