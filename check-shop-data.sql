-- 检查订单的店铺关联情况
SELECT 
    o.id, 
    o.order_no, 
    o.shop_id,
    s.shop_name
FROM `order` o
LEFT JOIN shop s ON o.shop_id = s.id
WHERE o.pay_status = 1
ORDER BY o.create_time DESC
LIMIT 20;

-- 检查有多少订单没有店铺
SELECT 
    COUNT(*) as total,
    SUM(CASE WHEN shop_id IS NULL OR shop_id = 0 THEN 1 ELSE 0 END) as no_shop,
    SUM(CASE WHEN shop_id > 0 THEN 1 ELSE 0 END) as has_shop
FROM `order`
WHERE pay_status = 1;

-- 检查店铺表数据
SELECT id, shop_name FROM shop WHERE deleted = 0 LIMIT 10;
