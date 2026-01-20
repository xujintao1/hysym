-- 生成退款管理和购物车分析测试数据
USE mall_member;

-- ==================== 退款测试数据 ====================

-- 1. 待审核退款（3条）
-- refund表字段：refund_no, order_id, order_no, user_id, amount, reason, status, refund_method
INSERT INTO `refund` (refund_no, order_id, order_no, user_id, amount, reason, status, refund_method, create_time, update_time)
VALUES 
('RF202511170001', 8, 'ORD202511170003', 1, 299.00, '商品质量问题，要求退款', 1, 1, NOW(), NOW()),
('RF202511170002', 9, 'ORD202511170004', 3, 199.00, '商品不符合描述', 1, 1, NOW(), NOW()),
('RF202511170003', 10, 'ORD202511160001', 2, 599.00, '收到商品破损', 1, 1, DATE_SUB(NOW(), INTERVAL 1 HOUR), NOW());

-- 2. 已同意退款（2条）
INSERT INTO `refund` (refund_no, order_id, order_no, user_id, amount, reason, status, refund_method, audit_time, audit_remark, create_time, update_time)
VALUES 
('RF202511160001', 7, 'ORD202511150001', 1, 899.00, '不想要了', 2, 1, 
 DATE_SUB(NOW(), INTERVAL 1 DAY), '同意退款', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
('RF202511160002', 8, 'ORD202511170003', 1, 450.00, '尺码不合适', 2, 1, 
 DATE_SUB(NOW(), INTERVAL 12 HOUR), '同意退货退款', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW());

-- 3. 已拒绝退款（2条）
INSERT INTO `refund` (refund_no, order_id, order_no, user_id, amount, reason, status, refund_method, audit_time, audit_remark, create_time, update_time)
VALUES 
('RF202511150001', 6, 'ORD202511140001', 2, 399.00, '不喜欢', 3, 1, 
 DATE_SUB(NOW(), INTERVAL 2 DAY), '商品无质量问题，不符合退款条件', DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
('RF202511150002', 5, 'ORD202511130001', 3, 299.00, '价格太贵', 3, 1, 
 DATE_SUB(NOW(), INTERVAL 3 DAY), '非质量问题不予退款', DATE_SUB(NOW(), INTERVAL 4 DAY), NOW());

-- ==================== 购物车测试数据 ====================

-- 1. 活跃购物车数据（最近7天内添加，15条）
-- shopping_cart表字段：user_id, product_id, sku_id, quantity, selected
INSERT INTO `shopping_cart` (user_id, product_id, sku_id, quantity, selected, create_time, update_time)
VALUES 
-- 用户1的购物车（5件商品）
(1, 101, 1001, 1, 1, NOW(), NOW()),
(1, 102, 1002, 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(1, 103, 1003, 2, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(1, 104, 1004, 1, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(1, 105, 1005, 1, 0, DATE_SUB(NOW(), INTERVAL 4 DAY), NOW()),

-- 用户2的购物车（5件商品）
(2, 106, 1006, 1, 1, NOW(), NOW()),
(2, 107, 1007, 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(2, 108, 1008, 1, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(2, 109, 1009, 1, 0, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(2, 110, 1010, 1, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),

-- 用户3的购物车（5件商品）
(3, 111, 1011, 1, 1, NOW(), NOW()),
(3, 112, 1012, 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(3, 113, 1013, 1, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
(3, 114, 1014, 2, 1, DATE_SUB(NOW(), INTERVAL 4 DAY), NOW()),
(3, 115, 1015, 1, 0, DATE_SUB(NOW(), INTERVAL 6 DAY), NOW());

-- 2. 过期购物车数据（30天以上未下单，10条）
INSERT INTO `shopping_cart` (user_id, product_id, sku_id, quantity, selected, create_time, update_time)
VALUES 
-- 用户4的过期购物车（5件）
(4, 201, 2001, 1, 1, DATE_SUB(NOW(), INTERVAL 35 DAY), DATE_SUB(NOW(), INTERVAL 35 DAY)),
(4, 202, 2002, 2, 1, DATE_SUB(NOW(), INTERVAL 40 DAY), DATE_SUB(NOW(), INTERVAL 40 DAY)),
(4, 203, 2003, 1, 0, DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 45 DAY)),
(4, 204, 2004, 3, 1, DATE_SUB(NOW(), INTERVAL 50 DAY), DATE_SUB(NOW(), INTERVAL 50 DAY)),
(4, 205, 2005, 1, 1, DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 60 DAY)),

-- 用户5的过期购物车（5件）
(5, 206, 2006, 5, 1, DATE_SUB(NOW(), INTERVAL 32 DAY), DATE_SUB(NOW(), INTERVAL 32 DAY)),
(5, 207, 2007, 1, 0, DATE_SUB(NOW(), INTERVAL 38 DAY), DATE_SUB(NOW(), INTERVAL 38 DAY)),
(5, 208, 2008, 2, 1, DATE_SUB(NOW(), INTERVAL 42 DAY), DATE_SUB(NOW(), INTERVAL 42 DAY)),
(5, 209, 2009, 1, 1, DATE_SUB(NOW(), INTERVAL 55 DAY), DATE_SUB(NOW(), INTERVAL 55 DAY)),
(5, 210, 2010, 1, 0, DATE_SUB(NOW(), INTERVAL 70 DAY), DATE_SUB(NOW(), INTERVAL 70 DAY));

-- ==================== 验证数据 ====================

-- 查看退款统计
SELECT 
    status,
    CASE status
        WHEN 1 THEN '待审核'
        WHEN 2 THEN '已同意'
        WHEN 3 THEN '已拒绝'
    END AS '状态',
    COUNT(*) AS '数量',
    SUM(amount) AS '总金额'
FROM refund
GROUP BY status
ORDER BY status;

-- 查看购物车统计
SELECT 
    CASE 
        WHEN DATEDIFF(NOW(), create_time) <= 30 THEN '活跃'
        ELSE '过期'
    END AS '状态',
    COUNT(*) AS '商品数',
    COUNT(DISTINCT user_id) AS '用户数',
    SUM(quantity) AS '总数量'
FROM shopping_cart
GROUP BY CASE 
    WHEN DATEDIFF(NOW(), create_time) <= 30 THEN '活跃'
    ELSE '过期'
END;

-- 查看最新退款记录
SELECT 
    refund_no AS '退款单号',
    order_no AS '订单号',
    user_id AS '用户ID',
    amount AS '退款金额',
    CASE status
        WHEN 1 THEN '待审核'
        WHEN 2 THEN '已同意'
        WHEN 3 THEN '已拒绝'
    END AS '状态',
    reason AS '退款原因',
    create_time AS '申请时间'
FROM refund
ORDER BY create_time DESC
LIMIT 10;

-- 查看购物车商品分布
SELECT 
    product_id AS '商品ID',
    COUNT(*) AS '加入次数',
    SUM(quantity) AS '总数量'
FROM shopping_cart
WHERE DATEDIFF(NOW(), create_time) <= 30
GROUP BY product_id
ORDER BY COUNT(*) DESC
LIMIT 10;
