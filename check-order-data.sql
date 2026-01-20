-- 检查订单数据
SELECT COUNT(*) as total_orders FROM `order`;

SELECT COUNT(*) as paid_orders, SUM(pay_amount) as total_amount 
FROM `order` 
WHERE pay_status = 1;

SELECT * FROM `order` LIMIT 5;
