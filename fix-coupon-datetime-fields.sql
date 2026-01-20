-- 修复 Coupon 表的 start_time 和 end_time 字段
-- 允许这些字段为 NULL，因为有些优惠券可能使用相对天数而不是固定日期

USE mall_member;

-- 修改 start_time 字段为可为 NULL
ALTER TABLE `coupon` 
MODIFY COLUMN `start_time` DATETIME NULL DEFAULT NULL COMMENT '开始时间（固定日期时使用）';

-- 修改 end_time 字段为可为 NULL  
ALTER TABLE `coupon` 
MODIFY COLUMN `end_time` DATETIME NULL DEFAULT NULL COMMENT '结束时间（固定日期时使用）';

-- 验证修改
DESC coupon;

SELECT 'Coupon 表日期时间字段修复完成！' AS message;
