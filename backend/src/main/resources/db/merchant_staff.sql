-- 商户员工表
-- 用于支持一个店铺多个员工登录

CREATE TABLE IF NOT EXISTS `merchant_staff` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `shop_id` BIGINT NOT NULL COMMENT '所属店铺ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID（微信用户）',
  `role` VARCHAR(20) DEFAULT 'staff' COMMENT '角色：owner-店主, manager-管理员, staff-店员',
  `nickname` VARCHAR(50) COMMENT '员工在店铺内的昵称',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用, 1-正常',
  `invite_code` VARCHAR(20) COMMENT '邀请码（员工加入时使用）',
  `joined_at` DATETIME COMMENT '加入时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_shop_user` (`shop_id`, `user_id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_invite_code` (`invite_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户员工表';

-- 为现有的店主创建员工记录（迁移数据）
-- INSERT INTO merchant_staff (shop_id, user_id, role, status, joined_at, created_at)
-- SELECT s.id, s.owner_user_id, 'owner', 1, s.create_time, NOW()
-- FROM shop s
-- WHERE s.owner_user_id IS NOT NULL AND s.deleted = 0;
