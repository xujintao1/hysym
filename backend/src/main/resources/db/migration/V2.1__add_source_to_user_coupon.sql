-- 添加优惠券来源字段
-- RECEIVE: 领取
-- EXCHANGE: 积分兑换
-- GIFT: 赠送

ALTER TABLE user_coupon ADD COLUMN source VARCHAR(20) DEFAULT 'RECEIVE' COMMENT '来源：RECEIVE-领取 EXCHANGE-积分兑换 GIFT-赠送';

-- 更新已有数据，默认为领取
UPDATE user_coupon SET source = 'RECEIVE' WHERE source IS NULL;
