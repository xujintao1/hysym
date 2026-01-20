-- 检查user_id=14的shop_id
SELECT id, nickname, shop_id FROM member_user WHERE id = 14;

-- 检查shop_id=1的订单
SELECT id, order_no, shop_id, user_id, total_amount, order_status, DATE(create_time) as order_date 
FROM `order` 
WHERE shop_id = 1 
ORDER BY create_time DESC 
LIMIT 5;

-- 检查今日订单
SELECT COUNT(*) as today_count, IFNULL(SUM(pay_amount), 0) as today_sales
FROM `order`
WHERE shop_id = 1 
AND DATE(create_time) = CURDATE()
AND order_status != 5;
