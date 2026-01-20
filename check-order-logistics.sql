-- 检查订单表的物流相关字段数据
USE mall_member;

-- 1. 查看所有已发货订单的物流信息
SELECT 
    id,
    order_no,
    order_status,
    CASE 
        WHEN order_status = 1 THEN '待支付'
        WHEN order_status = 2 THEN '已支付/待发货'
        WHEN order_status = 3 THEN '已发货'
        WHEN order_status = 4 THEN '已完成'
        WHEN order_status = 5 THEN '已取消'
    END as status_name,
    delivery_type,
    CASE 
        WHEN delivery_type = 1 THEN '快递配送'
        WHEN delivery_type = 2 THEN '到店自提'
        ELSE 'NULL'
    END as delivery_name,
    logistics_company,
    logistics_no,
    pickup_code,
    delivery_time,
    create_time
FROM `order`
WHERE order_status IN (2, 3)  -- 已支付和已发货的订单
ORDER BY id DESC
LIMIT 10;

-- 2. 检查是否有物流信息为空的已发货订单
SELECT 
    COUNT(*) as count,
    '已发货但无物流信息的快递订单' as description
FROM `order`
WHERE order_status = 3 
  AND delivery_type = 1 
  AND (logistics_no IS NULL OR logistics_no = '');

-- 3. 检查是否有提货码为空的已发货自提订单
SELECT 
    COUNT(*) as count,
    '已发货但无提货码的自提订单' as description
FROM `order`
WHERE order_status = 3 
  AND delivery_type = 2 
  AND (pickup_code IS NULL OR pickup_code = '');
