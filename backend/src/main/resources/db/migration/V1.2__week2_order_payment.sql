-- 第二周数据库脚本：订单与支付系统

-- 选择数据库
USE `mall_member`;

-- 1. 支付记录表
CREATE TABLE IF NOT EXISTS `payment_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '支付记录ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `payment_no` VARCHAR(64) NOT NULL COMMENT '支付流水号',
  `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方交易号',
  `payment_type` TINYINT NOT NULL DEFAULT 1 COMMENT '支付方式：1-微信支付 2-余额支付 3-混合支付',
  `payment_amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
  `payment_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态：0-待支付 1-支付成功 2-支付失败',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `notify_time` DATETIME DEFAULT NULL COMMENT '回调时间',
  `notify_data` TEXT COMMENT '回调数据',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_transaction_id` (`transaction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';

-- 2. 退款记录表
CREATE TABLE IF NOT EXISTS `refund_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '退款记录ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `refund_no` VARCHAR(64) NOT NULL COMMENT '退款流水号',
  `refund_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方退款单号',
  `refund_amount` DECIMAL(10,2) NOT NULL COMMENT '退款金额',
  `refund_reason` VARCHAR(255) DEFAULT NULL COMMENT '退款原因',
  `refund_status` TINYINT NOT NULL DEFAULT 0 COMMENT '退款状态：0-待审核 1-审核通过 2-退款中 3-退款成功 4-退款失败 5-已拒绝',
  `refund_type` TINYINT NOT NULL DEFAULT 1 COMMENT '退款类型：1-仅退款 2-退货退款',
  `apply_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `approve_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
  `approve_user` BIGINT DEFAULT NULL COMMENT '审核人',
  `approve_remark` VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
  `notify_data` TEXT COMMENT '回调数据',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_refund_no` (`refund_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退款记录表';

-- 3. 用户优惠券表
CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户优惠券ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
  `order_id` BIGINT DEFAULT NULL COMMENT '使用订单ID',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-未使用 1-已使用 2-已过期',
  `receive_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` DATETIME DEFAULT NULL COMMENT '使用时间',
  `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- 4. 订单日志表
CREATE TABLE IF NOT EXISTS `order_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `order_status` TINYINT NOT NULL COMMENT '订单状态',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operator_type` TINYINT NOT NULL DEFAULT 1 COMMENT '操作人类型：1-用户 2-系统 3-管理员',
  `operation` VARCHAR(50) NOT NULL COMMENT '操作类型',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单日志表';

-- 5. 更新订单表（注意：实际表名是 order 不是 orders）
-- 注意：order 表已经存在这些字段，这里只是确保字段存在

-- 6. 更新优惠券表（注意：实际表名是 coupon 不是 coupons）
-- coupon 表已经有 receive_count, used_count, min_amount 等字段

-- 7. 插入测试数据
-- 注意：coupon 表的字段名是 coupon_name, coupon_type, amount/discount
INSERT INTO `coupon` (`coupon_name`, `coupon_type`, `amount`, `min_amount`, `total_count`, `start_time`, `end_time`, `status`) VALUES
('新人专享券', 1, 10.00, 50.00, 1000, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
('满减优惠券', 1, 20.00, 100.00, 500, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
('折扣券', 2, 0.90, 0.00, 300, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1)
ON DUPLICATE KEY UPDATE 
    `coupon_name` = VALUES(`coupon_name`),
    `coupon_type` = VALUES(`coupon_type`);

-- 订单状态说明
-- order_status:
-- 1: 待支付
-- 2: 已支付/待发货
-- 3: 已发货/待收货
-- 4: 已完成
-- 5: 已取消

COMMIT;
