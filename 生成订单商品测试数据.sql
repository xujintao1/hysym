-- 生成订单商品测试数据
USE mall_member;

-- 为现有订单添加商品明细
-- order_item表字段：order_id, product_id, product_name, product_image, sku_id, sku_name, price, quantity, total_amount

-- 订单4: ORD202511170001 (张三, ¥299)
INSERT INTO order_item (order_id, product_id, product_name, product_image, sku_id, sku_name, price, quantity, total_amount, create_time, update_time)
VALUES 
(4, 101, '华为Mate 60 Pro', '/images/products/huawei-mate60.jpg', 1001, '曜金黑-12GB+512GB', 299.00, 1, 299.00, NOW(), NOW());

-- 订单5: ORD202511170002 (李四, ¥599)
INSERT INTO order_item (order_id, product_id, product_name, product_image, sku_id, sku_name, price, quantity, total_amount, create_time, update_time)
VALUES 
(5, 102, 'iPhone 15 Pro Max', '/images/products/iphone15.jpg', 1002, '深空黑色-256GB', 599.00, 1, 599.00, NOW(), NOW());

-- 订单8: ORD202511170003 (张三, ¥899)
INSERT INTO order_item (order_id, product_id, product_name, product_image, sku_id, sku_name, price, quantity, total_amount, create_time, update_time)
VALUES 
(8, 103, '小米14 Ultra', '/images/products/xiaomi14.jpg', 1003, '钛金属-16GB+1TB', 449.50, 2, 899.00, NOW(), NOW());

-- 订单9: ORD202511170004 (王五, ¥399)
INSERT INTO order_item (order_id, product_id, product_name, product_image, sku_id, sku_name, price, quantity, total_amount, create_time, update_time)
VALUES 
(9, 104, 'OPPO Find X7 Ultra', '/images/products/oppo-findx7.jpg', 1004, '大漠银月-12GB+256GB', 199.50, 2, 399.00, NOW(), NOW());

-- 订单10: ORD202511160001 (李四, ¥599)
INSERT INTO order_item (order_id, product_id, product_name, product_image, sku_id, sku_name, price, quantity, total_amount, create_time, update_time)
VALUES 
(10, 105, 'vivo X100 Pro', '/images/products/vivo-x100.jpg', 1005, '落日橙-12GB+512GB', 299.50, 2, 599.00, NOW(), NOW());

-- 验证数据
SELECT 
    oi.order_id AS '订单ID',
    o.order_no AS '订单号',
    oi.product_name AS '商品名称',
    oi.sku_name AS '规格',
    oi.price AS '单价',
    oi.quantity AS '数量',
    oi.total_amount AS '小计'
FROM order_item oi
LEFT JOIN `order` o ON oi.order_id = o.id
WHERE oi.order_id IN (4,5,8,9,10)
ORDER BY oi.order_id;

-- 统计
SELECT 
    COUNT(*) AS '订单商品总数',
    COUNT(DISTINCT order_id) AS '关联订单数',
    SUM(quantity) AS '商品总件数',
    SUM(total_amount) AS '商品总金额'
FROM order_item
WHERE order_id IN (4,5,8,9,10);
