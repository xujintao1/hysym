-- 修复order表缺失的字段
USE mall_member;

-- 添加支付方式字段
ALTER TABLE `order` ADD COLUMN `pay_method` VARCHAR(20) COMMENT '支付方式：WECHAT-微信，ALIPAY-支付宝' AFTER `pay_status`;

-- 添加物流公司字段
ALTER TABLE `order` ADD COLUMN `logistics_company` VARCHAR(50) COMMENT '物流公司' AFTER `confirm_time`;

-- 添加物流单号字段
ALTER TABLE `order` ADD COLUMN `logistics_no` VARCHAR(50) COMMENT '物流单号' AFTER `logistics_company`;

-- 重命名 delivery_time 为 deliver_time（如果需要统一命名）
-- ALTER TABLE `order` CHANGE COLUMN `delivery_time` `deliver_time` DATETIME COMMENT '发货时间';

-- 验证字段
SELECT 
    COLUMN_NAME AS '字段名',
    COLUMN_TYPE AS '类型',
    IS_NULLABLE AS '可空',
    COLUMN_COMMENT AS '注释'
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'mall_member' 
  AND TABLE_NAME = 'order'
  AND COLUMN_NAME IN ('pay_method', 'logistics_company', 'logistics_no', 'delivery_time')
ORDER BY ORDINAL_POSITION;
