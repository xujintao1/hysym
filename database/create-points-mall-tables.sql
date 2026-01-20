-- =============================================
-- 积分商城相关表结构
-- =============================================

-- 积分商品表
CREATE TABLE IF NOT EXISTS `points_product` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `description` TEXT COMMENT '商品描述',
    `image` VARCHAR(500) COMMENT '商品图片URL',
    `points_price` INT NOT NULL COMMENT '所需积分',
    `original_price` DECIMAL(10,2) DEFAULT 0 COMMENT '原价（市场价，仅展示用）',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    `exchanged_count` INT DEFAULT 0 COMMENT '已兑换数量',
    `category` VARCHAR(50) DEFAULT 'GENERAL' COMMENT '分类：GENERAL-通用/COUPON-优惠券/GIFT-礼品/VIRTUAL-虚拟商品',
    `coupon_id` BIGINT DEFAULT NULL COMMENT '关联优惠券ID（当category=COUPON时）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
    `sort_order` INT DEFAULT 0 COMMENT '排序（越大越靠前）',
    `limit_per_user` INT DEFAULT 0 COMMENT '每人限兑数量（0表示不限）',
    `start_time` DATETIME DEFAULT NULL COMMENT '兑换开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '兑换结束时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_status` (`status`),
    INDEX `idx_category` (`category`),
    INDEX `idx_sort` (`sort_order` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分商品表';

-- 积分兑换记录表
CREATE TABLE IF NOT EXISTS `points_exchange_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    `exchange_no` VARCHAR(50) NOT NULL COMMENT '兑换单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称（冗余）',
    `product_image` VARCHAR(500) COMMENT '商品图片（冗余）',
    `points_cost` INT NOT NULL COMMENT '消耗积分',
    `quantity` INT DEFAULT 1 COMMENT '兑换数量',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-待发货 1-已发货 2-已完成 3-已取消',
    `receiver_name` VARCHAR(50) COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) COMMENT '收货人电话',
    `receiver_address` VARCHAR(500) COMMENT '收货地址',
    `logistics_company` VARCHAR(50) COMMENT '物流公司',
    `logistics_no` VARCHAR(100) COMMENT '物流单号',
    `coupon_id` BIGINT DEFAULT NULL COMMENT '关联优惠券ID（虚拟商品）',
    `user_coupon_id` BIGINT DEFAULT NULL COMMENT '发放的用户优惠券ID',
    `remark` VARCHAR(500) COMMENT '备注',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '兑换时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_exchange_no` (`exchange_no`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_product_id` (`product_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分兑换记录表';

-- 插入示例数据
INSERT INTO `points_product` (`name`, `description`, `image`, `points_price`, `original_price`, `stock`, `category`, `status`, `sort_order`, `limit_per_user`) VALUES
('10元无门槛优惠券', '全场通用，无使用门槛', '/images/points-mall/coupon-10.png', 100, 10.00, 999, 'COUPON', 1, 100, 5),
('20元满100减优惠券', '满100元可用', '/images/points-mall/coupon-20.png', 180, 20.00, 500, 'COUPON', 1, 90, 3),
('50元满200减优惠券', '满200元可用', '/images/points-mall/coupon-50.png', 400, 50.00, 200, 'COUPON', 1, 80, 2),
('精美钥匙扣', '商贸城定制款精美钥匙扣', '/images/points-mall/keychain.png', 200, 29.00, 100, 'GIFT', 1, 70, 1),
('定制帆布袋', '环保帆布袋，容量大', '/images/points-mall/bag.png', 500, 49.00, 50, 'GIFT', 1, 60, 1),
('保温杯', '316不锈钢保温杯500ml', '/images/points-mall/cup.png', 1000, 99.00, 30, 'GIFT', 1, 50, 1),
('VIP会员体验卡', '7天VIP会员体验', '/images/points-mall/vip-card.png', 300, 30.00, 999, 'VIRTUAL', 1, 40, 1),
('停车券2小时', '商贸城停车场2小时免费停车', '/images/points-mall/parking.png', 150, 20.00, 999, 'VIRTUAL', 1, 30, 10);
