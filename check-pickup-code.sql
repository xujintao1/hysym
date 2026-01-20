-- 检查提货码 TH73499886-0046-4124 对应的订单

-- 1. 查询指定提货码的订单
SELECT '========== 查询提货码订单 ==========' AS info;
SELECT * FROM `order` WHERE pickup_code = 'TH73499886-0046-4124';

-- 2. 模糊查询包含部分提货码的订单
SELECT '========== 模糊查询提货码 ==========' AS info;
SELECT id, order_no, pickup_code, order_status, pay_status, delivery_type, create_time 
FROM `order` 
WHERE pickup_code LIKE '%TH73499886%' 
   OR pickup_code LIKE '%0046%'
   OR pickup_code LIKE '%4124%';

-- 3. 查看所有有提货码的订单（最近10条）
SELECT '========== 最近的提货码订单 ==========' AS info;
SELECT id, order_no, pickup_code, order_status, pay_status, delivery_type, create_time 
FROM `order` 
WHERE pickup_code IS NOT NULL AND pickup_code != ''
ORDER BY create_time DESC
LIMIT 10;

-- 4. 检查order表的pickup_code字段是否存在
SELECT '========== order表结构检查 ==========' AS info;
SHOW COLUMNS FROM `order` LIKE 'pickup_code';

-- 5. 统计提货码情况
SELECT '========== 提货码统计 ==========' AS info;
SELECT 
    COUNT(*) AS total_orders,
    COUNT(CASE WHEN pickup_code IS NOT NULL AND pickup_code != '' THEN 1 END) AS has_pickup_code,
    COUNT(CASE WHEN pickup_code IS NULL OR pickup_code = '' THEN 1 END) AS no_pickup_code,
    COUNT(CASE WHEN delivery_type = 2 THEN 1 END) AS pickup_orders,
    COUNT(CASE WHEN delivery_type = 1 THEN 1 END) AS delivery_orders
FROM `order`;

-- 6. 查看订单状态分布
SELECT '========== 订单状态分布 ==========' AS info;
SELECT 
    order_status,
    CASE order_status
        WHEN 1 THEN '待支付'
        WHEN 2 THEN '已支付'
        WHEN 3 THEN '待取货'
        WHEN 4 THEN '已完成'
        WHEN 5 THEN '已取消'
        ELSE '未知'
    END AS status_text,
    COUNT(*) AS count
FROM `order`
GROUP BY order_status;
