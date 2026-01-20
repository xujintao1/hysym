-- ==========================================
-- 会员卡系统数据库设计
-- ==========================================

-- 1. 会员卡表
CREATE TABLE IF NOT EXISTS `member_card` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会员卡ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `card_no` varchar(32) NOT NULL COMMENT '会员卡号（唯一）',
  `card_type` tinyint DEFAULT 1 COMMENT '卡类型：1-电子卡，2-实体卡',
  `status` tinyint DEFAULT 1 COMMENT '卡状态：0-已注销，1-正常，2-冻结',
  `balance` decimal(10,2) DEFAULT 0.00 COMMENT '卡余额',
  `total_recharge` decimal(10,2) DEFAULT 0.00 COMMENT '累计充值金额',
  `total_consumption` decimal(10,2) DEFAULT 0.00 COMMENT '累计消费金额',
  `opened_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '开卡时间',
  `valid_until` datetime DEFAULT NULL COMMENT '有效期至（NULL表示永久有效）',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_card_no` (`card_no`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡表';

-- 2. 会员卡交易记录表
CREATE TABLE IF NOT EXISTS `member_card_transaction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '交易ID',
  `card_id` bigint NOT NULL COMMENT '会员卡ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `transaction_no` varchar(64) NOT NULL COMMENT '交易流水号',
  `transaction_type` tinyint NOT NULL COMMENT '交易类型：1-充值，2-消费，3-退款，4-冻结，5-解冻，6-过期',
  `amount` decimal(10,2) NOT NULL COMMENT '交易金额',
  `balance_before` decimal(10,2) NOT NULL COMMENT '交易前余额',
  `balance_after` decimal(10,2) NOT NULL COMMENT '交易后余额',
  `order_id` bigint DEFAULT NULL COMMENT '关联订单ID',
  `payment_method` varchar(32) DEFAULT NULL COMMENT '支付方式：WECHAT-微信，CARD-会员卡',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_transaction_no` (`transaction_no`),
  KEY `idx_card_id` (`card_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡交易记录表';

-- 3. 为现有member_user表添加会员卡相关字段（忽略已存在的列错误）
SET @query = IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
   WHERE TABLE_SCHEMA='mall_member' AND TABLE_NAME='member_user' AND COLUMN_NAME='has_card') = 0,
  'ALTER TABLE `member_user` ADD COLUMN `has_card` tinyint DEFAULT 0 COMMENT ''是否已开通会员卡：0-未开通，1-已开通'' AFTER `balance`',
  'SELECT ''Column has_card already exists'' AS msg'
);
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @query = IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
   WHERE TABLE_SCHEMA='mall_member' AND TABLE_NAME='member_user' AND COLUMN_NAME='card_no') = 0,
  'ALTER TABLE `member_user` ADD COLUMN `card_no` varchar(32) DEFAULT NULL COMMENT ''会员卡号'' AFTER `has_card`',
  'SELECT ''Column card_no already exists'' AS msg'
);
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加索引（如果已存在会报错但不影响）
-- CREATE INDEX `idx_has_card` ON `member_user` (`has_card`);
-- CREATE UNIQUE INDEX `uk_card_no_new` ON `member_user` (`card_no`);

-- 插入测试数据（开发测试用）
-- 示例会员卡
INSERT INTO `member_card` (`user_id`, `card_no`, `card_type`, `status`, `balance`, `total_recharge`, `total_consumption`, `opened_at`) VALUES
(1, 'MC202411210001', 1, 1, 500.00, 500.00, 0.00, NOW()),
(2, 'MC202411210002', 1, 1, 1000.00, 1000.00, 0.00, NOW())
ON DUPLICATE KEY UPDATE `balance` = VALUES(`balance`);

-- 示例交易记录
INSERT INTO `member_card_transaction` (`card_id`, `user_id`, `transaction_no`, `transaction_type`, `amount`, `balance_before`, `balance_after`, `remark`) VALUES
(1, 1, CONCAT('TXN', UNIX_TIMESTAMP(), '001'), 1, 500.00, 0.00, 500.00, '首次充值'),
(2, 2, CONCAT('TXN', UNIX_TIMESTAMP(), '002'), 1, 1000.00, 0.00, 1000.00, '首次充值')
ON DUPLICATE KEY UPDATE `amount` = VALUES(`amount`);
