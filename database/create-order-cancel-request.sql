-- 订单取消申请表
CREATE TABLE IF NOT EXISTS `order_cancel_request` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `request_no` VARCHAR(50) NOT NULL COMMENT '申请单号',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `cancel_reason` VARCHAR(500) NOT NULL COMMENT '取消原因',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:1待审核 2已同意 3已拒绝',
  `audit_user_id` BIGINT NULL COMMENT '审核人ID',
  `audit_remark` VARCHAR(500) NULL COMMENT '审核备注',
  `audit_time` DATETIME NULL COMMENT '审核时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_request_no` (`request_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单取消申请表';
