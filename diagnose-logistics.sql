USE mall_member;

-- 查看最近发货订单的详细信息和日志
SELECT 
    o.id,
    o.order_no,
    o.order_status,
    o.delivery_type,
    o.logistics_company,
    o.logistics_no,
    o.pickup_code,
    o.delivery_time,
    ol.operation,
    ol.remark,
    ol.create_time as log_time
FROM `order` o
LEFT JOIN order_log ol ON o.id = ol.order_id AND ol.operation LIKE '%发货%'
WHERE o.order_status = 3
ORDER BY o.id DESC
LIMIT 5;

-- 查看ID为28的订单的完整日志
SELECT 
    *
FROM order_log
WHERE order_id = 28
ORDER BY create_time DESC;
