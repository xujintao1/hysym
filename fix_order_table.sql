-- 添加Order表缺失字段

ALTER TABLE `order` ADD COLUMN buyer_message VARCHAR(500) COMMENT '买家留言' AFTER pay_amount;
ALTER TABLE `order` ADD COLUMN cancel_reason VARCHAR(200) COMMENT '取消原因' AFTER receiver_address;
ALTER TABLE `order` ADD COLUMN confirm_time DATETIME COMMENT '确认收货时间' AFTER cancel_time;
ALTER TABLE `order` ADD COLUMN refund_status TINYINT DEFAULT 0 COMMENT '退款状态' AFTER confirm_time;
ALTER TABLE `order` ADD COLUMN refund_amount DECIMAL(10,2) COMMENT '退款金额' AFTER refund_status;

-- 验证
SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA='mall_member' AND TABLE_NAME='order' 
ORDER BY ORDINAL_POSITION;
