-- ============================================
-- 会员用户测试数据（用于个人中心）
-- 插入用户资产、优惠券、订单数据
-- ============================================

USE mall_member;

-- 说明：请先查看当前登录用户的ID
-- SELECT id, openid, nickname FROM member_user WHERE openid IS NOT NULL ORDER BY id DESC LIMIT 5;
-- 然后将下面的 @user_id 设置为实际的用户ID

SET @user_id = 1;  -- ⚠️ 请修改为实际登录用户的ID

-- ============================================
-- 1. 更新用户资产数据
-- ============================================
UPDATE member_user 
SET 
    balance = 588.50,              -- 余额
    points = 1250,                 -- 积分
    total_consumption = 3680.00,   -- 累计消费
    level = 2,                     -- 会员等级
    growth_value = 3680,           -- 成长值
    update_time = NOW()
WHERE id = @user_id;

-- ============================================
-- 2. 插入用户优惠券（5张）
-- ============================================
-- 先删除旧数据
DELETE FROM user_coupon WHERE user_id = @user_id;

-- 插入新优惠券
INSERT INTO user_coupon (user_id, coupon_id, status, receive_time, expire_time, create_time, update_time) VALUES
(@user_id, 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), NOW(), NOW()),
(@user_id, 2, 1, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), NOW(), NOW()),
(@user_id, 3, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW()),
(@user_id, 5, 1, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), NOW(), NOW()),
(@user_id, 8, 1, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), NOW(), NOW());

-- ============================================
-- 3. 插入测试订单（9个订单，涵盖所有状态）
-- ============================================
-- 先删除旧订单
DELETE FROM order_item WHERE order_id IN (SELECT id FROM `order` WHERE user_id = @user_id);
DELETE FROM `order` WHERE user_id = @user_id;

-- 3.1 待付款订单（2个）orderStatus = 1
INSERT INTO `order` (
    order_no, user_id, shop_id, 
    total_amount, discount_amount, freight, pay_amount,
    receiver_name, receiver_phone, receiver_address,
    order_status, pay_status, delivery_type,
    remark, create_time, update_time
) VALUES
-- 待付款1
(CONCAT('ORD', DATE_FORMAT(NOW(), '%Y%m%d'), '001'), @user_id, 1,
 299.00, 30.00, 10.00, 279.00,
 '张三', '13800138000', '北京市朝阳区商贸城A区',
 1, 0, 1,
 '请尽快发货', NOW(), NOW()),
 
-- 待付款2
(CONCAT('ORD', DATE_FORMAT(NOW(), '%Y%m%d'), '002'), @user_id, 2,
 159.00, 0.00, 0.00, 159.00,
 '张三', '13800138000', '北京市朝阳区商贸城A区',
 1, 0, 1,
 '', DATE_SUB(NOW(), INTERVAL 1 HOUR), NOW());

-- 3.2 待收货订单（2个）orderStatus = 3
INSERT INTO `order` (
    order_no, user_id, shop_id,
    total_amount, discount_amount, freight, pay_amount,
    receiver_name, receiver_phone, receiver_address,
    order_status, pay_status, delivery_type,
    pay_time, ship_time, remark, create_time, update_time
) VALUES
-- 待收货1
(CONCAT('ORD', DATE_FORMAT(DATE_SUB(NOW(), INTERVAL 1 DAY), '%Y%m%d'), '001'), @user_id, 3,
 688.00, 88.00, 0.00, 600.00,
 '张三', '13800138000', '北京市朝阳区商贸城A区',
 3, 1, 1,
 DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 6 HOUR), 
 '已发货，请注意查收', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),

-- 待收货2
(CONCAT('ORD', DATE_FORMAT(DATE_SUB(NOW(), INTERVAL 2 DAY), '%Y%m%d'), '001'), @user_id, 1,
 399.00, 50.00, 10.00, 359.00,
 '张三', '13800138000', '北京市朝阳区商贸城A区',
 3, 1, 1,
 DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY),
 '', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW());

-- 3.3 待提货订单（1个）orderStatus = 4
INSERT INTO `order` (
    order_no, user_id, shop_id,
    total_amount, discount_amount, freight, pay_amount,
    receiver_name, receiver_phone, receiver_address,
    order_status, pay_status, delivery_type,
    pay_time, remark, create_time, update_time
) VALUES
(CONCAT('ORD', DATE_FORMAT(NOW(), '%Y%m%d'), '003'), @user_id, 5,
 128.00, 0.00, 0.00, 128.00,
 '张三', '13800138000', '商贸城A区自提点',
 4, 1, 2,
 DATE_SUB(NOW(), INTERVAL 3 HOUR),
 '自提订单，请凭提货码提货', DATE_SUB(NOW(), INTERVAL 3 HOUR), NOW());

