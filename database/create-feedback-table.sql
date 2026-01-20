-- 意见反馈表
CREATE TABLE IF NOT EXISTS `feedback` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `user_nickname` VARCHAR(100) COMMENT '用户昵称',
    `user_phone` VARCHAR(20) COMMENT '用户手机号',
    `feedback_type` TINYINT DEFAULT 4 COMMENT '反馈类型：1-功能建议 2-问题反馈 3-投诉 4-其他',
    `content` TEXT NOT NULL COMMENT '反馈内容',
    `images` VARCHAR(1000) COMMENT '图片URL（多张用逗号分隔）',
    `contact_info` VARCHAR(100) COMMENT '联系方式',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-已回复 3-已关闭',
    `reply_content` TEXT COMMENT '管理员回复内容',
    `reply_time` DATETIME COMMENT '回复时间',
    `reply_admin_id` BIGINT COMMENT '回复管理员ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否 1-是',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_feedback_type` (`feedback_type`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='意见反馈表';

-- 公告表
CREATE TABLE IF NOT EXISTS `announcement` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `cover_image` VARCHAR(500) COMMENT '封面图片',
    `category` VARCHAR(50) DEFAULT 'SYSTEM' COMMENT '分类：SYSTEM-系统公告 ACTIVITY-活动公告 NOTICE-通知',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
    `view_count` INT DEFAULT 0 COMMENT '阅读量',
    `publish_time` DATETIME COMMENT '发布时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-否 1-是',
    INDEX `idx_category` (`category`),
    INDEX `idx_status` (`status`),
    INDEX `idx_is_top` (`is_top`),
    INDEX `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 系统配置表（用于客服、积分规则等配置）
CREATE TABLE IF NOT EXISTS `system_config` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    `config_value` TEXT COMMENT '配置值',
    `config_type` VARCHAR(50) DEFAULT 'STRING' COMMENT '配置类型：STRING/JSON/NUMBER',
    `description` VARCHAR(500) COMMENT '配置说明',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 初始化客服配置
INSERT INTO `system_config` (`config_key`, `config_value`, `config_type`, `description`) VALUES
('customer_service_phone', '400-123-4567', 'STRING', '客服电话'),
('customer_service_hours', '09:00-21:00', 'STRING', '客服工作时间'),
('customer_service_qrcode', '', 'STRING', '客服二维码图片URL'),
('points_rule', '{"ratio": 1, "description": "消费1元=1积分"}', 'JSON', '积分规则配置'),
('enterprise_enabled', 'true', 'STRING', '是否开启企业福利功能');
