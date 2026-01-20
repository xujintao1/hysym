-- 检查user_id=14的shop_id
SELECT id, username, shop_id FROM member_user WHERE id = 14;

-- 检查shop_id=1的订单
SELECT id, order_no, shop_id, user_id, total_amount, order_status, DATE(create_time) as order_date, create_time 
FROM `order` 
WHERE shop_id = 1 
ORDER BY create_time DESC 
LIMIT 10;

-- 检查今日订单
SELECT COUNT(*) as today_count, SUM(pay_amount) as today_sales
FROM `order`
WHERE shop_id = 1 
AND DATE(create_time) = CURDATE()
AND order_status != 5;

-- 检查所有订单的shop_id分布
SELECT shop_id, COUNT(*) as count 
FROM `order` 
GROUP BY shop_id;
