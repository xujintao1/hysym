-- 修复分类图标URL - 使用真实可访问的图标
USE mall_member;

-- 方案1: 使用 Emoji 作为图标（最简单，无需外部资源）
-- 清空现有数据
DELETE FROM product_category;

-- 插入一级分类（使用 Emoji）
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('服装鞋帽', 0, '👔', 1, 1),
('数码电器', 0, '📱', 2, 1),
('美妆护肤', 0, '💄', 3, 1),
('食品生鲜', 0, '🍎', 4, 1),
('家居生活', 0, '🏠', 5, 1);

-- 获取一级分类ID
SET @clothes_id = (SELECT id FROM product_category WHERE category_name = '服装鞋帽' LIMIT 1);
SET @digital_id = (SELECT id FROM product_category WHERE category_name = '数码电器' LIMIT 1);
SET @beauty_id = (SELECT id FROM product_category WHERE category_name = '美妆护肤' LIMIT 1);
SET @food_id = (SELECT id FROM product_category WHERE category_name = '食品生鲜' LIMIT 1);
SET @home_id = (SELECT id FROM product_category WHERE category_name = '家居生活' LIMIT 1);

-- 二级分类 - 服装鞋帽
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('男装', @clothes_id, '👨', 1, 1),
('女装', @clothes_id, '👗', 2, 1),
('童装', @clothes_id, '👶', 3, 1),
('鞋类', @clothes_id, '👟', 4, 1),
('箱包', @clothes_id, '🎒', 5, 1);

-- 二级分类 - 数码电器
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('手机通讯', @digital_id, '📱', 1, 1),
('电脑办公', @digital_id, '💻', 2, 1),
('数码配件', @digital_id, '🎧', 3, 1),
('智能设备', @digital_id, '⌚', 4, 1),
('家用电器', @digital_id, '📺', 5, 1);

-- 二级分类 - 美妆护肤
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('面部护肤', @beauty_id, '🧴', 1, 1),
('彩妆香水', @beauty_id, '💄', 2, 1),
('身体护理', @beauty_id, '🧼', 3, 1);

-- 二级分类 - 食品生鲜
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('新鲜水果', @food_id, '🍎', 1, 1),
('蔬菜蛋品', @food_id, '🥬', 2, 1),
('休闲零食', @food_id, '🍿', 3, 1);

-- 二级分类 - 家居生活
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('家纺布艺', @home_id, '🛏️', 1, 1),
('厨房用品', @home_id, '🍳', 2, 1),
('清洁用品', @home_id, '🧹', 3, 1);

-- 验证结果
SELECT '✅ 分类图标已修复（使用Emoji）' AS status;

-- 查看所有分类
SELECT 
    c1.id AS parent_id,
    c1.category_name AS parent_name,
    c1.icon AS parent_icon,
    c2.id AS child_id,
    c2.category_name AS child_name,
    c2.icon AS child_icon,
    c2.sort_order
FROM product_category c1
LEFT JOIN product_category c2 ON c1.id = c2.parent_id
WHERE c1.parent_id = 0
ORDER BY c1.sort_order, c2.sort_order;
