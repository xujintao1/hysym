-- 商贸城会员系统缺失表补充脚本
-- 基于现有Docker数据库，补充缺失的表结构

USE mall_member;

-- 用户表（如果不存在users表，需要创建）
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(100) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    nickname VARCHAR(100) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    points INT DEFAULT 0 COMMENT '积分',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 会员等级表
DROP TABLE IF EXISTS member_levels;
CREATE TABLE member_levels (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '等级ID',
    name VARCHAR(50) NOT NULL COMMENT '等级名称',
    min_points INT NOT NULL COMMENT '最低积分',
    discount DECIMAL(3,2) DEFAULT 1.00 COMMENT '折扣率',
    description TEXT COMMENT '等级描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_min_points (min_points)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级表';

-- 商品规格表
DROP TABLE IF EXISTS product_specs;
CREATE TABLE product_specs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '规格ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    spec_name VARCHAR(100) NOT NULL COMMENT '规格名称（如颜色、尺寸）',
    spec_value VARCHAR(100) NOT NULL COMMENT '规格值（如红色、L）',
    price_diff DECIMAL(10,2) DEFAULT 0.00 COMMENT '价格差异',
    stock INT DEFAULT 0 COMMENT '库存数量',
    sku_code VARCHAR(100) COMMENT 'SKU编码',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (product_id) REFERENCES product(id),
    INDEX idx_product_id (product_id),
    INDEX idx_sku_code (sku_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格表';

-- 商品标签表
DROP TABLE IF EXISTS product_tags;
CREATE TABLE product_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    tag_name VARCHAR(50) NOT NULL COMMENT '标签名称',
    tag_color VARCHAR(20) DEFAULT '#ff4444' COMMENT '标签颜色',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (product_id) REFERENCES product(id),
    INDEX idx_product_id (product_id),
    INDEX idx_tag_name (tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品标签表';

-- 会员权益表
DROP TABLE IF EXISTS member_benefits;
CREATE TABLE member_benefits (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权益ID',
    level_id BIGINT NOT NULL COMMENT '会员等级ID',
    benefit_type VARCHAR(50) NOT NULL COMMENT '权益类型：discount-折扣，points-积分倍数，shipping-免运费',
    benefit_value DECIMAL(10,2) NOT NULL COMMENT '权益值',
    description VARCHAR(255) COMMENT '权益描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (level_id) REFERENCES member_levels(id),
    INDEX idx_level_id (level_id),
    INDEX idx_benefit_type (benefit_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员权益表';

-- 用户收货地址表
DROP TABLE IF EXISTS user_addresses;
CREATE TABLE user_addresses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    consignee VARCHAR(100) NOT NULL COMMENT '收货人姓名',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    province VARCHAR(50) NOT NULL COMMENT '省份',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    district VARCHAR(50) NOT NULL COMMENT '区县',
    address VARCHAR(255) NOT NULL COMMENT '详细地址',
    postal_code VARCHAR(10) COMMENT '邮政编码',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认地址：1-是，0-否',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收货地址表';

-- 积分记录表
DROP TABLE IF EXISTS points_records;
CREATE TABLE points_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    points INT NOT NULL COMMENT '积分变化量（正数为增加，负数为减少）',
    type VARCHAR(50) NOT NULL COMMENT '积分类型：order-订单消费，sign-签到，activity-活动奖励',
    description VARCHAR(255) COMMENT '积分说明',
    order_id BIGINT COMMENT '关联订单ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 导航模块表
DROP TABLE IF EXISTS navigation_items;
CREATE TABLE navigation_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '导航ID',
    name VARCHAR(50) NOT NULL COMMENT '导航名称',
    icon VARCHAR(500) COMMENT '图标URL',
    type VARCHAR(50) NOT NULL COMMENT '类型：page-页面，category-分类，external-外部链接',
    target VARCHAR(255) COMMENT '跳转目标',
    badge VARCHAR(20) COMMENT '角标文字',
    sort_order INT DEFAULT 0 COMMENT '排序权重',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_sort_order (sort_order),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导航模块表';

-- 活动推广表
DROP TABLE IF EXISTS promotions;
CREATE TABLE promotions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    title VARCHAR(255) NOT NULL COMMENT '活动标题',
    subtitle VARCHAR(255) COMMENT '活动副标题',
    description TEXT COMMENT '活动描述',
    image VARCHAR(500) COMMENT '活动图片',
    type VARCHAR(50) NOT NULL COMMENT '活动类型：group_buy-拼团，flash_sale-秒杀，discount-折扣',
    start_time TIMESTAMP NOT NULL COMMENT '开始时间',
    end_time TIMESTAMP NOT NULL COMMENT '结束时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_time (start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动推广表';

-- 拼团活动表
DROP TABLE IF EXISTS group_buying;
CREATE TABLE group_buying (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '拼团ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    promotion_id BIGINT COMMENT '活动ID',
    group_price DECIMAL(10,2) NOT NULL COMMENT '拼团价格',
    min_people INT NOT NULL COMMENT '最少成团人数',
    max_people INT COMMENT '最多成团人数',
    current_people INT DEFAULT 0 COMMENT '当前参团人数',
    success_count INT DEFAULT 0 COMMENT '成团次数',
    status TINYINT DEFAULT 1 COMMENT '状态：1-进行中，0-已结束',
    start_time TIMESTAMP NOT NULL COMMENT '开始时间',
    end_time TIMESTAMP NOT NULL COMMENT '结束时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (promotion_id) REFERENCES promotions(id),
    INDEX idx_product_id (product_id),
    INDEX idx_status (status),
    INDEX idx_time (start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动表';

-- 商品收藏表
DROP TABLE IF EXISTS user_favorites;
CREATE TABLE user_favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES product(id),
    UNIQUE KEY uk_user_product (user_id, product_id),
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏表';

-- 搜索记录表
DROP TABLE IF EXISTS search_records;
CREATE TABLE search_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '搜索ID',
    user_id BIGINT COMMENT '用户ID（可为空，支持匿名搜索）',
    keyword VARCHAR(255) NOT NULL COMMENT '搜索关键词',
    result_count INT DEFAULT 0 COMMENT '搜索结果数量',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '搜索时间',
    INDEX idx_user_id (user_id),
    INDEX idx_keyword (keyword),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索记录表';

-- 系统配置表
DROP TABLE IF EXISTS system_config;
CREATE TABLE system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    description VARCHAR(255) COMMENT '配置描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';
