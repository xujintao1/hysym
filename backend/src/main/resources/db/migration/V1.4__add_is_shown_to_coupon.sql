-- 添加is_shown字段到coupon表
-- 用于控制优惠券是否在领券中心和店铺详情页展示

ALTER TABLE coupon 
ADD COLUMN IF NOT EXISTS is_shown TINYINT(1) DEFAULT 1 COMMENT '是否在领券中心展示：0-否，1-是';

-- 为已有数据设置默认值
UPDATE coupon SET is_shown = 1 WHERE is_shown IS NULL;

-- 创建索引以提升查询性能
CREATE INDEX IF NOT EXISTS idx_is_shown ON coupon(is_shown);

-- 创建复合索引，优化领券中心查询
CREATE INDEX IF NOT EXISTS idx_status_shown ON coupon(status, is_shown);
