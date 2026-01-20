-- ========================================
-- 第三周数据库初始化脚本
-- 功能：积分系统、SKU管理、会员升级
-- 基于Docker实际数据库结构
-- ========================================

USE mall_member;

-- ========================================
-- 1. 积分规则表
-- ========================================
CREATE TABLE IF NOT EXISTS points_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '规则ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_type VARCHAR(50) NOT NULL COMMENT '规则类型：sign-签到，order-订单消费，activity-活动奖励',
    points INT NOT NULL COMMENT '积分值',
    description VARCHAR(255) COMMENT '规则描述',
    condition_value VARCHAR(100) COMMENT '条件值（JSON格式）',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_rule_type (rule_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分规则表';

-- 插入默认积分规则
INSERT INTO points_rule (rule_name, rule_type, points, description) VALUES
('每日签到', 'sign', 10, '每日签到获得10积分'),
('连续签到7天', 'sign', 50, '连续签到7天额外奖励50积分'),
('订单消费', 'order', 1, '每消费1元获得1积分'),
('注册奖励', 'activity', 100, '新用户注册奖励100积分');

-- ========================================
-- 2. 签到记录表
-- ========================================
CREATE TABLE IF NOT EXISTS sign_in_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    sign_date DATE NOT NULL COMMENT '签到日期',
    continuous_days INT DEFAULT 1 COMMENT '连续签到天数',
    points_earned INT NOT NULL COMMENT '获得积分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
    UNIQUE KEY uk_user_date (user_id, sign_date),
    INDEX idx_user_id (user_id),
    INDEX idx_sign_date (sign_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到记录表';

-- ========================================
-- 3. 商品SKU表（独立SKU管理）
-- ========================================
CREATE TABLE IF NOT EXISTS product_sku (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'SKU ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    sku_code VARCHAR(100) NOT NULL COMMENT 'SKU编码',
    sku_name VARCHAR(200) COMMENT 'SKU名称',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10,2) COMMENT '原价',
    cost_price DECIMAL(10,2) COMMENT '成本价',
    stock INT DEFAULT 0 COMMENT '库存数量',
    sales_count INT DEFAULT 0 COMMENT '销量',
    specs TEXT COMMENT '规格组合（JSON格式）',
    image VARCHAR(255) COMMENT 'SKU图片',
    status TINYINT DEFAULT 1 COMMENT '状态：1-上架，0-下架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sku_code (sku_code),
    INDEX idx_product_id (product_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品SKU表';

-- ========================================
-- 4. SKU属性表
-- ========================================
CREATE TABLE IF NOT EXISTS sku_attribute (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '属性ID',
    sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    attr_name VARCHAR(50) NOT NULL COMMENT '属性名称（如：颜色、尺寸）',
    attr_value VARCHAR(100) NOT NULL COMMENT '属性值（如：红色、L码）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_sku_id (sku_id),
    INDEX idx_attr_name (attr_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='SKU属性表';

-- ========================================
-- 5. 会员升级规则表
-- ========================================
CREATE TABLE IF NOT EXISTS member_upgrade_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '规则ID',
    from_level TINYINT NOT NULL COMMENT '起始等级：0-普通，1-银卡，2-金卡，3-白金，4-钻石',
    to_level TINYINT NOT NULL COMMENT '目标等级',
    min_points INT NOT NULL COMMENT '最低积分要求',
    min_consumption DECIMAL(10,2) NOT NULL COMMENT '最低累计消费要求',
    min_orders INT DEFAULT 0 COMMENT '最低订单数要求',
    description VARCHAR(255) COMMENT '规则描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_from_to (from_level, to_level),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员升级规则表';

-- 插入默认升级规则
INSERT INTO member_upgrade_rule (from_level, to_level, min_points, min_consumption, min_orders, description) VALUES
(0, 1, 1000, 1000.00, 5, '普通会员升级到银卡会员：积分≥1000，消费≥1000元，订单≥5笔'),
(1, 2, 5000, 5000.00, 20, '银卡会员升级到金卡会员：积分≥5000，消费≥5000元，订单≥20笔'),
(2, 3, 10000, 10000.00, 50, '金卡会员升级到白金会员：积分≥10000，消费≥10000元，订单≥50笔'),
(3, 4, 50000, 50000.00, 100, '白金会员升级到钻石会员：积分≥50000，消费≥50000元，订单≥100笔');

-- ========================================
-- 6. 会员升级记录表
-- ========================================
CREATE TABLE IF NOT EXISTS member_upgrade_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    from_level TINYINT NOT NULL COMMENT '升级前等级',
    to_level TINYINT NOT NULL COMMENT '升级后等级',
    upgrade_reason VARCHAR(255) COMMENT '升级原因',
    points_at_upgrade INT NOT NULL COMMENT '升级时积分',
    consumption_at_upgrade DECIMAL(10,2) NOT NULL COMMENT '升级时累计消费额',
    orders_at_upgrade INT DEFAULT 0 COMMENT '升级时订单数',
    upgrade_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '升级时间',
    INDEX idx_user_id (user_id),
    INDEX idx_upgrade_time (upgrade_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员升级记录表';

-- ========================================
-- 7. 优惠券模板表（扩展现有coupon表功能）
-- ========================================
CREATE TABLE IF NOT EXISTS coupon_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '模板ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    coupon_type TINYINT NOT NULL COMMENT '优惠券类型：1-代金券，2-折扣券',
    amount DECIMAL(10,2) COMMENT '代金券金额',
    discount DECIMAL(3,2) COMMENT '折扣券折扣',
    min_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费金额',
    valid_days INT NOT NULL COMMENT '有效天数',
    total_count INT NOT NULL COMMENT '发行总数',
    per_user_limit INT DEFAULT 1 COMMENT '每人限领数量',
    description VARCHAR(255) COMMENT '使用说明',
    shop_id BIGINT COMMENT '店铺ID（NULL表示平台券）',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_shop_id (shop_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券模板表';

-- 插入示例优惠券模板
INSERT INTO coupon_template (template_name, coupon_type, amount, min_amount, valid_days, total_count, per_user_limit, description) VALUES
('新人礼包', 1, 20.00, 100.00, 30, 10000, 1, '新用户专享20元代金券，满100元可用'),
('会员专享券', 1, 50.00, 200.00, 15, 5000, 2, '会员专享50元代金券，满200元可用'),
('九折优惠券', 2, NULL, 50.00, 7, 1000, 1, '全场9折优惠，满50元可用');

-- ========================================
-- 8. 创建必要的索引和优化
-- ========================================

-- 为member_user表添加索引（如果不存在）
ALTER TABLE member_user 
    ADD INDEX IF NOT EXISTS idx_points (points),
    ADD INDEX IF NOT EXISTS idx_member_level (member_level),
    ADD INDEX IF NOT EXISTS idx_total_consumption (total_consumption);

-- 为points_records表添加复合索引（如果不存在）
ALTER TABLE points_records 
    ADD INDEX IF NOT EXISTS idx_user_type (user_id, type),
    ADD INDEX IF NOT EXISTS idx_created (created_at);

-- 为product_specs表添加索引（如果不存在）
ALTER TABLE product_specs 
    ADD INDEX IF NOT EXISTS idx_product_stock (product_id, stock);

-- ========================================
-- 9. 插入测试数据
-- ========================================

-- 测试签到记录（假设用户ID=1）
INSERT INTO sign_in_record (user_id, sign_date, continuous_days, points_earned) VALUES
(1, CURDATE() - INTERVAL 2 DAY, 1, 10),
(1, CURDATE() - INTERVAL 1 DAY, 2, 10),
(1, CURDATE(), 3, 10);

-- 测试SKU数据（假设商品ID=1）
INSERT INTO product_sku (product_id, sku_code, sku_name, price, original_price, stock, specs, status) VALUES
(1, 'SKU-001-RED-L', '红色-L码', 99.00, 129.00, 100, '{"颜色":"红色","尺寸":"L"}', 1),
(1, 'SKU-001-RED-XL', '红色-XL码', 99.00, 129.00, 80, '{"颜色":"红色","尺寸":"XL"}', 1),
(1, 'SKU-001-BLUE-L', '蓝色-L码', 99.00, 129.00, 90, '{"颜色":"蓝色","尺寸":"L"}', 1);

-- 测试SKU属性
INSERT INTO sku_attribute (sku_id, attr_name, attr_value) VALUES
(LAST_INSERT_ID(), '颜色', '蓝色'),
(LAST_INSERT_ID(), '尺寸', 'L');

-- ========================================
-- 完成提示
-- ========================================
SELECT '第三周数据库初始化完成！' AS message;
SELECT CONCAT('创建了 ', COUNT(*), ' 张新表') AS result FROM information_schema.tables 
WHERE table_schema = 'mall_member' 
AND table_name IN ('points_rule', 'sign_in_record', 'product_sku', 'sku_attribute', 
                   'member_upgrade_rule', 'member_upgrade_record', 'coupon_template');
