-- ===================================================================
-- 清理孤立的用户优惠券数据
-- 问题：当优惠券被删除后，user_coupon表中仍存在引用该优惠券的记录
-- 导致：前端查询时显示"null"
-- 解决：删除所有引用不存在优惠券的user_coupon记录
-- ===================================================================

-- 1. 查看孤立数据（优惠券不存在的user_coupon记录）
SELECT 
    uc.id AS user_coupon_id,
    uc.user_id,
    uc.coupon_id,
    uc.status,
    uc.receive_time,
    '优惠券已被删除' AS coupon_status
FROM user_coupon uc
LEFT JOIN coupon c ON uc.coupon_id = c.id
WHERE c.id IS NULL;

-- 2. 统计孤立数据数量
SELECT 
    COUNT(*) AS orphan_count,
    COUNT(DISTINCT user_id) AS affected_users
FROM user_coupon uc
LEFT JOIN coupon c ON uc.coupon_id = c.id
WHERE c.id IS NULL;

-- 3. 按用户统计孤立数据
SELECT 
    uc.user_id,
    COUNT(*) AS orphan_coupon_count
FROM user_coupon uc
LEFT JOIN coupon c ON uc.coupon_id = c.id
WHERE c.id IS NULL
GROUP BY uc.user_id
ORDER BY orphan_coupon_count DESC;

-- ===================================================================
-- ⚠️  执行删除操作前请备份数据！
-- ===================================================================

-- 4. 备份孤立数据（可选，推荐）
CREATE TABLE IF NOT EXISTS user_coupon_backup_orphan AS
SELECT uc.*
FROM user_coupon uc
LEFT JOIN coupon c ON uc.coupon_id = c.id
WHERE c.id IS NULL;

-- 5. 删除孤立数据
DELETE FROM user_coupon
WHERE id IN (
    SELECT uc.id
    FROM (
        SELECT uc.id
        FROM user_coupon uc
        LEFT JOIN coupon c ON uc.coupon_id = c.id
        WHERE c.id IS NULL
    ) AS uc
);

-- 6. 验证删除结果（应该返回0条记录）
SELECT 
    COUNT(*) AS remaining_orphan_count
FROM user_coupon uc
LEFT JOIN coupon c ON uc.coupon_id = c.id
WHERE c.id IS NULL;

-- ===================================================================
-- 说明：
-- 1. 先执行查询语句，确认要删除的数据
-- 2. 建议先备份（执行步骤4）
-- 3. 再执行删除（执行步骤5）
-- 4. 最后验证（执行步骤6）
-- ===================================================================
