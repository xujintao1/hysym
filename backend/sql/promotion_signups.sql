-- 活动报名表
CREATE TABLE IF NOT EXISTS `promotion_signups` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报名ID',
  `promotion_id` BIGINT NOT NULL COMMENT '活动ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `user_name` VARCHAR(100) COMMENT '用户昵称',
  `user_phone` VARCHAR(20) COMMENT '用户手机号',
  `qr_code` VARCHAR(255) COMMENT '报名二维码标识',
  `verify_status` TINYINT(1) DEFAULT 0 COMMENT '核销状态: 0-未核销, 1-已核销',
  `verified_time` DATETIME COMMENT '核销时间',
  `verified_by` BIGINT COMMENT '核销人ID',
  `verify_note` VARCHAR(255) COMMENT '核销备注',
  `session_name` VARCHAR(100) COMMENT '场次名称',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_promotion_id` (`promotion_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_verify_status` (`verify_status`),
  UNIQUE INDEX `idx_unique_signup` (`promotion_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';
