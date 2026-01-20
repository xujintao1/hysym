-- 修复积分规则表
-- 在MySQL命令行中执行此脚本

USE mall_member;

-- 1. 查看当前表结构
DESCRIBE points_rule;

-- 2. 删除旧表（如果结构有问题）
DROP TABLE IF EXISTS points_rule;

-- 3. 重新创建正确的表
CREATE TABLE `points_rule` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
    `rule_type` VARCHAR(50) NOT NULL COMMENT '规则类型',
    `points` INT NOT NULL COMMENT '积分数量',
    `valid_days` INT DEFAULT 365 COMMENT '有效期（天）',
    `description` TEXT COMMENT '规则说明',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `extra` JSON COMMENT '扩展配置',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_type` (`rule_type`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';

-- 4. 插入数据
INSERT INTO `points_rule` (`rule_name`, `rule_type`, `points`, `valid_days`, `description`, `status`) VALUES
('每日签到', 'SIGN_IN', 10, 365, '每天签到可获得10积分', 1),
('消费积分', 'CONSUME', 1, 365, '每消费1元可获得1积分', 1),
('分享商品', 'SHARE', 5, 365, '分享商品可获得5积分', 1),
('商品评价', 'REVIEW', 10, 365, '评价商品可获得10积分', 1),
('邀请好友', 'INVITE', 50, 365, '邀请好友注册可获得50积分', 1),
('生日礼包', 'BIRTHDAY', 100, 30, '生日当天可获得100积分', 1),
('新用户注册', 'REGISTER', 100, 365, '新用户注册可获得100积分', 1);

-- 5. 验证数据
SELECT * FROM points_rule;
SELECT COUNT(*) as 总数 FROM points_rule;
