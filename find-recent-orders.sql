-- 查询最近的订单（包含优惠券信息）
SELECT 
    o.id AS order_id,
    o.order_no,
    o.user_id,
    o.coupon_id,
    o.discount_amount,
    o.total_amount,
    o.pay_amount,
    o.order_status,
    o.create_time,
    c.id AS coupon_table_id,
    c.name AS coupon_name,
    c.brand_name,
    c.shop_name,
    c.amount AS coupon_amount,
    c.min_amount
FROM `order` o
LEFT JOIN coupon c ON o.coupon_id = c.id
WHERE o.coupon_id IS NOT NULL
ORDER BY o.create_time DESC
LIMIT 10;

-- 查询用户ID=14的最近订单
SELECT 
    o.id AS order_id,
    o.order_no,
    o.user_id,
    o.coupon_id,
    o.discount_amount,
    o.total_amount,
    o.pay_amount,
    o.order_status,
    o.create_time,
    c.name AS coupon_name
FROM `order` o
LEFT JOIN coupon c ON o.coupon_id = c.id
WHERE o.user_id = 14
ORDER BY o.create_time DESC
LIMIT 10;

-- 查询订单号包含特定模式的订单
SELECT 
    o.id AS order_id,
    o.order_no,
    o.coupon_id,
    o.discount_amount,
    c.name AS coupon_name,
    c.brand_name,
    c.shop_name
FROM `order` o
LEFT JOIN coupon c ON o.coupon_id = c.id
WHERE o.order_no LIKE '%674123231560341895%'
   OR o.order_no LIKE '%ORD%674%'
ORDER BY o.create_time DESC;
