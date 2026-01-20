-- ========================================
-- 导入小程序首页15个默认导航项
-- ========================================

-- 设置字符集
SET NAMES utf8mb4;

-- 清空现有导航数据（可选，如果需要重新导入）
-- TRUNCATE TABLE navigation_items;

-- 插入15个默认导航项
-- 注意：icon字段暂时使用占位符，后续需要上传实际图标并更新
INSERT INTO navigation_items (name, icon, type, target, badge, sort_order, status) VALUES
-- 第1-5个：会员服务类
('惠员', '/uploads/icons/member.svg', 'page', '/pages/member/index', NULL, 1, 1),
('每日红包', '/uploads/icons/daily.svg', 'page', '/pages/red-packet/index', '新', 2, 1),
('抽奖', '/uploads/icons/lottery.svg', 'page', '/pages/lottery/index', NULL, 3, 1),
('洗衣', '/uploads/icons/laundry.svg', 'page', '/pages/service/laundry', NULL, 4, 1),
('停车缴费', '/uploads/icons/parking.svg', 'page', '/pages/service/parking', NULL, 5, 1),

-- 第6-10个：营销活动类
('领券', '/uploads/icons/coupon.svg', 'page', '/pages/coupon/list', NULL, 6, 1),
('拼团', '/uploads/icons/group.svg', 'page', '/pages/group-buy/list', NULL, 7, 1),
('天天双十一', '/uploads/icons/sale.svg', 'page', '/pages/flash-sale/list', 'HOT', 8, 1),
('喵街好价', '/uploads/icons/price.svg', 'page', '/pages/good-price/list', NULL, 9, 1),
('品类日', '/uploads/icons/category-day.svg', 'page', '/pages/category-day/index', NULL, 10, 1),

-- 第11-15个：商品分类馆
('美妆馆', '/uploads/icons/beauty.svg', 'category', '61', NULL, 11, 1),
('运动馆', '/uploads/icons/sports.svg', 'category', '84', NULL, 12, 1),
('女装馆', '/uploads/icons/women.svg', 'category', '65', NULL, 13, 1),
('童装馆', '/uploads/icons/kids.svg', 'category', '67', NULL, 14, 1),
('家居馆', '/uploads/icons/home.svg', 'category', '63', NULL, 15, 1)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  icon = VALUES(icon),
  type = VALUES(type),
  target = VALUES(target),
  badge = VALUES(badge),
  sort_order = VALUES(sort_order),
  status = VALUES(status);

-- 验证导入结果
SELECT '========== 导入结果 ==========' AS '';
SELECT 
    id,
    name,
    type,
    target,
    badge,
    sort_order,
    status,
    CASE 
        WHEN type = 'page' THEN '小程序页面'
        WHEN type = 'category' THEN '商品分类'
        WHEN type = 'external' THEN '外部链接'
        WHEN type = 'activity' THEN '营销活动'
        ELSE type
    END AS type_name,
    CASE 
        WHEN status = 1 THEN '启用'
        ELSE '禁用'
    END AS status_name
FROM navigation_items
ORDER BY sort_order;

-- 统计信息
SELECT '========== 统计信息 ==========' AS '';
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS active_count,
    SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) AS inactive_count,
    SUM(CASE WHEN type = 'page' THEN 1 ELSE 0 END) AS page_count,
    SUM(CASE WHEN type = 'category' THEN 1 ELSE 0 END) AS category_count,
    SUM(CASE WHEN badge IS NOT NULL THEN 1 ELSE 0 END) AS badge_count
FROM navigation_items;

-- 导航类型分布
SELECT '========== 导航类型分布 ==========' AS '';
SELECT 
    type,
    COUNT(*) AS count,
    GROUP_CONCAT(name ORDER BY sort_order SEPARATOR ', ') AS items
FROM navigation_items
GROUP BY type
ORDER BY count DESC;
