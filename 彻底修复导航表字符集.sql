-- ========================================
-- 彻底修复导航表字符集问题
-- ========================================

-- 1. 修改navigation_items表的字符集和collation
ALTER TABLE navigation_items 
CONVERT TO CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 2. 清空表
TRUNCATE TABLE navigation_items;

-- 3. 设置会话字符集
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;
SET CHARACTER SET utf8mb4;

-- 4. 重新插入15个导航项（带正确的中文）
INSERT INTO navigation_items (id, name, icon, type, target, badge, sort_order, status) VALUES
-- 第1-5个：会员服务类
(1, '惠员', '/uploads/icons/member.svg', 'page', '/pages/member/index', NULL, 1, 1),
(2, '每日红包', '/uploads/icons/daily.svg', 'page', '/pages/red-packet/index', '新', 2, 1),
(3, '抽奖', '/uploads/icons/lottery.svg', 'page', '/pages/lottery/index', NULL, 3, 1),
(4, '洗衣', '/uploads/icons/laundry.svg', 'page', '/pages/service/laundry', NULL, 4, 1),
(5, '停车缴费', '/uploads/icons/parking.svg', 'page', '/pages/service/parking', NULL, 5, 1),

-- 第6-10个：营销活动类
(6, '领券', '/uploads/icons/coupon.svg', 'page', '/pages/coupon/list', NULL, 6, 1),
(7, '拼团', '/uploads/icons/group.svg', 'page', '/pages/group-buy/list', NULL, 7, 1),
(8, '天天双十一', '/uploads/icons/sale.svg', 'page', '/pages/flash-sale/list', 'HOT', 8, 1),
(9, '喵街好价', '/uploads/icons/price.svg', 'page', '/pages/good-price/list', NULL, 9, 1),
(10, '品类日', '/uploads/icons/category-day.svg', 'page', '/pages/category-day/index', NULL, 10, 1),

-- 第11-15个：商品分类馆
(11, '美妆馆', '/uploads/icons/beauty.svg', 'category', '61', NULL, 11, 1),
(12, '运动馆', '/uploads/icons/sports.svg', 'category', '84', NULL, 12, 1),
(13, '女装馆', '/uploads/icons/women.svg', 'category', '65', NULL, 13, 1),
(14, '童装馆', '/uploads/icons/kids.svg', 'category', '67', NULL, 14, 1),
(15, '家居馆', '/uploads/icons/home.svg', 'category', '63', NULL, 15, 1);

-- 5. 验证结果
SELECT '========== 导航列表（带中文名称） ==========' AS result;
SELECT 
    id,
    name AS '导航名称',
    type AS '类型',
    target AS '跳转目标',
    badge AS '角标',
    sort_order AS '排序',
    CASE status WHEN 1 THEN '启用' ELSE '禁用' END AS '状态'
FROM navigation_items
ORDER BY sort_order;

-- 6. 验证分类馆的关联（现在应该不会报错了）
SELECT '========== 分类馆关联验证 ==========' AS result;
SELECT 
    n.id,
    n.name AS '导航名称',
    n.target AS '分类ID',
    c.id AS '实际分类ID',
    c.category_name AS '分类名称',
    CONCAT('/pages/product/list?categoryId=', n.target) AS '小程序跳转路径'
FROM navigation_items n
LEFT JOIN product_category c ON n.target = CAST(c.id AS CHAR)
WHERE n.type = 'category'
ORDER BY n.sort_order;

-- 7. 检查字符集
SELECT '========== 字符集检查 ==========' AS result;
SELECT 
    TABLE_NAME AS '表名',
    TABLE_COLLATION AS 'Collation',
    CHARACTER_SET_NAME AS '字符集'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'mall_member'
  AND TABLE_NAME IN ('navigation_items', 'product_category');

-- 8. 统计信息
SELECT '========== 统计信息 ==========' AS result;
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS active_count,
    SUM(CASE WHEN type = 'page' THEN 1 ELSE 0 END) AS page_count,
    SUM(CASE WHEN type = 'category' THEN 1 ELSE 0 END) AS category_count,
    SUM(CASE WHEN badge IS NOT NULL AND badge != '' THEN 1 ELSE 0 END) AS badge_count
FROM navigation_items;
