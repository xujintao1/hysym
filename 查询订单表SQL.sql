-- ========================================
-- 订单表查询SQL大全
-- 数据库：mall_member
-- 表名：order (需要使用反引号)
-- 更新时间：2024-11-25
-- ========================================

USE mall_member;

-- ========================================
-- 1. 基础查询
-- ========================================

-- 1.1 查看所有订单
SELECT * FROM `order` ORDER BY create_time DESC;

-- 1.2 查看订单总数
SELECT COUNT(*) as total_count FROM `order`;

-- 1.3 查看订单表结构
DESCRIBE `order`;

-- 1.4 查看最近10个订单
SELECT 
    id,
    order_no,
    user_id,
    order_status,
    pay_status,
    total_amount,
    pay_amount,
    delivery_type,
    create_time
FROM `order` 
ORDER BY create_time DESC 
LIMIT 10;

-- ========================================
-- 2. 按状态查询订单
-- ========================================

-- 2.1 查看所有订单状态的分布
SELECT 
    order_status,
    COUNT(*) as count,
    CASE order_status
        WHEN 0 THEN '已取消'
        WHEN 1 THEN '待付款'
        WHEN 2 THEN '已支付/待提货'
        WHEN 3 THEN '已发货/待收货'
        WHEN 4 THEN '已完成'
        WHEN 5 THEN '已取消'
        WHEN 6 THEN '退款中'
        WHEN 7 THEN '已退款'
        ELSE '未知状态'
    END as status_name
FROM `order`
GROUP BY order_status
ORDER BY order_status;

-- 2.2 查看待付款订单 (status = 1)
SELECT 
    id,
    order_no,
    user_id,
    total_amount,
    create_time,
    TIMESTAMPDIFF(HOUR, create_time, NOW()) as hours_ago
FROM `order` 
WHERE order_status = 1
ORDER BY create_time DESC;

-- 2.3 查看已支付待提货订单 (status = 2)
SELECT 
    id,
    order_no,
    user_id,
    total_amount,
    pay_amount,
    pay_time,
    pickup_code,
    delivery_type
FROM `order` 
WHERE order_status = 2
ORDER BY pay_time DESC;

-- 2.4 查看已完成订单 (status = 4)
SELECT 
    id,
    order_no,
    user_id,
    total_amount,
    pay_amount,
    finish_time,
    create_time
FROM `order` 
WHERE order_status = 4
ORDER BY finish_time DESC;

-- 2.5 查看已取消订单 (status = 5)
SELECT 
    id,
    order_no,
    user_id,
    total_amount,
    cancel_reason,
    cancel_time,
    create_time
FROM `order` 
WHERE order_status = 5
ORDER BY cancel_time DESC;

-- ========================================
-- 3. 按用户查询订单
-- ========================================

-- 3.1 查看特定用户的所有订单 (修改user_id)
SELECT 
    id,
    order_no,
    order_status,
    CASE order_status
        WHEN 0 THEN '已取消'
        WHEN 1 THEN '待付款'
        WHEN 2 THEN '已支付/待提货'
        WHEN 3 THEN '已发货/待收货'
        WHEN 4 THEN '已完成'
        WHEN 5 THEN '已取消'
        ELSE '未知状态'
    END as status_name,
    total_amount,
    pay_amount,
    create_time
FROM `order` 
WHERE user_id = 14  -- 修改为实际用户ID
ORDER BY create_time DESC;

-- 3.2 查看特定用户的订单统计
SELECT 
    user_id,
    COUNT(*) as total_orders,
    SUM(CASE WHEN order_status = 1 THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN order_status = 2 THEN 1 ELSE 0 END) as paid_count,
    SUM(CASE WHEN order_status = 4 THEN 1 ELSE 0 END) as completed_count,
    SUM(CASE WHEN order_status = 5 THEN 1 ELSE 0 END) as cancelled_count,
    SUM(total_amount) as total_amount,
    SUM(CASE WHEN pay_status = 1 THEN pay_amount ELSE 0 END) as paid_amount
FROM `order` 
WHERE user_id = 14  -- 修改为实际用户ID
GROUP BY user_id;

