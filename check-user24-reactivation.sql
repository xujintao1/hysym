-- 检查用户24注销重新激活后的数据状态
-- 用于排查会员卡数据未清理的问题

-- 1. 检查用户状态
SELECT 
    id, 
    nickname, 
    phone,
    openid,
    status,
    has_card,
    card_no,
    points,
    balance,
    last_login_time,
    update_time
FROM member_user 
WHERE id = 24;

-- 2. 检查会员卡状态
SELECT 
    id,
    user_id,
    card_no,
    status,
    balance,
    total_recharge,
    total_consumption,
    opened_at,
    updated_at
FROM member_card 
WHERE user_id = 24;

-- 3. 检查积分记录
SELECT 
    COUNT(*) as points_record_count,
    SUM(points) as total_points
FROM points_record 
WHERE user_id = 24;

-- 4. 检查会员卡交易记录
SELECT 
    COUNT(*) as transaction_count
FROM member_card_transaction 
WHERE user_id = 24;

-- 预期结果：
-- - member_user.status = 1 (已激活)
-- - member_user.has_card = 0 (无会员卡)
-- - member_card.status = 0 或不存在
-- - points_record 只有注册积分（如果有）
-- - member_card_transaction 应该为空
