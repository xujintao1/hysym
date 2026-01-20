-- 添加店铺位置字段到优惠券表
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS shop_location VARCHAR(100) DEFAULT NULL COMMENT '店铺位置（冗余存储）' AFTER shop_name;

-- 更新现有优惠券的店铺位置数据
UPDATE coupon c
JOIN shop s ON c.shop_id = s.id
SET c.shop_location = s.location
WHERE c.shop_id IS NOT NULL AND c.shop_location IS NULL;
