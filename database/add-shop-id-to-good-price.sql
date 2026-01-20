-- 为good_price表添加shop_id字段
-- 用途：支持商户端喵街好价功能，商户只能管理自己店铺的促销商品
-- 日期：2024-12-02

USE mall_member;

-- 添加shop_id字段
ALTER TABLE good_price 
ADD COLUMN shop_id BIGINT NULL COMMENT '店铺ID' AFTER id;

-- 添加索引，提升查询性能
ALTER TABLE good_price 
ADD INDEX idx_shop_id (shop_id);

-- 查看表结构
DESCRIBE good_price;