-- 3.4 已完成订单（3个）orderStatus = 5
INSERT INTO `order` (
    order_no, user_id, shop_id,
    total_amount, discount_amount, freight, pay_amount,
    receiver_name, receiver_phone, receiver_address,
    order_status, pay_status, delivery_type,
    pay_time, ship_time, complete_time, 
    remark, create_time, update_time
) VALUES
-- 已完成1
(CONCAT('ORD', DATE_FORMAT(DATE_SUB(NOW(), INTERVAL 5 DAY), '%Y%m%d'), '001'), @user_id, 2,
 520.00, 0.00, 10.00, 530.00,
 '张三', '13800138000', '北京市朝阳区商贸城A区',
 5, 1, 1,
 DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY),
 '商品很好', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),

-- 已完成2
(CONCAT('ORD', DATE_FORMAT(DATE_SUB(NOW(), INTERVAL 10 DAY), '%Y%m%d'), '001'), @user_id, 3,
 890.00, 100.00, 0.00, 790.00,
 '张三', '13800138000', '北京市朝阳区商贸城A区',
 5, 1, 1,
 DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY),
 '五星好评', DATE_SUB(NOW(), INTERVAL 10 DAY), NOW()),

-- 已完成3
(CONCAT('ORD', DATE_FORMAT(DATE_SUB(NOW(), INTERVAL 15 DAY), '%Y%m%d'), '001'), @user_id, 1,
 1280.00, 180.00, 0.00, 1100.00,
 '张三', '13800138000', '北京市朝阳区商贸城A区',
 5, 1, 1,
 DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY),
 '', DATE_SUB(NOW(), INTERVAL 15 DAY), NOW());

-- 3.5 退款中订单（1个）orderStatus = 6
INSERT INTO `order` (
    order_no, user_id, shop_id,
    total_amount, discount_amount, freight, pay_amount,
    receiver_name, receiver_phone, receiver_address,
    order_status, pay_status, delivery_type,
    pay_time, refund_time, refund_reason,
    remark, create_time, update_time
) VALUES
(CONCAT('ORD', DATE_FORMAT(DATE_SUB(NOW(), INTERVAL 2 DAY), '%Y%m%d'), '002'), @user_id, 2,
 199.00, 0.00, 10.00, 209.00,
 '张三', '13800138000', '北京市朝阳区商贸城A区',
 6, 1, 1,
 DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 HOUR), '尺码不合适',
 '', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW());

-- ============================================
-- 4. 插入订单商品明细
-- ============================================
INSERT INTO order_item (order_id, product_id, product_name, product_image, price, quantity, total_amount, create_time, update_time)
SELECT 
    o.id,
    101 + (o.id % 20) as product_id,
    CONCAT('测试商品-', o.order_no) as product_name,
    'https://via.placeholder.com/200' as product_image,
    ROUND(o.total_amount / (1 + RAND()), 2) as price,
    1 as quantity,
    o.total_amount as total_amount,
    o.create_time,
    o.update_time
FROM `order` o
WHERE o.user_id = @user_id;

-- ============================================
-- 5. 验证数据
-- ============================================
SELECT '\n========== 用户资产数据 ==========' as '';
SELECT 
    id as 用户ID, 
    nickname as 昵称, 
    balance as 余额, 
    points as 积分, 
    total_consumption as 累计消费
FROM member_user 
WHERE id = @user_id;

SELECT '\n========== 优惠券数量 ==========' as '';
SELECT 
    COUNT(*) as 可用优惠券数量
FROM user_coupon 
WHERE user_id = @user_id 
  AND status = 1 
  AND expire_time > NOW();

SELECT '\n========== 订单状态统计 ==========' as '';
SELECT 
    CASE order_status
        WHEN 1 THEN '待付款(pending)'
        WHEN 3 THEN '待收货(shipped)'
        WHEN 4 THEN '待提货(pickup)'
        WHEN 5 THEN '已完成(completed)'
        WHEN 6 THEN '退款中(refund)'
        ELSE CONCAT('其他(', order_status, ')')
    END as 订单状态,
    COUNT(*) as 数量
FROM `order`
WHERE user_id = @user_id
GROUP BY order_status
ORDER BY order_status;

SELECT '\n========== 订单列表 ==========' as '';
SELECT 
    order_no as 订单号,
    CASE order_status
        WHEN 1 THEN '待付款'
        WHEN 3 THEN '待收货'
        WHEN 4 THEN '待提货'
        WHEN 5 THEN '已完成'
        WHEN 6 THEN '退款中'
    END as 状态,
    pay_amount as 实付金额,
    DATE_FORMAT(create_time, '%m-%d %H:%i') as 创建时间
FROM `order`
WHERE user_id = @user_id
ORDER BY create_time DESC;

COMMIT;

SELECT '\n✅ 测试数据插入完成！' as '';
SELECT '预期结果：' as '';
SELECT '- 余额：588.50元' as '';
SELECT '- 积分：1250分' as '';
SELECT '- 优惠券：5张' as '';
SELECT '- 待付款订单：2个' as '';
SELECT '- 待收货订单：2个' as '';
SELECT '- 待提货订单：1个' as '';
SELECT '- 已完成订单：3个' as '';
SELECT '- 退款中订单：1个' as '';
