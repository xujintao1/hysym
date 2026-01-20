-- 积分商品表添加使用说明字段
ALTER TABLE points_product 
ADD COLUMN valid_period VARCHAR(200) DEFAULT NULL COMMENT '有效期说明' AFTER limit_per_user,
ADD COLUMN use_time VARCHAR(200) DEFAULT NULL COMMENT '使用时间说明' AFTER valid_period,
ADD COLUMN use_notice TEXT DEFAULT NULL COMMENT '使用须知(JSON数组)' AFTER use_time;