-- 3.3 查看所有用户的订单统计
SELECT 
    user_id,
    COUNT(*) as total_orders,
    SUM(CASE WHEN order_status = 1 THEN 1 ELSE 0 END) as pending,
    SUM(CASE WHEN order_status = 2 THEN 1 ELSE 0 END) as paid,
    SUM(CASE WHEN order_status = 4 THEN 1 ELSE 0 END) as completed,
    SUM(CASE WHEN order_status = 5 THEN 1 ELSE 0 END) as cancelled,
    ROUND(AVG(total_amount), 2) as avg_amount
FROM `order`
GROUP BY user_id
ORDER BY total_orders DESC;

-- ========================================
-- 4. 按支付状态查询
-- ========================================

-- 4.1 查看支付状态分布
SELECT 
    pay_status,
    COUNT(*) as count,
    CASE pay_status
        WHEN 0 THEN '未支付'
        WHEN 1 THEN '已支付'
        WHEN 2 THEN '支付失败'
        ELSE '未知状态'
    END as pay_status_name
FROM `order`
GROUP BY pay_status;

-- 4.2 查看已支付订单
SELECT 
    id,
    order_no,
    user_id,
    total_amount,
    pay_amount,
    pay_method,
    pay_time,
    order_status
FROM `order` 
WHERE pay_status = 1
ORDER BY pay_time DESC;

-- 4.3 查看未支付但未取消的订单
SELECT 
    id,
    order_no,
    user_id,
    total_amount,
    create_time,
    TIMESTAMPDIFF(HOUR, create_time, NOW()) as hours_since_created
FROM `order` 
WHERE pay_status = 0 AND order_status NOT IN (0, 5)
ORDER BY create_time ASC;

-- ========================================
-- 5. 按时间查询订单
-- ========================================

-- 5.1 今日订单
SELECT 
    COUNT(*) as today_orders,
    SUM(CASE WHEN pay_status = 1 THEN pay_amount ELSE 0 END) as today_revenue
FROM `order` 
WHERE DATE(create_time) = CURDATE();

-- 5.2 本周订单
SELECT 
    COUNT(*) as week_orders,
    SUM(CASE WHEN pay_status = 1 THEN pay_amount ELSE 0 END) as week_revenue
FROM `order` 
WHERE YEARWEEK(create_time) = YEARWEEK(NOW());

-- 5.3 本月订单
SELECT 
    COUNT(*) as month_orders,
    SUM(CASE WHEN pay_status = 1 THEN pay_amount ELSE 0 END) as month_revenue
FROM `order` 
WHERE YEAR(create_time) = YEAR(NOW()) 
  AND MONTH(create_time) = MONTH(NOW());

-- 5.4 按日期统计订单
SELECT 
    DATE(create_time) as order_date,
    COUNT(*) as orders_count,
    SUM(total_amount) as total_amount,
    SUM(CASE WHEN pay_status = 1 THEN pay_amount ELSE 0 END) as paid_amount
FROM `order` 
WHERE create_time >= DATE_SUB(NOW(), INTERVAL 30 DAY)
GROUP BY DATE(create_time)
ORDER BY order_date DESC;

-- ========================================
-- 6. 按配送方式查询
-- ========================================

-- 6.1 查看配送方式分布
SELECT 
    delivery_type,
    COUNT(*) as count,
    CASE delivery_type
        WHEN 1 THEN '到店自提'
        WHEN 2 THEN '快递配送'
        ELSE '未知方式'
    END as delivery_name
FROM `order`
GROUP BY delivery_type;

-- 6.2 查看到店自提订单
SELECT 
    id,
    order_no,
    user_id,
    order_status,
    pickup_code,
    total_amount,
    create_time
FROM `order` 
WHERE delivery_type = 1
ORDER BY create_time DESC;

-- ========================================
-- 7. 金额相关查询
-- ========================================

-- 7.1 订单金额统计
SELECT 
    COUNT(*) as total_orders,
    MIN(total_amount) as min_amount,
    MAX(total_amount) as max_amount,
    ROUND(AVG(total_amount), 2) as avg_amount,
    SUM(total_amount) as total_sum,
    SUM(CASE WHEN pay_status = 1 THEN pay_amount ELSE 0 END) as paid_sum
FROM `order`;

