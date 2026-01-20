-- ============================================================
-- 修复历史数据：将已退款订单状态从5改为6
-- 执行方式：在MySQL中执行此脚本
-- ============================================================

-- 1. 查看需要修复的订单（已支付 + 已取消 + 有已完成的退款记录）
SELECT o.id, o.order_no, o.pay_status, o.order_status, o.refund_status, o.pay_amount,
       r.id as refund_id, r.status as refund_record_status, r.amount as refund_amount
FROM `order` o
INNER JOIN refund r ON o.id = r.order_id AND r.status = 4
WHERE o.pay_status = 1 
  AND o.order_status = 5;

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
