-- 1. 检查商户用户的shop_id
SELECT id, nickname, shop_id FROM member_user WHERE shop_id IS NOT NULL;

-- 2. 查看所有订单的shop_id分布
SELECT shop_id, COUNT(*) as count FROM `order` GROUP BY shop_id;

-- 3. 查看今天已支付且未取消的订单（shop_id=1）
SELECT id, order_no, shop_id, pay_status, order_status, pay_amount, create_time 
FROM `order` 
WHERE shop_id = 1 
  AND pay_status = 1 
  AND order_status != 5 
  AND DATE(create_time) = CURDATE()
ORDER BY create_time DESC;

-- 4. 查看所有已支付且未取消的订单（不限时间）
SELECT id, order_no, shop_id, pay_status, order_status, pay_amount, create_time 
FROM `order` 
WHERE shop_id = 1 
  AND pay_status = 1 
  AND order_status != 5 
ORDER BY create_time DESC
LIMIT 10;

-- 5. 查看订单的pay_status分布
SELECT pay_status, order_status, COUNT(*) as count 
FROM `order` 
WHERE shop_id = 1
GROUP BY pay_status, order_status;

-- ============================================================
-- 修复历史数据：将已退款订单状态从5改为6
-- ============================================================

-- 1. 查看需要修复的订单（已支付 + 已取消 + 有退款记录）
SELECT o.id, o.order_no, o.pay_status, o.order_status, o.refund_status, o.pay_amount,
       r.id as refund_id, r.status as refund_record_status, r.amount as refund_amount
FROM `order` o
LEFT JOIN refund r ON o.id = r.order_id AND r.status = 4
WHERE o.pay_status = 1 
  AND o.order_status = 5 
  AND r.id IS NOT NULL;

-- 2. 执行修复：将已退款的订单状态从5改为6
UPDATE `order` o
SET o.order_status = 6
WHERE o.pay_status = 1 
  AND o.order_status = 5 
  AND EXISTS (SELECT 1 FROM refund r WHERE r.order_id = o.id AND r.status = 4);

-- 3. 验证修复结果
SELECT order_status, COUNT(*) as count 
FROM `order` 
WHERE pay_status = 1
GROUP BY order_status;
