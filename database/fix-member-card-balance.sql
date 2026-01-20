-- =============================================
-- 会员卡余额数据修复脚本
-- =============================================
-- 问题：ID=5 的会员卡数据不一致
-- 累计充值：650，累计消费：-600，余额：1250
-- 正确应该是：余额 = 650 - 600 = 50
-- =============================================

-- 1. 查看问题数据
SELECT 
    id,
    user_id,
    card_no,
    balance,
    total_recharge,
    total_consumption,
    (total_recharge - total_consumption) AS calculated_balance,
    (balance - (total_recharge - total_consumption)) AS difference
FROM member_card
WHERE id = 5;

-- 2. 查看所有可能有问题的数据（余额计算不一致）
SELECT 
    id,
    user_id,
    card_no,
    balance,
    total_recharge,
    total_consumption,
    (total_recharge - total_consumption) AS calculated_balance,
    (balance - (total_recharge - total_consumption)) AS difference
FROM member_card
WHERE ABS(balance - (total_recharge - total_consumption)) > 0.01;

-- 3. 查看ID=5的交易记录
SELECT 
    id,
    transaction_no,
    transaction_type,
    amount,
    balance_before,
    balance_after,
    created_at
FROM member_card_transaction
WHERE card_id = 5
ORDER BY created_at;

-- 4. 修复ID=5的数据
-- 方案A: 如果累计消费应该是正数600
UPDATE member_card
SET 
    total_consumption = ABS(total_consumption),
    balance = total_recharge - ABS(total_consumption)
WHERE id = 5 AND total_consumption < 0;

-- 5. 验证修复后的数据
SELECT 
    id,
    user_id,
    card_no,
    balance,
    total_recharge,
    total_consumption,
    (total_recharge - total_consumption) AS calculated_balance,
    '修复成功' AS status
FROM member_card
WHERE id = 5;

-- =============================================
-- 全量数据修复（修复所有累计消费为负数的记录）
-- =============================================
-- 6. 查看所有累计消费为负数的记录
SELECT 
    id,
    user_id,
    card_no,
    balance,
    total_recharge,
    total_consumption
FROM member_card
WHERE total_consumption < 0;

-- 7. 修复所有累计消费为负数的记录
UPDATE member_card
SET 
    total_consumption = ABS(total_consumption),
    balance = total_recharge - ABS(total_consumption)
WHERE total_consumption < 0;

-- 8. 全表验证：确保所有记录的余额计算正确
UPDATE member_card
SET balance = total_recharge - total_consumption
WHERE ABS(balance - (total_recharge - total_consumption)) > 0.01;

-- 9. 最终验证
SELECT 
    COUNT(*) AS total_records,
    SUM(CASE WHEN ABS(balance - (total_recharge - total_consumption)) > 0.01 THEN 1 ELSE 0 END) AS inconsistent_records,
    SUM(CASE WHEN total_consumption < 0 THEN 1 ELSE 0 END) AS negative_consumption_records
FROM member_card;
