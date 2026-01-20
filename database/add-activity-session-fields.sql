-- 活动报名功能增强：添加场次信息和详情标题字段
-- 执行时间：2025-12-29

-- 添加活动详情标题字段
ALTER TABLE promotions ADD COLUMN IF NOT EXISTS detail_title VARCHAR(200) COMMENT '活动详情标题（如：16积分兑跨年氦气气球）';

-- 添加场次信息字段（JSON格式存储多场次）
-- 格式示例：[{"name":"场次1","quota":600,"startTime":"2025-12-31 09:30","endTime":"2025-12-31 22:00","signupCount":0}]
ALTER TABLE promotions ADD COLUMN IF NOT EXISTS sessions TEXT COMMENT '场次信息（JSON数组格式，支持多场次）';

-- 添加每人限报次数
ALTER TABLE promotions ADD COLUMN IF NOT EXISTS signup_limit INT DEFAULT 1 COMMENT '每人限报次数';

-- 添加活动规则说明
ALTER TABLE promotions ADD COLUMN IF NOT EXISTS rules TEXT COMMENT '活动规则详细说明';

-- 验证字段添加成功
SELECT COLUMN_NAME, DATA_TYPE, COLUMN_COMMENT 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
AND TABLE_NAME = 'promotions' 
AND COLUMN_NAME IN ('detail_title', 'sessions', 'signup_limit', 'rules');
