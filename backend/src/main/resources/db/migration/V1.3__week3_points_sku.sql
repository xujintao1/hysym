-- 第三周数据库脚本：积分系统、SKU与会员升级

-- 选择数据库
USE `mall_member`;

-- 1. 积分记录表
CREATE TABLE IF NOT EXISTS `points_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '积分记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `points` INT NOT NULL COMMENT '积分变动（正数为获得，负数为消费）',
  `type` TINYINT NOT NULL COMMENT '类型：1-签到 2-消费 3-兑换 4-系统赠送 5-过期',
  `source` VARCHAR(50) COMMENT '来源',
  `order_id` BIGINT COMMENT '关联订单ID',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 2. 积分规则表
CREATE TABLE IF NOT EXISTS `points_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `name` VARCHAR(100) NOT NULL COMMENT '规则名称',
  `type` VARCHAR(50) NOT NULL COMMENT '规则类型：SIGN_IN-签到 ORDER_COMPLETE-订单完成',
  `points` INT NOT NULL COMMENT '积分数量',
  `condition_value` DECIMAL(10,2) COMMENT '条件值（如消费金额）',
  `description` VARCHAR(255) COMMENT '规则描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';

-- 3. 签到记录表
CREATE TABLE IF NOT EXISTS `sign_in_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '签到记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `sign_date` DATE NOT NULL COMMENT '签到日期',
  `continuous_days` INT DEFAULT 1 COMMENT '连续签到天数',
  `points` INT NOT NULL COMMENT '获得积分',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `sign_date`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- 4. 商品SKU表
CREATE TABLE IF NOT EXISTS `product_sku` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `sku_name` VARCHAR(200) COMMENT 'SKU名称',
  `sku_code` VARCHAR(100) COMMENT 'SKU编码',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `stock` INT DEFAULT 0 COMMENT '库存',
  `image` VARCHAR(500) COMMENT 'SKU图片',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sku_code` (`sku_code`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SKU表';

-- 5. SKU属性表
CREATE TABLE IF NOT EXISTS `sku_attribute` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '属性ID',
  `sku_id` BIGINT NOT NULL COMMENT 'SKU ID',
  `attr_name` VARCHAR(50) NOT NULL COMMENT '属性名（如：颜色、尺寸）',
  `attr_value` VARCHAR(100) NOT NULL COMMENT '属性值（如：红色、XL）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sku_id` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SKU属性表';

-- 6. 商品规格表
CREATE TABLE IF NOT EXISTS `product_spec` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规格ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `spec_name` VARCHAR(50) NOT NULL COMMENT '规格名称（如：颜色、尺寸）',
  `spec_values` TEXT COMMENT '规格值（JSON数组）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格表';

-- 7. 会员升级规则表
CREATE TABLE IF NOT EXISTS `member_upgrade_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `level` INT NOT NULL COMMENT '会员等级',
  `level_name` VARCHAR(50) NOT NULL COMMENT '等级名称',
  `upgrade_type` TINYINT NOT NULL COMMENT '升级类型：1-消费金额 2-积分 3-订单数',
  `upgrade_value` DECIMAL(10,2) NOT NULL COMMENT '升级条件值',
  `keep_days` INT DEFAULT 365 COMMENT '保级天数',
  `benefits` TEXT COMMENT '等级权益（JSON）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员升级规则表';

-- 8. 会员升级记录表
CREATE TABLE IF NOT EXISTS `member_upgrade_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `old_level` INT NOT NULL COMMENT '原等级',
  `new_level` INT NOT NULL COMMENT '新等级',
  `upgrade_type` TINYINT NOT NULL COMMENT '升级类型：1-自动升级 2-手动升级 3-降级',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员升级记录表';

-- 9. 优惠券模板表
CREATE TABLE IF NOT EXISTS `coupon_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `name` VARCHAR(100) NOT NULL COMMENT '模板名称',
  `type` TINYINT NOT NULL COMMENT '类型：1-满减 2-折扣',
  `discount_amount` DECIMAL(10,2) NOT NULL COMMENT '优惠金额/折扣',
  `min_amount` DECIMAL(10,2) COMMENT '最低消费',
  `max_discount` DECIMAL(10,2) COMMENT '最大优惠',
  `valid_days` INT NOT NULL COMMENT '有效天数',
  `per_limit` INT DEFAULT 1 COMMENT '每人限领',
  `description` VARCHAR(255) COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

-- 10. 扩展User表，添加积分字段
-- 检查user表是否存在，如果存在则添加字段
SET @table_exists = (SELECT COUNT(*) FROM information_schema.tables 
    WHERE table_schema = 'mall_member' AND table_name = 'user');

-- 只有当user表存在时才执行ALTER操作
SET @add_total_points = IF(@table_exists > 0 AND NOT EXISTS(
    SELECT * FROM information_schema.columns 
    WHERE table_schema = 'mall_member' AND table_name = 'user' AND column_name = 'total_points'
), 'ALTER TABLE `user` ADD COLUMN `total_points` INT DEFAULT 0 COMMENT ''累计积分'' AFTER `balance`', 'SELECT 1');
PREPARE stmt FROM @add_total_points;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_available_points = IF(@table_exists > 0 AND NOT EXISTS(
    SELECT * FROM information_schema.columns 
    WHERE table_schema = 'mall_member' AND table_name = 'user' AND column_name = 'available_points'
), 'ALTER TABLE `user` ADD COLUMN `available_points` INT DEFAULT 0 COMMENT ''可用积分'' AFTER `total_points`', 'SELECT 1');
PREPARE stmt FROM @add_available_points;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_last_sign_date = IF(@table_exists > 0 AND NOT EXISTS(
    SELECT * FROM information_schema.columns 
    WHERE table_schema = 'mall_member' AND table_name = 'user' AND column_name = 'last_sign_date'
), 'ALTER TABLE `user` ADD COLUMN `last_sign_date` DATE COMMENT ''最后签到日期'' AFTER `available_points`', 'SELECT 1');
PREPARE stmt FROM @add_last_sign_date;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_continuous_sign_days = IF(@table_exists > 0 AND NOT EXISTS(
    SELECT * FROM information_schema.columns 
    WHERE table_schema = 'mall_member' AND table_name = 'user' AND column_name = 'continuous_sign_days'
), 'ALTER TABLE `user` ADD COLUMN `continuous_sign_days` INT DEFAULT 0 COMMENT ''连续签到天数'' AFTER `last_sign_date`', 'SELECT 1');
PREPARE stmt FROM @add_continuous_sign_days;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 11. 订单明细表的SKU字段已在第一周脚本中创建(order_item表)
-- 这里不需要重复添加

-- 12. 购物车表的SKU字段已在第一周脚本中创建
-- 这里不需要重复添加

-- 13. 插入默认积分规则
INSERT INTO `points_rule` (`name`, `type`, `points`, `condition_value`, `description`, `status`) VALUES
('每日签到', 'SIGN_IN', 10, NULL, '每日签到获得10积分', 1),
('连续签到7天', 'SIGN_IN_7', 50, NULL, '连续签到7天额外获得50积分', 1),
('订单完成', 'ORDER_COMPLETE', 1, 1.00, '每消费1元获得1积分', 1),
('首次下单', 'FIRST_ORDER', 100, NULL, '首次下单获得100积分', 1);

-- 14. 插入默认会员升级规则
INSERT INTO `member_upgrade_rule` (`level`, `level_name`, `upgrade_type`, `upgrade_value`, `keep_days`, `benefits`, `status`) VALUES
(1, '普通会员', 1, 0.00, 365, '{"discount": 0, "pointsRate": 1}', 1),
(2, '银牌会员', 1, 1000.00, 365, '{"discount": 0.95, "pointsRate": 1.2}', 1),
(3, '金牌会员', 1, 5000.00, 365, '{"discount": 0.9, "pointsRate": 1.5}', 1),
(4, '钻石会员', 1, 10000.00, 365, '{"discount": 0.85, "pointsRate": 2}', 1);

-- 15. 插入默认优惠券模板
INSERT INTO `coupon_template` (`name`, `type`, `discount_amount`, `min_amount`, `max_discount`, `valid_days`, `per_limit`, `description`, `status`) VALUES
('新人专享券模板', 1, 10.00, 50.00, NULL, 30, 1, '新用户专享，满50减10', 1),
('满减券模板', 1, 20.00, 100.00, NULL, 30, 3, '全场通用，满100减20', 1),
('折扣券模板', 2, 0.90, 0.00, 50.00, 30, 2, '全场9折，最高优惠50元', 1);

COMMIT;
