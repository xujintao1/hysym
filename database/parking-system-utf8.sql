-- 停车场表
CREATE TABLE IF NOT EXISTS parking_lot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    name VARCHAR(100) NOT NULL COMMENT 'name',
    address VARCHAR(200) COMMENT 'address',
    total_spaces INT NOT NULL DEFAULT 0 COMMENT 'total spaces',
    available_spaces INT NOT NULL DEFAULT 0 COMMENT 'available spaces',
    hourly_rate DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT 'hourly rate',
    daily_max DECIMAL(10, 2) COMMENT 'daily max',
    free_minutes INT DEFAULT 15 COMMENT 'free minutes',
    status TINYINT DEFAULT 1 COMMENT 'status',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated at'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户车牌绑定表
CREATE TABLE IF NOT EXISTS user_car_plate (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT 'user ID',
    plate_number VARCHAR(20) NOT NULL COMMENT 'plate number',
    is_default TINYINT DEFAULT 0 COMMENT 'is default',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated at',
    INDEX idx_user_id (user_id),
    UNIQUE KEY uk_user_plate (user_id, plate_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 停车记录表
CREATE TABLE IF NOT EXISTS parking_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT 'user ID',
    parking_lot_id BIGINT NOT NULL COMMENT 'parking lot ID',
    plate_number VARCHAR(20) NOT NULL COMMENT 'plate number',
    entry_time TIMESTAMP NOT NULL COMMENT 'entry time',
    exit_time TIMESTAMP NULL COMMENT 'exit time',
    parking_duration INT COMMENT 'duration minutes',
    fee DECIMAL(10, 2) DEFAULT 0.00 COMMENT 'fee',
    actual_fee DECIMAL(10, 2) DEFAULT 0.00 COMMENT 'actual fee',
    is_member_free TINYINT DEFAULT 0 COMMENT 'member free',
    status TINYINT DEFAULT 0 COMMENT 'status',
    payment_time TIMESTAMP NULL COMMENT 'payment time',
    payment_method VARCHAR(20) COMMENT 'payment method',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated at',
    INDEX idx_user_id (user_id),
    INDEX idx_plate_number (plate_number),
    INDEX idx_parking_lot_id (parking_lot_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 停车发票表
CREATE TABLE IF NOT EXISTS parking_invoice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT 'user ID',
    parking_record_id BIGINT NOT NULL COMMENT 'parking record ID',
    invoice_type TINYINT NOT NULL COMMENT 'invoice type',
    invoice_header VARCHAR(100) NOT NULL COMMENT 'invoice header',
    tax_number VARCHAR(50) COMMENT 'tax number',
    amount DECIMAL(10, 2) NOT NULL COMMENT 'amount',
    status TINYINT DEFAULT 0 COMMENT 'status',
    issued_at TIMESTAMP NULL COMMENT 'issued at',
    invoice_number VARCHAR(50) COMMENT 'invoice number',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated at',
    INDEX idx_user_id (user_id),
    INDEX idx_parking_record_id (parking_record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 停车优惠券表
CREATE TABLE IF NOT EXISTS parking_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    name VARCHAR(100) NOT NULL COMMENT 'name',
    discount_type TINYINT NOT NULL COMMENT 'discount type',
    discount_value DECIMAL(10, 2) NOT NULL COMMENT 'discount value',
    valid_days INT DEFAULT 30 COMMENT 'valid days',
    total_count INT DEFAULT 0 COMMENT 'total count',
    received_count INT DEFAULT 0 COMMENT 'received count',
    used_count INT DEFAULT 0 COMMENT 'used count',
    status TINYINT DEFAULT 1 COMMENT 'status',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated at'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户停车优惠券表
CREATE TABLE IF NOT EXISTS user_parking_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT 'user ID',
    coupon_id BIGINT NOT NULL COMMENT 'coupon ID',
    coupon_name VARCHAR(100) NOT NULL COMMENT 'coupon name',
    discount_type TINYINT NOT NULL COMMENT 'discount type',
    discount_value DECIMAL(10, 2) NOT NULL COMMENT 'discount value',
    status TINYINT DEFAULT 0 COMMENT 'status',
    received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'received at',
    used_at TIMESTAMP NULL COMMENT 'used at',
    expired_at TIMESTAMP NOT NULL COMMENT 'expired at',
    parking_record_id BIGINT COMMENT 'parking record ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated at',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始化停车场数据
INSERT INTO parking_lot (name, address, total_spaces, available_spaces, hourly_rate, daily_max, free_minutes, status) VALUES
('Bengbu Huaishang Wanda Plaza Parking', 'Wanda Plaza, Huaishang District', 500, 33, 5.00, 30.00, 15, 1),
('Bengbu Wanda Plaza Underground Parking', 'Wanda Plaza B1, Bengshan District', 800, 156, 4.00, 25.00, 15, 1),
('Mall Underground Parking', 'Mall B1-B3', 1200, 267, 3.00, 20.00, 30, 1);

-- 初始化停车优惠券
INSERT INTO parking_coupon (name, discount_type, discount_value, valid_days, total_count, status) VALUES
('1 Hour Free Parking', 1, 60, 30, 10000, 1),
('2 Hours Free Parking', 1, 120, 30, 5000, 1),
('20% Off Parking', 2, 0.8, 30, 8000, 1),
('5 Yuan Parking Discount', 3, 5.00, 30, 6000, 1);
