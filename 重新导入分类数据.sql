-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 清空现有数据
TRUNCATE TABLE product_category;

-- 插入正确的分类数据
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status) VALUES
-- 一级分类
(60, '服饰鞋包', 0, '👔', 1, 1),
(61, '美妆护肤', 0, '💄', 2, 1),
(62, '食品生鲜', 0, '🍎', 3, 1),
(63, '家居生活', 0, '🏠', 4, 1),
(64, '数码家电', 0, '📱', 5, 1),

-- 二级分类 - 服饰鞋包
(65, '女装', 60, '👗', 1, 1),
(66, '男装', 60, '👔', 2, 1),
(67, '童装', 60, '👶', 3, 1),
(68, '鞋靴', 60, '👞', 4, 1),
(69, '箱包', 60, '👜', 5, 1),
(84, '运动户外', 60, '⚽', 6, 1),
(85, '内衣配饰', 60, '🧤', 7, 1),

-- 二级分类 - 美妆护肤
(70, '面部护肤', 61, '🧴', 1, 1),
(71, '彩妆香水', 61, '💋', 2, 1),
(72, '身体护理', 61, '🛁', 3, 1),
(73, '美发护发', 61, '💇', 4, 1),
(74, '美容工具', 61, '🪒', 5, 1),

-- 二级分类 - 食品生鲜
(75, '水果蔬菜', 62, '🥬', 1, 1),
(76, '肉禽蛋奶', 62, '🥩', 2, 1),
(77, '休闲零食', 62, '🍿', 3, 1),

-- 二级分类 - 家居生活
(78, '家具', 63, '🛋️', 1, 1),
(79, '家纺', 63, '🛏️', 2, 1),
(80, '厨具', 63, '🍳', 3, 1),

-- 二级分类 - 数码家电
(81, '手机通讯', 64, '📱', 1, 1),
(82, '电脑办公', 64, '💻', 2, 1),
(83, '家用电器', 64, '📺', 3, 1);

-- 验证数据
SELECT '========== 验证分类数据 ==========' AS '';
SELECT id, category_name, parent_id, icon FROM product_category ORDER BY parent_id, sort_order;

SELECT '========== 统计信息 ==========' AS '';
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN parent_id = 0 THEN 1 ELSE 0 END) AS level1_count,
    SUM(CASE WHEN parent_id != 0 THEN 1 ELSE 0 END) AS level2_count
FROM product_category;

SELECT '========== 检查ID=60的记录 ==========' AS '';
SELECT id, category_name, parent_id FROM product_category WHERE id = 60;
