-- 停车场表
CREATE TABLE IF NOT EXISTS parking_lot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '停车场ID',
    name VARCHAR(100) NOT NULL COMMENT '停车场名称',
    address VARCHAR(200) COMMENT '地址',
    total_spaces INT NOT NULL DEFAULT 0 COMMENT '总车位数',
    available_spaces INT NOT NULL DEFAULT 0 COMMENT '剩余车位数',
    hourly_rate DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '小时费率',
    daily_max DECIMAL(10, 2) COMMENT '单日最高费用',
    free_minutes INT DEFAULT 15 COMMENT '免费停车分钟数',
    status TINYINT DEFAULT 1 COMMENT '状态：0-关闭 1-开放',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场表';

-- 用户车牌绑定表
CREATE TABLE IF NOT EXISTS user_car_plate (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '绑定ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    plate_number VARCHAR(20) NOT NULL COMMENT '车牌号',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认：0-否 1-是',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    UNIQUE KEY uk_user_plate (user_id, plate_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户车牌绑定表';

-- 停车记录表
CREATE TABLE IF NOT EXISTS parking_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '停车记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    parking_lot_id BIGINT NOT NULL COMMENT '停车场ID',
    plate_number VARCHAR(20) NOT NULL COMMENT '车牌号',
    entry_time TIMESTAMP NOT NULL COMMENT '入场时间',
    exit_time TIMESTAMP NULL COMMENT '出场时间',
    parking_duration INT COMMENT '停车时长（分钟）',
    fee DECIMAL(10, 2) DEFAULT 0.00 COMMENT '应缴费用',
    actual_fee DECIMAL(10, 2) DEFAULT 0.00 COMMENT '实际支付费用',
    is_member_free TINYINT DEFAULT 0 COMMENT '会员免费：0-否 1-是',
    status TINYINT DEFAULT 0 COMMENT '状态：0-停车中 1-已缴费 2-已出场',
    payment_time TIMESTAMP NULL COMMENT '缴费时间',
    payment_method VARCHAR(20) COMMENT '支付方式',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_plate_number (plate_number),
    INDEX idx_parking_lot_id (parking_lot_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车记录表';

-- 停车发票表
CREATE TABLE IF NOT EXISTS parking_invoice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '发票ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    parking_record_id BIGINT NOT NULL COMMENT '停车记录ID',
    invoice_type TINYINT NOT NULL COMMENT '发票类型：1-电子发票 2-纸质发票',
    invoice_header VARCHAR(100) NOT NULL COMMENT '发票抬头',
    tax_number VARCHAR(50) COMMENT '税号',
    amount DECIMAL(10, 2) NOT NULL COMMENT '发票金额',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待开票 1-已开票',
    issued_at TIMESTAMP NULL COMMENT '开票时间',
    invoice_number VARCHAR(50) COMMENT '发票号码',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_parking_record_id (parking_record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车发票表';

-- 停车优惠券表
CREATE TABLE IF NOT EXISTS parking_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '优惠券ID',
    name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    discount_type TINYINT NOT NULL COMMENT '优惠类型：1-免费时长 2-折扣 3-减免金额',
    discount_value DECIMAL(10, 2) NOT NULL COMMENT '优惠值（分钟数/折扣率/金额）',
    valid_days INT DEFAULT 30 COMMENT '有效天数',
    total_count INT DEFAULT 0 COMMENT '发放总数',
    received_count INT DEFAULT 0 COMMENT '已领取数量',
    used_count INT DEFAULT 0 COMMENT '已使用数量',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车优惠券表';

-- 用户停车优惠券表
CREATE TABLE IF NOT EXISTS user_parking_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    coupon_name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    discount_type TINYINT NOT NULL COMMENT '优惠类型',
    discount_value DECIMAL(10, 2) NOT NULL COMMENT '优惠值',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未使用 1-已使用 2-已过期',
    received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    used_at TIMESTAMP NULL COMMENT '使用时间',
    expired_at TIMESTAMP NOT NULL COMMENT '过期时间',
    parking_record_id BIGINT COMMENT '使用的停车记录ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户停车优惠券表';

-- 初始化数据
INSERT INTO parking_lot (name, address, total_spaces, available_spaces, hourly_rate, daily_max, free_minutes, status) VALUES
('蚌埠淮上万达广场停车场', '蚌埠市淮上区万达广场', 500, 33, 5.00, 30.00, 15, 1),
('蚌埠万达广场地下停车场', '蚌埠市蚌山区万达广场B1', 800, 156, 4.00, 25.00, 15, 1),
('商贸城地下停车场', '蚌埠市商贸城B1-B3', 1200, 267, 3.00, 20.00, 30, 1);

-- 初始化停车优惠券
INSERT INTO parking_coupon (name, discount_type, discount_value, valid_days, total_count, status) VALUES
('1小时免费停车券', 1, 60, 30, 10000, 1),
('2小时免费停车券', 1, 120, 30, 5000, 1),
('停车8折优惠券', 2, 0.8, 30, 8000, 1),
('停车费减5元', 3, 5.00, 30, 6000, 1);
