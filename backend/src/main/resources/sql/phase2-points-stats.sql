-- ================================================
-- 阶段2：积分和统计功能
-- 创建时间：2024-11-15
-- ================================================

-- 1. 创建导航点击日志表
CREATE TABLE IF NOT EXISTS `navigation_click_log` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `navigation_id` BIGINT(20) NOT NULL COMMENT '导航项ID',
  `user_id` BIGINT(20) DEFAULT NULL COMMENT '用户ID（未登录为NULL）',
  `click_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点击时间',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(255) DEFAULT NULL COMMENT '用户代理',
  PRIMARY KEY (`id`),
  KEY `idx_navigation_id` (`navigation_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_click_time` (`click_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导航点击日志表';

-- 2. 为积分记录表添加字段（忽略错误如果字段已存在）
-- 添加规则类型字段
ALTER TABLE `points_record` 
ADD COLUMN `rule_type` VARCHAR(50) DEFAULT NULL COMMENT '规则类型' AFTER `type`;

-- 添加过期时间字段
ALTER TABLE `points_record` 
ADD COLUMN `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间' AFTER `order_id`;

-- 添加状态字段
ALTER TABLE `points_record` 
ADD COLUMN `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-已过期 1-有效' AFTER `expire_time`;

-- 3. 创建积分统计视图（优化查询性能）
CREATE OR REPLACE VIEW `v_points_statistics` AS
SELECT 
    DATE(pr.create_time) as stat_date,
    pr.rule_type,
    SUM(pr.points) as total_points,
    COUNT(DISTINCT pr.user_id) as user_count,
    COUNT(*) as record_count
FROM points_record pr
WHERE pr.points > 0  -- 只统计获得的积分
GROUP BY DATE(pr.create_time), pr.rule_type;

-- 4. 创建用户积分排行视图
CREATE OR REPLACE VIEW `v_user_points_ranking` AS
SELECT 
    u.id as user_id,
    u.nickname as username,
    u.avatar_url as avatar,
    u.member_level as level_id,
    SUM(CASE WHEN pr.points > 0 THEN pr.points ELSE 0 END) as earned_points,
    SUM(CASE WHEN pr.points < 0 THEN ABS(pr.points) ELSE 0 END) as spent_points,
    SUM(pr.points) as total_points
FROM member_user u
LEFT JOIN points_record pr ON u.id = pr.user_id
GROUP BY u.id, u.nickname, u.avatar_url, u.member_level
HAVING total_points > 0
ORDER BY total_points DESC;

-- 5. 插入测试数据：导航点击日志
INSERT INTO `navigation_click_log` (`navigation_id`, `user_id`, `click_time`, `ip_address`) VALUES
(1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), '192.168.1.100'),
(1, 2, DATE_SUB(NOW(), INTERVAL 1 DAY), '192.168.1.101'),
(2, 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), '192.168.1.100'),
(3, 3, DATE_SUB(NOW(), INTERVAL 3 HOUR), '192.168.1.102'),
(4, 1, DATE_SUB(NOW(), INTERVAL 1 HOUR), '192.168.1.100'),
(5, 2, NOW(), '192.168.1.101');

-- 6. 创建索引优化查询性能
CREATE INDEX IF NOT EXISTS `idx_user_createtime` ON `points_record` (`user_id`, `created_at`);
CREATE INDEX IF NOT EXISTS `idx_ruletype_createtime` ON `points_record` (`rule_type`, `created_at`);
CREATE INDEX IF NOT EXISTS `idx_points_expire` ON `points_record` (`expire_time`, `status`);

-- 7. 添加统计辅助表（可选：用于缓存统计结果）
CREATE TABLE IF NOT EXISTS `points_daily_statistics` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `total_earned` BIGINT(20) DEFAULT 0 COMMENT '当日获得积分总数',
  `total_spent` BIGINT(20) DEFAULT 0 COMMENT '当日消费积分总数',
  `active_users` INT(11) DEFAULT 0 COMMENT '活跃用户数',
  `new_users` INT(11) DEFAULT 0 COMMENT '新增用户数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分每日统计表';

-- 8. 初始化统计数据（最近7天）
INSERT INTO `points_daily_statistics` (`stat_date`, `total_earned`, `total_spent`, `active_users`)
SELECT 
    DATE(created_at) as stat_date,
    SUM(CASE WHEN points > 0 THEN points ELSE 0 END) as total_earned,
    SUM(CASE WHEN points < 0 THEN ABS(points) ELSE 0 END) as total_spent,
    COUNT(DISTINCT user_id) as active_users
FROM points_record
WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
GROUP BY DATE(created_at)
ON DUPLICATE KEY UPDATE
    total_earned = VALUES(total_earned),
    total_spent = VALUES(total_spent),
    active_users = VALUES(active_users);
