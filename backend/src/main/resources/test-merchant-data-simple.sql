-- 为商户(shop_id=1)创建测试订单数据 (简化版)

-- 1. 确保user_id=14的shop_id=1
UPDATE member_user SET shop_id = 1 WHERE id = 14;

-- 2. 创建一些今日订单 (使用最少必需字段)
INSERT INTO `order` (order_no, user_id, shop_id, total_amount, pay_amount, order_status, payment_type, order_source, pickup_code, create_time, deleted)
VALUES
('ORD2025112901001', 14, 1, 299.00, 299.00, 2, 1, 1, '100001', NOW(), 0),
('ORD2025112901002', 14, 1, 599.00, 599.00, 2, 1, 1, '100002', NOW(), 0),
('ORD2025112901003', 14, 1, 199.00, 199.00, 3, 1, 1, NULL, NOW(), 0),
('ORD2025112901004', 14, 1, 899.00, 899.00, 2, 2, 2, NULL, NOW(), 0),
('ORD2025112901005', 14, 1, 399.00, 399.00, 1, 1, 1, NULL, NOW(), 0)
ON DUPLICATE KEY UPDATE order_no=order_no;

-- 3. 查看插入结果
SELECT COUNT(*) as total_orders FROM `order` WHERE shop_id = 1;
