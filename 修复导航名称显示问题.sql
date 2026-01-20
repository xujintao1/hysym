-- ========================================
-- 修复导航名称显示问题
-- ========================================

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 更新导航项的名称
UPDATE navigation_items SET name = '惠员' WHERE id = 1;
UPDATE navigation_items SET name = '每日红包' WHERE id = 2;
UPDATE navigation_items SET name = '抽奖' WHERE id = 3;
UPDATE navigation_items SET name = '洗衣' WHERE id = 4;
UPDATE navigation_items SET name = '停车缴费' WHERE id = 5;
UPDATE navigation_items SET name = '领券' WHERE id = 6;
UPDATE navigation_items SET name = '拼团' WHERE id = 7;
UPDATE navigation_items SET name = '天天双十一' WHERE id = 8;
UPDATE navigation_items SET name = '喵街好价' WHERE id = 9;
UPDATE navigation_items SET name = '品类日' WHERE id = 10;
UPDATE navigation_items SET name = '美妆馆' WHERE id = 11;
UPDATE navigation_items SET name = '运动馆' WHERE id = 12;
UPDATE navigation_items SET name = '女装馆' WHERE id = 13;
UPDATE navigation_items SET name = '童装馆' WHERE id = 14;
UPDATE navigation_items SET name = '家居馆' WHERE id = 15;

-- 验证结果
SELECT '========== 修复后的导航列表 ==========' AS '';
SELECT 
    id,
    name AS '导航名称',
    type AS '类型',
    target AS '跳转目标',
    badge AS '角标',
    sort_order AS '排序',
    CASE status
        WHEN 1 THEN '启用'
        ELSE '禁用'
    END AS '状态'
FROM navigation_items
ORDER BY sort_order;

-- 详细显示分类馆的信息
SELECT '========== 5个分类馆详情 ==========' AS '';
SELECT 
    n.id,
    n.name AS '导航名称',
    n.target AS '分类ID',
    c.category_name AS '分类名称',
    CONCAT('/pages/product/list?categoryId=', n.target) AS '小程序跳转路径'
FROM navigation_items n
LEFT JOIN product_category c ON n.target = CAST(c.id AS CHAR)
WHERE n.type = 'category'
ORDER BY n.sort_order;
