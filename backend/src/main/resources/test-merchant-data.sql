-- 为商户(shop_id=1)创建测试订单数据

-- 1. 创建一些订单
INSERT INTO `order` (order_no, user_id, shop_id, total_amount, pay_amount, order_status, payment_type, order_source, pickup_code, create_time, update_time, deleted)
VALUES
('ORD2025112901', 15, 1, 299.00, 299.00, 2, 1, 1, '123456', NOW(), NOW(), 0),
('ORD2025112902', 16, 1, 599.00, 599.00, 2, 1, 1, '123457', NOW(), NOW(), 0),
('ORD2025112903', 17, 1, 199.00, 199.00, 3, 1, 1, NULL, NOW(), NOW(), 0),
('ORD2025112904', 18, 1, 899.00, 899.00, 2, 2, 2, NULL, NOW(), NOW(), 0),
('ORD2025112905', 19, 1, 399.00, 399.00, 1, 1, 1, NULL, NOW(), NOW(), 0);

-- 2. 为订单创建订单项
INSERT INTO `order_item` (order_id, product_id, product_name, product_image, price, quantity, total_amount, create_time, update_time)
SELECT 
    o.id,
    p.id,
    p.product_name,
    p.main_image,
    p.price,
    1,
    p.price,
    NOW(),
    NOW()
FROM `order` o
CROSS JOIN product p
WHERE o.order_no IN ('ORD2025112901', 'ORD2025112902', 'ORD2025112903', 'ORD2025112904', 'ORD2025112905')
AND p.shop_id = 1
LIMIT 5;

-- 3. 创建一些退款测试数据
INSERT INTO refund (refund_no, order_id, order_no, user_id, amount, reason, images, status, create_time, update_time, deleted)
SELECT 
    CONCAT('REF', DATE_FORMAT(NOW(), '%Y%m%d'), LPAD(o.id, 4, '0')),
    o.id,
    o.order_no,
    o.user_id,
    o.pay_amount,
    '商品质量问题',
    '',
    1,
    NOW(),
    NOW(),
    0
FROM `order` o
WHERE o.order_no IN ('ORD2025112903')
LIMIT 1;

-- 4. 确保user_id=14的shop_id=1
UPDATE member_user SET shop_id = 1 WHERE id = 14;

-- 5. 查看结果
SELECT 'Orders for shop_id=1:' as info;
SELECT id, order_no, user_id, shop_id, total_amount, order_status, order_source, pickup_code 
FROM `order` 
WHERE shop_id = 1 
ORDER BY create_time DESC 
LIMIT 10;

SELECT 'Refunds for shop_id=1:' as info;
SELECT r.id, r.refund_no, r.order_no, r.amount, r.status 
FROM refund r
INNER JOIN `order` o ON r.order_id = o.id
WHERE o.shop_id = 1;
