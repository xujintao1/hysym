-- 迁移脚本：去掉member_user表openid字段的唯一约束
-- 原因：改为以手机号为唯一标识，允许同一个微信用户（openid）绑定多个手机号（不同账号）
-- 日期：2026-01-06

-- 1. 查看当前索引（仅用于确认）
-- SHOW INDEX FROM member_user WHERE Column_name = 'openid';

-- 2. 删除openid唯一约束
-- 注意：索引名可能是 'openid' 或 'uk_openid' 或其他名称，需要根据实际情况调整
-- 如果不确定，先执行 SHOW INDEX FROM member_user; 查看

-- 方法1：如果索引名是 'openid'
ALTER TABLE member_user DROP INDEX openid;

-- 方法2：如果上面失败，尝试这个（索引名可能不同）
-- ALTER TABLE member_user DROP INDEX uk_openid;

-- 3. 重新创建普通索引（非唯一，用于查询优化）
CREATE INDEX idx_member_user_openid ON member_user(openid);

-- 4. 确认手机号有唯一索引
-- 如果没有，添加唯一索引（手机号为唯一标识）
-- ALTER TABLE member_user ADD UNIQUE INDEX uk_phone (phone);
