-- ============================================
-- 商家员工表 - 用于商户端权限管理
-- ============================================

USE mall_member;

-- 创建商家员工表
CREATE TABLE IF NOT EXISTS `shop_staff` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `shop_id` BIGINT NOT NULL COMMENT '所属商家ID',
  `user_id` BIGINT NOT NULL COMMENT '关联用户ID（member_user表）',
  `staff_name` VARCHAR(50) NOT NULL COMMENT '员工姓名',
  `staff_no` VARCHAR(20) COMMENT '员工编号',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `role` VARCHAR(20) NOT NULL DEFAULT 'cashier' COMMENT '角色：owner-店主，manager-店长，cashier-收银员',
  `permissions` JSON COMMENT '权限配置（JSON格式）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-离职，1-在职',
  `hire_date` DATE COMMENT '入职日期',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_phone` (`phone`),
  CONSTRAINT `fk_shop_staff_shop` FOREIGN KEY (`shop_id`) REFERENCES `shop` (`id`),
  CONSTRAINT `fk_shop_staff_user` FOREIGN KEY (`user_id`) REFERENCES `member_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家员工表';

-- 初始化测试数据：为每个商家创建一个店主账号
-- 注意：这里使用user_id=14（你的测试用户）作为第1个商家的店主
INSERT INTO `shop_staff` (`shop_id`, `user_id`, `staff_name`, `staff_no`, `phone`, `role`, `permissions`, `status`, `hire_date`) 
VALUES 
(1, 14, '店主', 'STAFF001', '13800138000', 'owner', 
 '{"orders": {"view": true, "accept": true, "ship": true, "refund": true}, "products": {"view": true, "edit": true, "delete": true}, "cashier": true, "statistics": true}', 
 1, '2024-01-01');

-- 如果需要为其他商家添加员工，可以继续插入（可选）
-- INSERT INTO `shop_staff` (`shop_id`, `user_id`, `staff_name`, `staff_no`, `phone`, `role`, `status`) 
-- VALUES 
-- (2, 14, '店主', 'STAFF002', '13800138001', 'owner', 1);

SELECT '✅ 商家员工表创建成功！' AS message;
SELECT * FROM shop_staff;
