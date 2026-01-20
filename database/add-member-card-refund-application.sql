-- 会员卡退款申请表
CREATE TABLE IF NOT EXISTS `member_card_refund_application` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `card_id` bigint NOT NULL COMMENT '会员卡ID',
  `card_no` varchar(50) NOT NULL COMMENT '卡号',
  `amount` decimal(10,2) NOT NULL COMMENT '退款金额',
  `balance_before` decimal(10,2) NOT NULL COMMENT '退款前余额',
  `reason` varchar(100) DEFAULT NULL COMMENT '退款原因',
  `remark` varchar(500) DEFAULT NULL COMMENT '用户说明',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0-待审核 1-已同意 2-已拒绝',
  `process_remark` varchar(500) DEFAULT NULL COMMENT '审核意见',
  `process_by` bigint DEFAULT NULL COMMENT '审核人ID',
  `processed_at` datetime DEFAULT NULL COMMENT '处理时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_card_id` (`card_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡退款申请表';