-- 7.2 按金额区间统计订单
SELECT 
    CASE 
        WHEN total_amount < 50 THEN '0-50元'
        WHEN total_amount < 100 THEN '50-100元'
        WHEN total_amount < 200 THEN '100-200元'
        WHEN total_amount < 500 THEN '200-500元'
        ELSE '500元以上'
    END as amount_range,
    COUNT(*) as orders_count,
    SUM(total_amount) as total_amount
FROM `order`
GROUP BY amount_range
ORDER BY MIN(total_amount);

-- ========================================
-- 8. 高级查询
-- ========================================

-- 8.1 查找异常订单（已支付但金额不匹配）
SELECT 
    id,
    order_no,
    user_id,
    total_amount,
    pay_amount,
    (total_amount - pay_amount) as amount_diff
FROM `order` 
WHERE pay_status = 1 
  AND ABS(total_amount - pay_amount) > 0.01
ORDER BY amount_diff DESC;

-- 8.2 查找超时未支付订单（创建超过2小时但未支付）
SELECT 
    id,
    order_no,
    user_id,
    total_amount,
    create_time,
    TIMESTAMPDIFF(HOUR, create_time, NOW()) as hours_overdue
FROM `order` 
WHERE order_status = 1 
  AND pay_status = 0 
  AND create_time < DATE_SUB(NOW(), INTERVAL 2 HOUR)
ORDER BY create_time ASC;

-- 8.3 查找重复订单（同一用户短时间内相同金额）
SELECT 
    o1.id,
    o1.order_no,
    o1.user_id,
    o1.total_amount,
    o1.create_time,
    o2.id as duplicate_id,
    o2.order_no as duplicate_no,
    o2.create_time as duplicate_time
FROM `order` o1
JOIN `order` o2 ON o1.user_id = o2.user_id 
    AND o1.total_amount = o2.total_amount
    AND o1.id < o2.id
    AND ABS(TIMESTAMPDIFF(MINUTE, o1.create_time, o2.create_time)) < 60
ORDER BY o1.create_time DESC;

-- ========================================
-- 9. 订单详细信息查询（关联查询）
-- ========================================

-- 9.1 查询订单及其商品明细
SELECT 
    o.id,
    o.order_no,
    o.user_id,
    o.order_status,
    o.total_amount,
    oi.product_name,
    oi.quantity,
    oi.price,
    (oi.quantity * oi.price) as item_total
FROM `order` o
LEFT JOIN order_item oi ON o.id = oi.order_id
WHERE o.user_id = 14  -- 修改为实际用户ID
ORDER BY o.create_time DESC, oi.id ASC;

-- 9.2 查询订单操作日志
SELECT 
    o.order_no,
    ol.operation,
    ol.remark,
    ol.create_time,
    ol.operator_type
FROM `order` o
LEFT JOIN order_log ol ON o.id = ol.order_id
WHERE o.user_id = 14  -- 修改为实际用户ID
ORDER BY ol.create_time DESC;

-- ========================================
-- 10. 数据清理和维护
-- ========================================

-- 10.1 查找孤立的订单商品项（订单已删除但商品项还在）
SELECT oi.* 
FROM order_item oi
LEFT JOIN `order` o ON oi.order_id = o.id
WHERE o.id IS NULL;

-- 10.2 查找没有商品项的订单
SELECT o.*
FROM `order` o
LEFT JOIN order_item oi ON o.id = oi.order_id
WHERE oi.order_id IS NULL;

-- ========================================
-- Docker命令行执行示例
-- ========================================

-- 进入MySQL容器并选择数据库：
-- docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member

-- 执行单条查询：
-- docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT COUNT(*) FROM \`order\`;"

-- 导出查询结果到文件：
-- docker exec mall-member-mysql mysqldump -uroot -p123456 --single-transaction mall_member order > order_backup.sql

-- ========================================
-- 常用快捷查询
-- ========================================

-- 快速查看系统状态
SELECT 
    '订单总数' as metric, COUNT(*) as value FROM `order`
UNION ALL
SELECT 
    '待付款订单', COUNT(*) FROM `order` WHERE order_status = 1
UNION ALL
SELECT 
    '已完成订单', COUNT(*) FROM `order` WHERE order_status = 4
UNION ALL
SELECT 
    '总交易额', ROUND(SUM(CASE WHEN pay_status = 1 THEN pay_amount ELSE 0 END), 2) FROM `order`;

-- ========================================
-- 结束
-- ========================================
