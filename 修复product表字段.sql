-- 修复product表缺失的字段
USE mall_member;

-- 添加is_hot字段（热门商品标识）
ALTER TABLE product 
ADD COLUMN is_hot TINYINT DEFAULT 0 COMMENT '是否热门商品(0-否 1-是)' AFTER is_recommend;

-- 添加is_new字段（新品标识）
ALTER TABLE product 
ADD COLUMN is_new TINYINT DEFAULT 0 COMMENT '是否新品(0-否 1-是)' AFTER is_hot;

-- 更新部分商品为热门商品（销量高的）
UPDATE product 
SET is_hot = 1 
WHERE sales_count >= 100 
LIMIT 5;

-- 更新部分商品为新品（最近创建的）
UPDATE product 
SET is_new = 1 
ORDER BY create_time DESC 
LIMIT 5;

SELECT 'Product table fields fixed!' AS status;
