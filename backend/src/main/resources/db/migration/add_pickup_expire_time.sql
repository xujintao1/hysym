-- 添加核销有效期字段
ALTER TABLE `order` ADD COLUMN pickup_expire_time DATETIME DEFAULT NULL COMMENT '核销有效期' AFTER pickup_code;

-- 为现有已支付订单生成核销码和有效期（如果还没有核销码）
UPDATE `order` 
SET pickup_code = CONCAT('TH', LPAD(FLOOR(RAND() * 100000000), 8, '0'), LPAD(id % 10000, 4, '0'), LPAD(FLOOR(RAND() * 10000), 4, '0')),
    pickup_expire_time = DATE_ADD(pay_time, INTERVAL 1 MONTH)
WHERE order_status = 2 
  AND pay_status = 1 
  AND (pickup_code IS NULL OR pickup_code = '')
  AND pay_time IS NOT NULL;
