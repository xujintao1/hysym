-- 查询订单详情和使用的优惠券信息
-- 根据订单号：ORD1674123231560341895

-- 1. 查询订单信息
SELECT 
    o.id AS order_id,
    o.order_no,
    o.coupon_id,
    o.discount_amount,
    o.total_amount,
    o.pay_amount,
    o.shop_id,
    o.order_status
FROM `order` o
WHERE o.order_no = 'ORD1674123231560341895';

-- 2. 查询订单使用的优惠券详细信息
SELECT 
    c.id AS coupon_id,
    c.name AS coupon_name,
    c.coupon_code,
    c.coupon_category,
    c.brand_name,
    c.shop_name,
    c.category_name,
    c.amount,
    c.min_amount,
    c.description
FROM `order` o
JOIN coupon c ON o.coupon_id = c.id
WHERE o.order_no = 'ORD1674123231560341895';

-- 3. 查询用户领取的优惠券记录
SELECT 
    uc.id AS user_coupon_id,
    uc.user_id,
    uc.coupon_id,
    c.name AS coupon_name,
    c.brand_name,
    c.shop_name,
    c.amount,
    c.min_amount,
    uc.status,
    uc.use_time,
    uc.create_time
FROM user_coupon uc
JOIN coupon c ON uc.coupon_id = c.id
WHERE uc.user_id = 14  -- 根据实际用户ID调整
ORDER BY uc.create_time DESC
LIMIT 10;

-- 4. 查询所有海澜之家相关的优惠券
SELECT 
    id,
    name,
    coupon_category,
    brand_name,
    shop_name,
    amount,
    min_amount,
    status
FROM coupon
WHERE name LIKE '%海澜%'
   OR brand_name LIKE '%海澜%'
   OR shop_name LIKE '%海澜%';

-- 5. 查询所有New Balance相关的优惠券
SELECT 
    id,
    name,
    coupon_category,
    brand_name,
    shop_name,
    amount,
    min_amount,
    status
FROM coupon
WHERE name LIKE '%New Balance%'
   OR brand_name LIKE '%New Balance%';
