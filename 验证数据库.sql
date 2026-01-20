-- 验证所有表和数据
USE mall_member;

-- 1. 查看所有表
SHOW TABLES;

-- 2. 统计数据
SELECT '积分规则' as 表名, COUNT(*) as 数据量 FROM points_rule
UNION ALL
SELECT '导航管理', COUNT(*) FROM navigation
UNION ALL
SELECT '图标库', COUNT(*) FROM navigation_icon
UNION ALL
SELECT '退款', COUNT(*) FROM refund
UNION ALL
SELECT '物流公司', COUNT(*) FROM logistics_company
UNION ALL
SELECT '订单物流', COUNT(*) FROM order_logistics;

-- 3. 查看积分规则详情
SELECT id, rule_name, rule_type, points, valid_days, status FROM points_rule;

-- 4. 查看物流公司
SELECT id, code, name, status FROM logistics_company;

-- 5. 查看导航
SELECT id, name, type, target, sort_order, status FROM navigation;

-- 完成！
