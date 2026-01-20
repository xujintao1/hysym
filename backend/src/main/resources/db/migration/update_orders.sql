-- 为现有已支付但没有核销码的订单生成核销码和有效期
UPDATE `order` 
SET pickup_code = CONCAT('TH', 
    LPAD(CONV(SUBSTRING(MD5(CONCAT(id, order_no, NOW())), 1, 8), 16, 10) % 100000000, 8, '0'),
    LPAD(id % 10000, 4, '0'),
    LPAD(FLOOR(RAND() * 10000), 4, '0')),
    pickup_expire_time = DATE_ADD(COALESCE(pay_time, NOW()), INTERVAL 1 MONTH)
WHERE order_status = 2 
  AND pay_status = 1 
  AND (pickup_code IS NULL OR pickup_code = '');
