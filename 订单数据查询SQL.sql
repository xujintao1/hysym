-- ========================================
-- 订单数据查询SQL语句
-- 创建时间：2024-11-24
-- ========================================

-- 1. 查看所有订单状态的统计（全部用户）
SELECT 
    order_status,
    COUNT(*) as count,
    CASE order_status
        WHEN 0 THEN '已取消'
        WHEN 1 THEN '待付款'
        WHEN 2 THEN '已支付'
        WHEN 3 THEN '待收货'
        WHEN 4 THEN '待提货'
        WHEN 5 THEN '已完成'
        WHEN 6 THEN '退款中'
        WHEN 7 THEN '已退款'
        ELSE '未知状态'
    END as status_name
FROM mall_member.`order`
GROUP BY order_status
ORDER BY order_status;

-- 2. 查看特定用户的订单统计（修改user_id）
SELECT 
    order_status,
    COUNT(*) as count,
    CASE order_status
        WHEN 0 THEN '已取消'
        WHEN 1 THEN '待付款'
        WHEN 2 THEN '已支付'
        WHEN 3 THEN '待收货'
        WHEN 4 THEN '待提货'
        WHEN 5 THEN '已完成'
        WHEN 6 THEN '退款中'
        WHEN 7 THEN '已退款'
        ELSE '未知状态'
    END as status_name
FROM mall_member.`order`
WHERE user_id = 14  -- 修改为您的用户ID
GROUP BY order_status
ORDER BY order_status;

-- 3. 查看特定用户的所有订单详情
SELECT 
    id,
    order_no,
    user_id,
    order_status,
    CASE order_status
        WHEN 0 THEN '已取消'
        WHEN 1 THEN '待付款'
        WHEN 2 THEN '已支付'
        WHEN 3 THEN '待收货'
        WHEN 4 THEN '待提货'
        WHEN 5 THEN '已完成'
        WHEN 6 THEN '退款中'
        WHEN 7 THEN '已退款'
        ELSE '未知状态'
    END as status_name,
    delivery_type,
    CASE delivery_type
        WHEN 1 THEN '到店自提'
        WHEN 2 THEN '快递配送'
        ELSE '未知'
    END as delivery_name,
    total_amount,
    pay_amount,
    create_time
FROM mall_member.`order`
WHERE user_id = 14  -- 修改为您的用户ID
ORDER BY create_time DESC;

-- 4. 查看待提货的订单（order_status = 4）
SELECT 
    id,
    order_no,
    user_id,
    order_status,
    delivery_type,
    total_amount,
    pay_amount,
    pickup_code,
    create_time,
    pay_time
FROM mall_member.`order`
WHERE order_status = 4
ORDER BY create_time DESC;

-- 5. 查看待付款的订单（order_status = 1）
SELECT 
    id,
    order_no,
    user_id,
    order_status,
    total_amount,
    pay_amount,
    create_time
FROM mall_member.`order`
WHERE order_status = 1
ORDER BY create_time DESC;

-- 6. 查看已完成的订单（order_status = 5）
SELECT 
    id,
    order_no,
    user_id,
    order_status,
    total_amount,
    pay_amount,
    finish_time,
    create_time
FROM mall_member.`order`
WHERE order_status = 5
ORDER BY finish_time DESC;

-- 7. 查看某个用户的待提货订单详情
SELECT 
    o.id,
    o.order_no,
    o.user_id,
    o.order_status,
    o.delivery_type,
    o.total_amount,
    o.pay_amount,
    o.pickup_code,
    o.create_time,
    o.pay_time,
    oi.product_name,
    oi.quantity,
    oi.price
FROM mall_member.`order` o
LEFT JOIN mall_member.order_item oi ON o.id = oi.order_id
WHERE o.user_id = 14  -- 修改为您的用户ID
  AND o.order_status = 4
ORDER BY o.create_time DESC;

-- 8. 查看所有用户及其订单统计
SELECT 
    user_id,
    COUNT(*) as total_orders,
    SUM(CASE WHEN order_status = 1 THEN 1 ELSE 0 END) as pending,
    SUM(CASE WHEN order_status = 4 THEN 1 ELSE 0 END) as pickup,
    SUM(CASE WHEN order_status = 5 THEN 1 ELSE 0 END) as completed,
    SUM(CASE WHEN order_status IN (6,7) THEN 1 ELSE 0 END) as refund
FROM mall_member.`order`
GROUP BY user_id
ORDER BY user_id;

-- 9. 查看订单表结构
SHOW COLUMNS FROM mall_member.`order`;

-- 10. 查看最近创建的10个订单
SELECT 
    id,
    order_no,
    user_id,
    order_status,
    CASE order_status
        WHEN 0 THEN '已取消'
        WHEN 1 THEN '待付款'
        WHEN 2 THEN '已支付'
        WHEN 3 THEN '待收货'
        WHEN 4 THEN '待提货'
        WHEN 5 THEN '已完成'
        WHEN 6 THEN '退款中'
        WHEN 7 THEN '已退款'
        ELSE '未知状态'
    END as status_name,
    total_amount,
    create_time
FROM mall_member.`order`
ORDER BY create_time DESC
LIMIT 10;

-- ========================================
-- Docker命令行执行方式
-- ========================================

-- 方式1：进入MySQL容器交互模式
-- docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member

-- 方式2：直接执行单条SQL
-- docker exec -it mall-member-mysql mysql -uroot -p123456 mall_member -e "SELECT * FROM \`order\` WHERE user_id=14;"

-- 方式3：执行SQL文件
-- docker exec -i mall-member-mysql mysql -uroot -p123456 mall_member < 订单数据查询SQL.sql

-- ========================================
-- 常用查询快捷命令
-- ========================================

-- 查看user_id=14的订单统计
-- SELECT order_status, COUNT(*) FROM mall_member.`order` WHERE user_id=14 GROUP BY order_status;

-- 查看所有待提货订单
-- SELECT id, order_no, user_id FROM mall_member.`order` WHERE order_status=4;

-- 查看某个订单的详细信息
-- SELECT * FROM mall_member.`order` WHERE order_no='ORD1763954421321079541';

-- ========================================
-- 订单状态码说明
-- ========================================
-- 0: 已取消
-- 1: 待付款
-- 2: 已支付
-- 3: 待收货（快递配送）
-- 4: 待提货（到店自提）
-- 5: 已完成
-- 6: 退款中
-- 7: 已退款

-- ========================================
-- 配送方式说明
-- ========================================
-- 1: 到店自提
-- 2: 快递配送
