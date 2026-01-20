-- ========================================
-- 一键修复所有表的中文显示问题
-- 包括：product_category、navigation_items、freight_template
-- ========================================

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- ==================== 1. 修复 product_category 表 ====================

SELECT '========== 修复 product_category 表 ==========' AS '';

-- 修改表字符集
ALTER TABLE product_category 
CONVERT TO CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 清空表
TRUNCATE TABLE product_category;

-- 重新插入26个分类数据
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

-- ==================== 2. 修复 navigation_items 表 ====================

SELECT '========== 修复 navigation_items 表 ==========' AS '';

-- 修改表字符集
ALTER TABLE navigation_items 
CONVERT TO CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 清空表
TRUNCATE TABLE navigation_items;

-- 重新插入15个导航项
INSERT INTO navigation_items (id, name, icon, type, target, badge, sort_order, status) VALUES
(1, '惠员', '/uploads/icons/member.svg', 'page', '/pages/member/index', NULL, 1, 1),
(2, '每日红包', '/uploads/icons/daily.svg', 'page', '/pages/red-packet/index', '新', 2, 1),
(3, '抽奖', '/uploads/icons/lottery.svg', 'page', '/pages/lottery/index', NULL, 3, 1),
(4, '洗衣', '/uploads/icons/laundry.svg', 'page', '/pages/service/laundry', NULL, 4, 1),
(5, '停车缴费', '/uploads/icons/parking.svg', 'page', '/pages/service/parking', NULL, 5, 1),
(6, '领券', '/uploads/icons/coupon.svg', 'page', '/pages/coupon/list', NULL, 6, 1),
(7, '拼团', '/uploads/icons/group.svg', 'page', '/pages/group-buy/list', NULL, 7, 1),
(8, '天天双十一', '/uploads/icons/sale.svg', 'page', '/pages/flash-sale/list', 'HOT', 8, 1),
(9, '喵街好价', '/uploads/icons/price.svg', 'page', '/pages/good-price/list', NULL, 9, 1),
(10, '品类日', '/uploads/icons/category-day.svg', 'page', '/pages/category-day/index', NULL, 10, 1),
(11, '美妆馆', '/uploads/icons/beauty.svg', 'category', '61', NULL, 11, 1),
(12, '运动馆', '/uploads/icons/sports.svg', 'category', '84', NULL, 12, 1),
(13, '女装馆', '/uploads/icons/women.svg', 'category', '65', NULL, 13, 1),
(14, '童装馆', '/uploads/icons/kids.svg', 'category', '67', NULL, 14, 1),
(15, '家居馆', '/uploads/icons/home.svg', 'category', '63', NULL, 15, 1);

-- ==================== 3. 修复 freight_template 表 ====================

SELECT '========== 修复 freight_template 表 ==========' AS '';

-- 修改表字符集
ALTER TABLE freight_template 
CONVERT TO CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 更新运费模板名称
UPDATE freight_template SET template_name = '江浙沪包邮模板' WHERE id = 1;
UPDATE freight_template SET template_name = '全国标准快递' WHERE id = 2;
UPDATE freight_template SET template_name = '偏远地区运费' WHERE id = 3;
UPDATE freight_template SET template_name = '同城配送' WHERE id = 4;
UPDATE freight_template SET template_name = '经济快递' WHERE id = 5;
UPDATE freight_template SET template_name = '次日达快递' WHERE id = 6;
UPDATE freight_template SET template_name = '重货物流' WHERE id = 7;
UPDATE freight_template SET template_name = '生鲜冷链配送' WHERE id = 8;
UPDATE freight_template SET template_name = '大件家具配送' WHERE id = 9;
UPDATE freight_template SET template_name = '超大件专线' WHERE id = 10;
UPDATE freight_template SET template_name = '标准运费模板A' WHERE id = 11;
UPDATE freight_template SET template_name = '标准运费模板B' WHERE id = 12;
UPDATE freight_template SET template_name = '标准运费模板C' WHERE id = 13;
UPDATE freight_template SET template_name = '标准运费模板D' WHERE id = 14;
UPDATE freight_template SET template_name = '标准运费模板E' WHERE id = 15;

-- ==================== 验证所有表 ====================

SELECT '========== 验证结果 ==========' AS '';

-- 验证分类表
SELECT '1. 分类表前5条:' AS '';
SELECT id, category_name, parent_id FROM product_category ORDER BY id LIMIT 5;

-- 验证导航表
SELECT '2. 导航表前5条:' AS '';
SELECT id, name, type, target FROM navigation_items ORDER BY id LIMIT 5;

-- 验证运费模板表
SELECT '3. 运费模板前5条:' AS '';
SELECT id, template_name, template_type FROM freight_template ORDER BY id LIMIT 5;

-- 统计信息
SELECT '========== 统计信息 ==========' AS '';
SELECT 
    '分类表' AS 表名,
    COUNT(*) AS 总数,
    SUM(CASE WHEN category_name IS NOT NULL AND category_name != '' THEN 1 ELSE 0 END) AS 有名称数量
FROM product_category
UNION ALL
SELECT 
    '导航表',
    COUNT(*),
    SUM(CASE WHEN name IS NOT NULL AND name != '' THEN 1 ELSE 0 END)
FROM navigation_items
UNION ALL
SELECT 
    '运费模板',
    COUNT(*),
    SUM(CASE WHEN template_name IS NOT NULL AND template_name != '' THEN 1 ELSE 0 END)
FROM freight_template;

-- 字符集验证
SELECT '========== 字符集验证 ==========' AS '';
SELECT 
    TABLE_NAME AS '表名',
    TABLE_COLLATION AS 'Collation'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'mall_member'
  AND TABLE_NAME IN ('product_category', 'navigation_items', 'freight_template')
ORDER BY TABLE_NAME;
