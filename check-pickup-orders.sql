-- 查看已核销订单的店铺分布
SELECT id, order_no, shop_id, user_id, pickup_code, order_status, pay_amount, confirm_time 
FROM `order` 
WHERE delivery_type=2 AND order_status=4 AND pickup_code IS NOT NULL 
ORDER BY confirm_time DESC 
LIMIT 10;

-- 查看各店铺的核销订单数量
SELECT shop_id, COUNT(*) as cnt 
FROM `order` 
WHERE delivery_type=2 AND order_status=4 AND pickup_code IS NOT NULL 
GROUP BY shop_id;

-- 查看商户用户信息
SELECT id, nickname, phone, shop_id, role FROM member_user WHERE shop_id IS NOT NULL LIMIT 10;
