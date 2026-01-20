-- ============================================
-- 清除测试订单数据
-- 用于清除数据库中不应该存在的测试订单
-- ============================================

USE mall_member;

-- 查看当前登录的用户ID
-- 请根据实际情况修改 @user_id
SET @user_id = 1;  -- ⚠️ 修改为你的实际用户ID

-- 1. 查看该用户的订单
SELECT '========== 当前订单数据 ==========' as '';
SELECT 
    id as 订单ID,
    order_no as 订单号,
    user_id as 用户ID,
    CASE order_status
        WHEN 1 THEN '待付款'
        WHEN 2 THEN '已付款'
        WHEN 3 THEN '待收货'
        WHEN 4 THEN '待提货'
        WHEN 5 THEN '已完成'
        WHEN 6 THEN '退款中'
        WHEN 7 THEN '已退款'
        WHEN 8 THEN '已取消'
    END as 订单状态,
    pay_amount as 实付金额,
    DATE_FORMAT(create_time, '%Y-%m-%d %H:%i') as 创建时间
FROM `order`
WHERE user_id = @user_id
ORDER BY create_time DESC;

-- 2. 确认是否删除
-- 如果确认要删除，取消下面的注释并执行

-- 删除订单商品明细
-- DELETE FROM order_item WHERE order_id IN (SELECT id FROM `order` WHERE user_id = @user_id);

-- 删除订单
-- DELETE FROM `order` WHERE user_id = @user_id;

-- 3. 验证删除结果
-- SELECT '========== 删除后订单数量 ==========' as '';
-- SELECT COUNT(*) as 订单数量 FROM `order` WHERE user_id = @user_id;

-- ============================================
-- 使用说明
-- ============================================
-- 1. 先执行上面的查询，查看订单数据
-- 2. 确认是要删除的测试数据
-- 3. 取消 DELETE 语句的注释
-- 4. 执行删除操作
-- 5. 刷新小程序，订单数量应该变为0

COMMIT;
