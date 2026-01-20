-- 验证导航项的跳转目标
SET NAMES utf8mb4;

SELECT '========== 验证所有导航项的跳转目标 ==========' AS '';

SELECT 
    id,
    name AS '导航名称',
    type AS '类型',
    target AS '跳转目标',
    CASE type
        WHEN 'page' THEN '小程序页面路径'
        WHEN 'category' THEN CONCAT('商品分类ID (', target, ')')
        WHEN 'external' THEN '外部链接URL'
        WHEN 'activity' THEN CONCAT('活动ID (', target, ')')
        ELSE '未知类型'
    END AS '跳转说明',
    badge AS '角标',
    sort_order AS '排序',
    CASE status
        WHEN 1 THEN '启用'
        ELSE '禁用'
    END AS '状态'
FROM navigation_items
ORDER BY sort_order;

-- 检查target字段是否为空
SELECT '========== 检查空target ==========' AS '';
SELECT 
    id,
    name,
    type,
    target,
    CASE 
        WHEN target IS NULL THEN '❌ target为NULL'
        WHEN target = '' THEN '❌ target为空字符串'
        WHEN LENGTH(target) = 0 THEN '❌ target长度为0'
        ELSE CONCAT('✅ target有值: ', target)
    END AS 'target状态'
FROM navigation_items
ORDER BY sort_order;

-- 验证分类ID是否存在
SELECT '========== 验证分类ID是否存在 ==========' AS '';
SELECT 
    n.id,
    n.name AS '导航名称',
    n.target AS '分类ID',
    c.id AS '实际分类ID',
    c.category_name AS '分类名称',
    CASE 
        WHEN c.id IS NOT NULL THEN '✅ 分类存在'
        ELSE '❌ 分类不存在'
    END AS '验证结果'
FROM navigation_items n
LEFT JOIN product_category c ON n.target = CAST(c.id AS CHAR)
WHERE n.type = 'category'
ORDER BY n.sort_order;
