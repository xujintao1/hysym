-- 为会员卡交易表添加店铺关联字段
ALTER TABLE member_card_transaction 
ADD COLUMN shop_id BIGINT NULL COMMENT '店铺ID' AFTER user_id,
ADD COLUMN shop_name VARCHAR(100) NULL COMMENT '店铺名称' AFTER shop_id;

-- 添加索引
ALTER TABLE member_card_transaction ADD INDEX idx_shop_id (shop_id);

-- 更新已有数据，关联到默认店铺（可选）
-- UPDATE member_card_transaction SET shop_id = 1, shop_name = '默认店铺' WHERE shop_id IS NULL;
