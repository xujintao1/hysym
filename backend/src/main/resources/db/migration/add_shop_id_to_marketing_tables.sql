-- 为营销相关表添加 shop_id 字段
-- 支持全局和店铺专属的营销活动

USE mall_member;

-- 1. 轮播图表添加店铺字段
ALTER TABLE banner 
ADD COLUMN shop_id BIGINT NULL COMMENT '店铺ID，为空表示全局轮播图' AFTER end_time;

ALTER TABLE banner
ADD INDEX idx_shop_id (shop_id);

-- 2. 优惠券表添加店铺字段
ALTER TABLE coupon 
ADD COLUMN shop_id BIGINT NULL COMMENT '店铺ID，为空表示全局优惠券' AFTER status;

ALTER TABLE coupon
ADD INDEX idx_shop_id (shop_id);

-- 3. 活动推广表添加店铺字段
ALTER TABLE promotions 
ADD COLUMN shop_id BIGINT NULL COMMENT '店铺ID，为空表示全局活动' AFTER status;

ALTER TABLE promotions
ADD INDEX idx_shop_id (shop_id);

-- 说明：
-- shop_id 为 NULL 表示全局营销活动，对所有店铺生效
-- shop_id 有值表示店铺专属营销活动，只对该店铺生效
