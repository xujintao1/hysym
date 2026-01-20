-- 优惠券核销功能 - 数据库字段扩展
-- 执行时间：2026-01-14
-- 说明：为user_coupon表添加核销相关字段

-- 添加核销时间字段
ALTER TABLE user_coupon 
ADD COLUMN verify_time DATETIME NULL COMMENT '核销时间' AFTER source;

-- 添加核销商户ID字段
ALTER TABLE user_coupon 
ADD COLUMN verify_shop_id BIGINT NULL COMMENT '核销商户ID' AFTER verify_time;

-- 添加核销人ID字段
ALTER TABLE user_coupon 
ADD COLUMN verify_user_id BIGINT NULL COMMENT '核销人ID' AFTER verify_shop_id;

-- 为核销查询添加索引
CREATE INDEX idx_user_coupon_verify_shop ON user_coupon(verify_shop_id);
CREATE INDEX idx_user_coupon_verify_time ON user_coupon(verify_time);
