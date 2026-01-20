-- =====================================================
-- 阶段1：核心P0功能数据库表
-- 创建时间：2024-11-15
-- =====================================================

-- 1. 积分规则表
CREATE TABLE IF NOT EXISTS `points_rule` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
    `rule_type` VARCHAR(50) NOT NULL COMMENT '规则类型：SIGN_IN/CONSUME/SHARE/REVIEW/INVITE/BIRTHDAY/REGISTER',
    `points` INT NOT NULL COMMENT '积分数量',
    `valid_days` INT DEFAULT 365 COMMENT '有效期（天）0表示永久',
    `description` TEXT COMMENT '规则说明',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `extra` JSON COMMENT '扩展配置',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_type` (`rule_type`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';

-- 2. 导航管理表
CREATE TABLE IF NOT EXISTS `navigation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '导航名称',
    `icon` VARCHAR(200) COMMENT '图标URL',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：page/category/external',
    `target` VARCHAR(200) NOT NULL COMMENT '跳转目标',
    `badge` VARCHAR(10) COMMENT '角标文字',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_sort` (`sort_order`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导航管理表';

-- 3. 导航图标库表
CREATE TABLE IF NOT EXISTS `navigation_icon` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '图标名称',
    `url` VARCHAR(200) NOT NULL COMMENT '图标URL',
    `category` VARCHAR(20) COMMENT '分类',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图标库表';

-- 4. 退款表
CREATE TABLE IF NOT EXISTS `refund` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `refund_no` VARCHAR(50) UNIQUE NOT NULL COMMENT '退款单号',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '退款金额',
    `reason` VARCHAR(200) COMMENT '退款原因',
    `images` TEXT COMMENT '退款凭证图片(逗号分隔)',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1待审核 2已同意 3已拒绝 4已退款',
    `refund_method` TINYINT COMMENT '退款方式：1原路 2余额',
    `audit_remark` VARCHAR(500) COMMENT '审核备注',
    `audit_time` DATETIME COMMENT '审核时间',
    `refund_time` DATETIME COMMENT '退款时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_order_id` (`order_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_refund_no` (`refund_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款表';

-- 5. 物流公司表
CREATE TABLE IF NOT EXISTS `logistics_company` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `code` VARCHAR(50) UNIQUE NOT NULL COMMENT '物流公司代码',
    `name` VARCHAR(100) NOT NULL COMMENT '物流公司名称',
    `logo` VARCHAR(200) COMMENT 'Logo图片',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流公司表';

-- 6. 订单物流表
CREATE TABLE IF NOT EXISTS `order_logistics` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `logistics_company` VARCHAR(100) COMMENT '物流公司',
    `logistics_code` VARCHAR(50) COMMENT '物流公司代码',
    `tracking_number` VARCHAR(100) COMMENT '物流单号',
    `ship_time` DATETIME COMMENT '发货时间',
    `receive_time` DATETIME COMMENT '签收时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_order_id` (`order_id`),
    INDEX `idx_tracking` (`tracking_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单物流表';

-- 插入物流公司初始数据
INSERT INTO `logistics_company` (`code`, `name`, `sort_order`) VALUES
('SF', '顺丰速运', 1),
('YTO', '圆通速递', 2),
('ZTO', '中通快递', 3),
('STO', '申通快递', 4),
('YD', '韵达快递', 5),
('JTSD', '极兔速递', 6),
('JD', '京东物流', 7),
('EMS', 'EMS', 8),
('BEST', '百世快递', 9),
('DBKD', '德邦快递', 10);

-- 插入积分规则示例数据
INSERT INTO `points_rule` (`rule_name`, `rule_type`, `points`, `valid_days`, `description`, `status`) VALUES
('每日签到', 'SIGN_IN', 10, 365, '每天签到可获得10积分', 1),
('消费积分', 'CONSUME', 1, 365, '每消费1元可获得1积分', 1),
('分享商品', 'SHARE', 5, 365, '分享商品可获得5积分', 1),
('商品评价', 'REVIEW', 10, 365, '评价商品可获得10积分', 1),
('邀请好友', 'INVITE', 50, 365, '邀请好友注册可获得50积分', 1),
('生日礼包', 'BIRTHDAY', 100, 30, '生日当天可获得100积分', 1),
('新用户注册', 'REGISTER', 100, 365, '新用户注册可获得100积分', 1);

-- 插入导航示例数据
INSERT INTO `navigation` (`name`, `icon`, `type`, `target`, `badge`, `sort_order`, `status`) VALUES
('惠员专区', '/icons/vip.svg', 'page', '/pages/vip/index', 'NEW', 1, 1),
('每日红包', '/icons/redpack.svg', 'page', '/pages/redpack/index', 'HOT', 2, 1),
('抽奖活动', '/icons/lottery.svg', 'page', '/pages/lottery/index', '', 3, 1),
('积分商城', '/icons/points.svg', 'page', '/pages/points/index', '', 4, 1),
('优惠券', '/icons/coupon.svg', 'page', '/pages/coupon/index', '', 5, 1),
('拼团特惠', '/icons/group.svg', 'page', '/pages/group/index', '', 6, 1),
('限时秒杀', '/icons/seckill.svg', 'page', '/pages/seckill/index', '', 7, 1),
('新人专享', '/icons/newuser.svg', 'page', '/pages/newuser/index', '', 8, 1),
('品牌精选', '/icons/brand.svg', 'category', '1', '', 9, 1),
('热销推荐', '/icons/hot.svg', 'page', '/pages/recommend/index', '', 10, 1);
