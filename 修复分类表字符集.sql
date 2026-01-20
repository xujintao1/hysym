-- 修复product_category表的字符集问题

-- 1. 备份当前数据
CREATE TABLE product_category_backup AS SELECT * FROM product_category;

-- 2. 修改表和字段的字符集为utf8mb4
ALTER TABLE product_category CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 3. 清空表（因为原有数据已经损坏）
TRUNCATE TABLE product_category;

-- 4. 重新插入正确的分类数据

-- 一级分类
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status) VALUES
(60, '服饰鞋包', 0, '👔', 1, 1),
(61, '美妆护肤', 0, '💄', 2, 1),
(62, '食品生鲜', 0, '🍎', 3, 1),
(63, '家居生活', 0, '🏠', 4, 1),
(64, '数码家电', 0, '📱', 5, 1);

-- 二级分类 - 服饰鞋包
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status) VALUES
(65, '女装', 60, '👗', 1, 1),
(66, '男装', 60, '👔', 2, 1),
(67, '童装', 60, '👶', 3, 1),
(68, '鞋靴', 60, '👞', 4, 1),
(69, '箱包', 60, '👜', 5, 1),
(84, '运动户外', 60, '⚽', 6, 1),
(85, '内衣配饰', 60, '🧤', 7, 1);

-- 二级分类 - 美妆护肤
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status) VALUES
(70, '面部护肤', 61, '🧴', 1, 1),
(71, '彩妆香水', 61, '💋', 2, 1),
(72, '身体护理', 61, '🛁', 3, 1),
(73, '美发护发', 61, '💇', 4, 1),
(74, '美容工具', 61, '🪒', 5, 1);

-- 二级分类 - 食品生鲜
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status) VALUES
(75, '水果蔬菜', 62, '🥬', 1, 1),
(76, '肉禽蛋奶', 62, '🥩', 2, 1),
(77, '休闲零食', 62, '🍿', 3, 1);

-- 二级分类 - 家居生活
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status) VALUES
(78, '家具', 63, '🛋️', 1, 1),
(79, '家纺', 63, '🛏️', 2, 1),
(80, '厨具', 63, '🍳', 3, 1);

-- 二级分类 - 数码家电
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status) VALUES
(81, '手机通讯', 64, '📱', 1, 1),
(82, '电脑办公', 64, '💻', 2, 1),
(83, '家用电器', 64, '📺', 3, 1);

-- 5. 验证数据
SELECT 
    c1.id AS parent_id,
    c1.category_name AS parent_name,
    c2.id AS child_id,
    c2.category_name AS child_name
FROM product_category c1
LEFT JOIN product_category c2 ON c2.parent_id = c1.id
WHERE c1.parent_id = 0
ORDER BY c1.sort_order, c2.sort_order;

-- 6. 确认字符集
SHOW CREATE TABLE product_category;
