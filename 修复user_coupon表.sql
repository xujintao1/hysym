-- 修复 user_coupon 表，添加 coupon_code 字段

USE mall_member;

-- 添加 coupon_code 字段
ALTER TABLE user_coupon 
ADD COLUMN coupon_code VARCHAR(50) COMMENT '优惠券码' AFTER coupon_id;

-- 为现有数据生成优惠券码（格式：COUPON + 时间戳 + 随机数）
UPDATE user_coupon 
SET coupon_code = CONCAT('COUPON', DATE_FORMAT(receive_time, '%Y%m%d'), LPAD(id, 6, '0'))
WHERE coupon_code IS NULL;

-- 查看修复结果
SELECT '✅ user_coupon表修复完成！' AS status;

-- 验证表结构
DESCRIBE user_coupon;

-- 查看数据示例
SELECT id, user_id, coupon_id, coupon_code, status, receive_time 
FROM user_coupon 
LIMIT 5;
