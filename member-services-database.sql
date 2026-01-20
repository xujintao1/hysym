-- ============================================
-- 惠员服务、领券、拼团功能数据库设计
-- ============================================

USE mall_member;

-- ============================================
-- 1. 会员服务表
-- ============================================
CREATE TABLE IF NOT EXISTS `member_service` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(50) NOT NULL COMMENT '服务名称',
    `description` VARCHAR(200) COMMENT '服务描述',
    `cover_image` VARCHAR(500) COMMENT '封面图片',
    `category` VARCHAR(50) COMMENT '服务分类',
    `service_type` VARCHAR(20) DEFAULT 'free' COMMENT '服务类型：free-免费 paid-付费',
    `original_price` DECIMAL(10,2) DEFAULT 0 COMMENT '原价',
    `vip_price` DECIMAL(10,2) DEFAULT 0 COMMENT '会员价',
    `service_location` VARCHAR(200) COMMENT '服务地点',
    `service_time` VARCHAR(100) COMMENT '服务时间',
    `booking_required` TINYINT DEFAULT 0 COMMENT '是否需要预约：1-是 0-否',
    `booking_phone` VARCHAR(50) COMMENT '预约电话',
    `usage_count` INT DEFAULT 0 COMMENT '使用次数',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (`category`),
    INDEX idx_status (`status`),
    INDEX idx_sort (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员服务表';

-- ============================================
-- 2. 优惠券表（增强版）
-- ============================================
CREATE TABLE IF NOT EXISTS `coupon` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：discount-折扣 cash-代金券 gift-礼品券',
    `discount_type` VARCHAR(20) COMMENT '折扣类型：percent-百分比 amount-固定金额',
    `discount_value` DECIMAL(10,2) NOT NULL COMMENT '优惠值',
    `min_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '最低消费金额',
    `brand_logo` VARCHAR(500) COMMENT '品牌Logo',
    `cover_image` VARCHAR(500) COMMENT '封面图片',
    `description` VARCHAR(500) COMMENT '描述',
    `total_count` INT DEFAULT 0 COMMENT '发行总量（0-不限量）',
    `received_count` INT DEFAULT 0 COMMENT '已领取数量',
    `used_count` INT DEFAULT 0 COMMENT '已使用数量',
    `per_user_limit` INT DEFAULT 1 COMMENT '每人限领数量',
    `valid_days` INT DEFAULT 30 COMMENT '有效天数',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `applicable_category` VARCHAR(500) COMMENT '适用分类（多个用逗号分隔）',
    `applicable_products` TEXT COMMENT '适用商品（多个用逗号分隔）',
    `priority` INT DEFAULT 0 COMMENT '优先级',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_type (`type`),
    INDEX idx_status (`status`),
    INDEX idx_time (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- ============================================
-- 3. 用户优惠券领取记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `user_coupon` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
    `coupon_code` VARCHAR(50) UNIQUE COMMENT '券码',
    `status` VARCHAR(20) DEFAULT 'unused' COMMENT '状态：unused-未使用 used-已使用 expired-已过期',
    `receive_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    `use_time` DATETIME COMMENT '使用时间',
    `expire_time` DATETIME COMMENT '过期时间',
    `order_id` BIGINT COMMENT '使用订单ID',
    INDEX idx_user (`user_id`),
    INDEX idx_coupon (`coupon_id`),
    INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ============================================
-- 4. 拼团活动表
-- ============================================
CREATE TABLE IF NOT EXISTS `group_buying` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `activity_name` VARCHAR(100) NOT NULL COMMENT '活动名称',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `product_image` VARCHAR(500) COMMENT '商品图片',
    `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
    `group_price` DECIMAL(10,2) NOT NULL COMMENT '拼团价',
    `required_members` INT DEFAULT 2 COMMENT '成团人数',
    `current_groups` INT DEFAULT 0 COMMENT '当前拼团数',
    `total_sold` INT DEFAULT 0 COMMENT '总销量',
    `stock` INT DEFAULT 0 COMMENT '库存',
    `group_time_limit` INT DEFAULT 24 COMMENT '拼团时限（小时）',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `description` TEXT COMMENT '活动描述',
    `rules` TEXT COMMENT '活动规则',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-进行中 0-已结束',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_product (`product_id`),
    INDEX idx_status (`status`),
    INDEX idx_time (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动表';

-- ============================================
-- 5. 拼团记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `group_buying_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `group_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '团ID',
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `leader_user_id` BIGINT NOT NULL COMMENT '团长用户ID',
    `leader_nickname` VARCHAR(100) COMMENT '团长昵称',
    `leader_avatar` VARCHAR(500) COMMENT '团长头像',
    `required_members` INT DEFAULT 2 COMMENT '所需人数',
    `current_members` INT DEFAULT 1 COMMENT '当前人数',
    `status` VARCHAR(20) DEFAULT 'forming' COMMENT '状态：forming-组团中 success-成团 failed-失败',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `expire_time` DATETIME COMMENT '过期时间',
    `success_time` DATETIME COMMENT '成团时间',
    INDEX idx_activity (`activity_id`),
    INDEX idx_leader (`leader_user_id`),
    INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团记录表';

-- ============================================
-- 6. 拼团参与者表
-- ============================================
CREATE TABLE IF NOT EXISTS `group_buying_member` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `group_id` VARCHAR(50) NOT NULL COMMENT '团ID',
    `record_id` BIGINT NOT NULL COMMENT '拼团记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `nickname` VARCHAR(100) COMMENT '昵称',
    `avatar` VARCHAR(500) COMMENT '头像',
    `join_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '参团时间',
    `order_id` BIGINT COMMENT '订单ID',
    INDEX idx_group (`group_id`),
    INDEX idx_record (`record_id`),
    INDEX idx_user (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团参与者表';

-- ============================================
-- 插入测试数据
-- ============================================

-- 会员服务测试数据
INSERT INTO `member_service` (`name`, `description`, `cover_image`, `category`, `service_type`, `usage_count`, `sort_order`, `status`) VALUES
('免费清洗珠宝/眼镜', '洗亮宝贝 焕然如新', 'https://via.placeholder.com/300x200/667eea/ffffff?text=清洗眼镜', '惠员服务', 'free', 1234, 1, 1),
('免费贴膜', '轻博透薄 守护视界', 'https://via.placeholder.com/300x200/43e97b/ffffff?text=贴膜', '惠员服务', 'free', 856, 2, 1),
('免费打印照片', '多彩生活一印留存', 'https://via.placeholder.com/300x200/fa709a/ffffff?text=打印照片', '惠员服务', 'free', 645, 3, 1),
('免费改衣', '爱裁剪 从心剪裁', 'https://via.placeholder.com/300x200/4facfe/ffffff?text=改衣', '惠员服务', 'free', 423, 4, 1),
('免费更换表带', '时刻焕新 每日惊喜新', 'https://via.placeholder.com/300x200/f093fb/ffffff?text=更换表带', '惠员服务', 'free', 312, 5, 1),
('免费测体脂+测血压', '国庆无忧 健康常伴', 'https://via.placeholder.com/300x200/ffecd2/ffffff?text=测体脂', '惠员服务', 'free', 567, 6, 1),
('免费手部护理', '温柔呵护 玉手生辉', 'https://via.placeholder.com/300x200/a8edea/ffffff?text=手部护理', '惠员服务', 'free', 289, 7, 1),
('免费美甲', '指尖艺术 精致生活', 'https://via.placeholder.com/300x200/ff9a9e/ffffff?text=美甲', '惠员服务', 'free', 401, 8, 1),
('免费修眉', '眉眼生花 气质加分', 'https://via.placeholder.com/300x200/667eea/ffffff?text=修眉', '惠员服务', 'free', 356, 9, 1);

-- 优惠券测试数据
INSERT INTO `coupon` (`name`, `type`, `discount_type`, `discount_value`, `min_amount`, `brand_logo`, `description`, `total_count`, `received_count`, `per_user_limit`, `valid_days`, `sort_order`, `status`) VALUES
('天天领红包', 'cash', 'amount', 1.00, 0, 'https://via.placeholder.com/100x100/ff4d4f/ffffff?text=红包', '每日限量领取，先到先得', 10000, 3456, 1, 1, 1, 1),
('男装棉服专柜100元券', 'cash', 'amount', 100.00, 800, 'https://via.placeholder.com/100x100/667eea/ffffff?text=银泰', '满800可用', 500, 234, 1, 30, 2, 1),
('【数码家电】50元券', 'cash', 'amount', 50.00, 500, 'https://via.placeholder.com/100x100/43e97b/ffffff?text=银泰', '满500可用', 1000, 456, 1, 30, 3, 1),
('美妆护肤满200减30', 'cash', 'amount', 30.00, 200, 'https://via.placeholder.com/100x100/fa709a/ffffff?text=美妆', '满200可用', 2000, 789, 2, 15, 4, 1),
('运动户外8折券', 'discount', 'percent', 0.80, 100, 'https://via.placeholder.com/100x100/4facfe/ffffff?text=运动', '满100可用', 800, 345, 1, 7, 5, 1);

-- 拼团活动测试数据
INSERT INTO `group_buying` (`activity_name`, `product_id`, `product_name`, `product_image`, `original_price`, `group_price`, `required_members`, `current_groups`, `total_sold`, `stock`, `start_time`, `end_time`, `sort_order`, `status`) VALUES
('【双面德绒】EXING男士半高领毛衣', 101, 'EXING男士半高领毛衣', 'https://via.placeholder.com/300x300/667eea/ffffff?text=毛衣', 499.00, 49.80, 2, 213, 253, 500, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 1),
('【怡合珍选】十支装成人双重防护口罩', 102, '十支装成人双重防护口罩', 'https://via.placeholder.com/300x300/43e97b/ffffff?text=口罩', 18.90, 9.90, 3, 88, 99, 1000, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 2, 1),
('蔡洁娜柔润保湿露150g', 103, '蔡洁娜柔润保湿露', 'https://via.placeholder.com/300x300/fa709a/ffffff?text=保湿露', 168.00, 79.00, 2, 27, 47, 300, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 3, 1),
('【男女款秋冬款软糯半高领双重防护针织衫】', 104, '秋冬软糯针织衫', 'https://via.placeholder.com/300x300/4facfe/ffffff?text=针织衫', 299.00, 99.90, 2, 34, 46, 200, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 4, 1);

-- 查看数据
SELECT '=== 会员服务 ===' as '数据类型';
SELECT id, name, category, service_type, usage_count, status FROM member_service;

SELECT '=== 优惠券 ===' as '数据类型';
SELECT id, name, type, discount_value, min_amount, received_count, status FROM coupon;

SELECT '=== 拼团活动 ===' as '数据类型';
SELECT id, product_name, original_price, group_price, required_members, current_groups, total_sold, status FROM group_buying;

SELECT '=== 数据统计 ===' as '统计信息';
SELECT 
    (SELECT COUNT(*) FROM member_service) as '会员服务数',
    (SELECT COUNT(*) FROM coupon) as '优惠券数',
    (SELECT COUNT(*) FROM group_buying) as '拼团活动数';
