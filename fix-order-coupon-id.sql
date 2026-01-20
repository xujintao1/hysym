-- 修复订单的优惠券ID错误
-- 问题：订单的coupon_id保存的是user_coupon.id，而不是coupon.id

-- 1. 查看需要修复的订单（预览）
SELECT 
    o.id AS order_id,
    o.order_no,
    o.coupon_id AS wrong_coupon_id,
    uc.coupon_id AS correct_coupon_id,
    c.name AS coupon_name
FROM `order` o
JOIN user_coupon uc ON o.coupon_id = uc.id
JOIN coupon c ON uc.coupon_id = c.id
WHERE o.coupon_id IS NOT NULL;

-- 2. 修复订单ID=12的优惠券ID
-- 当前：coupon_id=5（user_coupon.id）
-- 应该：coupon_id=28（实际的coupon.id）
UPDATE `order` o
JOIN user_coupon uc ON o.coupon_id = uc.id
SET o.coupon_id = uc.coupon_id
WHERE o.id = 12;

-- 3. 修复订单ID=11的优惠券ID
UPDATE `order` o
JOIN user_coupon uc ON o.coupon_id = uc.id
SET o.coupon_id = uc.coupon_id
WHERE o.id = 11;

-- 4. 批量修复所有错误的订单（慎用！）
-- UPDATE `order` o
-- JOIN user_coupon uc ON o.coupon_id = uc.id
-- SET o.coupon_id = uc.coupon_id
-- WHERE o.coupon_id < 100;  -- 假设user_coupon.id都小于100

-- 5. 验证修复结果
SELECT 
    o.id AS order_id,
    o.order_no,
    o.coupon_id,
    o.discount_amount,
    c.name AS coupon_name,
    c.brand_name,
    c.shop_name,
    c.amount,
    c.min_amount
FROM `order` o
JOIN coupon c ON o.coupon_id = c.id
WHERE o.id IN (11, 12);
