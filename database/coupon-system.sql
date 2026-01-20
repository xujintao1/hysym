-- 优惠券管理系统数据库脚本

-- 1. 优惠券表
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
  `coupon_code` VARCHAR(50) UNIQUE COMMENT '优惠券编码',
  `coupon_category` VARCHAR(20) NOT NULL COMMENT '优惠券分类：CATEGORY-品类券/BRAND-品牌券',
  
  -- 关联信息
  `category_id` BIGINT COMMENT '品类ID（品类券使用）',
  `category_name` VARCHAR(50) COMMENT '品类名称',
  `brand_id` BIGINT COMMENT '品牌ID（品牌券使用）',
  `brand_name` VARCHAR(50) COMMENT '品牌名称',
  `brand_logo` VARCHAR(200) COMMENT '品牌Logo',
  
  -- 优惠信息
  `type` VARCHAR(20) NOT NULL DEFAULT 'CASH' COMMENT '类型：DISCOUNT-折扣券/CASH-代金券',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '面额/折扣值',
  `min_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '使用门槛',
  
  -- 发放信息
  `total_count` INT NOT NULL DEFAULT 0 COMMENT '发放总量',
  `received_count` INT DEFAULT 0 COMMENT '已领取数量',
  `used_count` INT DEFAULT 0 COMMENT '已使用数量',
  `limit_per_user` INT DEFAULT 1 COMMENT '每人限领数量',
  
  -- 有效期
  `validity_type` VARCHAR(20) DEFAULT 'FIXED' COMMENT '有效期类型：FIXED-固定日期/RELATIVE-相对天数',
  `valid_days` INT COMMENT '有效天数（相对天数）',
  `start_time` DATETIME COMMENT '开始时间（固定日期）',
  `end_time` DATETIME COMMENT '结束时间（固定日期）',
  
  -- 使用规则
  `scope` VARCHAR(200) COMMENT '使用范围描述',
  `rules` TEXT COMMENT '使用规则（JSON格式）',
  
  -- 展示信息
  `cover_image` VARCHAR(200) COMMENT '封面图片',
  `description` VARCHAR(500) COMMENT '描述',
  `priority` INT DEFAULT 0 COMMENT '优先级（越大越靠前）',
  `sort_order` INT DEFAULT 0 COMMENT '排序（越小越靠前）',
  
  -- 状态
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `is_shown` TINYINT DEFAULT 1 COMMENT '是否在领券中心展示',
  
  -- 时间戳
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
  
  INDEX `idx_category` (`coupon_category`),
  INDEX `idx_brand` (`brand_id`),
  INDEX `idx_category_id` (`category_id`),
  INDEX `idx_status` (`status`, `is_shown`),
  INDEX `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 2. 用户优惠券表
CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
  `coupon_code` VARCHAR(50) COMMENT '优惠券码',
  
  -- 优惠券信息快照（避免关联查询）
  `coupon_name` VARCHAR(100) COMMENT '优惠券名称',
  `coupon_type` VARCHAR(20) COMMENT '优惠券类型',
  `amount` DECIMAL(10,2) COMMENT '面额',
  `min_amount` DECIMAL(10,2) COMMENT '使用门槛',
  
  -- 状态信息
  `status` VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '状态：AVAILABLE-可用/USED-已用/EXPIRED-过期',
  `receive_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` DATETIME COMMENT '使用时间',
  `expire_time` DATETIME COMMENT '过期时间',
  
  -- 使用信息
  `order_id` BIGINT COMMENT '使用订单ID',
  `discount_amount` DECIMAL(10,2) COMMENT '实际优惠金额',
  
  -- 时间戳
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  INDEX `idx_user` (`user_id`, `status`),
  INDEX `idx_coupon` (`coupon_id`),
  INDEX `idx_expire` (`expire_time`),
  INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- 3. 插入测试数据

-- 品类券测试数据
INSERT INTO `coupon` (
  `name`, `coupon_code`, `coupon_category`, `category_id`, `category_name`,
  `type`, `amount`, `min_amount`, `total_count`, `limit_per_user`,
  `validity_type`, `start_time`, `end_time`, `scope`, `rules`,
  `cover_image`, `description`, `priority`, `sort_order`, `status`, `is_shown`
) VALUES
(
  '男装指定专柜100元券', 'CAT_MEN_100', 'CATEGORY', 1, '男装',
  'CASH', 100.00, 800.00, 1000, 1,
  'FIXED', '2024-11-18 00:00:00', '2024-12-31 23:59:59', '适用于男装分类商品',
  '["本券限在指定男装专柜使用","单笔订单满800元可用","不可与其他优惠券叠加使用","有效期至2024年12月31日"]',
  'https://picsum.photos/200/200?random=1', '男装专柜专享优惠', 90, 1, 1, 1
),
(
  '【数码家电】50元券', 'CAT_DIGITAL_50', 'CATEGORY', 2, '数码家电',
  'CASH', 50.00, 500.00, 500, 1,
  'FIXED', '2024-11-18 00:00:00', '2025-11-30 23:59:59', '适用于数码家电分类商品',
  '["适用于数码家电分类所有商品","单笔订单满500元可用","不可与其他优惠券叠加使用","有效期至2025年11月30日"]',
  'https://picsum.photos/200/200?random=2', '数码家电限时优惠', 85, 2, 1, 1
);

-- 品牌券测试数据
INSERT INTO `coupon` (
  `name`, `coupon_code`, `coupon_category`, `brand_id`, `brand_name`, `brand_logo`,
  `type`, `amount`, `min_amount`, `total_count`, `limit_per_user`,
  `validity_type`, `valid_days`, `scope`, `rules`,
  `cover_image`, `description`, `priority`, `sort_order`, `status`, `is_shown`
) VALUES
(
  '【361°kids】10元券', 'BRAND_361_10', 'BRAND', 1, '361°kids', 'https://picsum.photos/200/200?random=361',
  'CASH', 10.00, 110.00, 200, 1,
  'RELATIVE', 30, '适用于361°kids品牌商品',
  '["限361°kids品牌商品使用","单笔订单满110元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=361', '361°kids品牌专享', 80, 10, 1, 1
),
(
  '【阿迪达斯儿童】50元券', 'BRAND_ADIDAS_50', 'BRAND', 2, '阿迪达斯儿童', 'https://picsum.photos/200/200?random=adidas',
  'CASH', 50.00, 500.00, 300, 1,
  'RELATIVE', 30, '适用于阿迪达斯儿童品牌商品',
  '["限阿迪达斯儿童品牌商品使用","每满500元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=adidas', '阿迪达斯儿童品牌', 75, 11, 1, 1
),
(
  '【安莉芳】20元券', 'BRAND_EMBRY_20', 'BRAND', 3, '安莉芳', 'https://picsum.photos/200/200?random=embry',
  'CASH', 20.00, 99.00, 150, 1,
  'RELATIVE', 30, '适用于安莉芳品牌商品',
  '["限安莉芳品牌商品使用","单笔订单满99元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=embry', '安莉芳品牌专享', 70, 12, 1, 1
),
(
  '【左西】20元券', 'BRAND_ZUOXI_20', 'BRAND', 4, '左西', 'https://picsum.photos/200/200?random=zuoxi',
  'CASH', 20.00, 200.00, 100, 1,
  'RELATIVE', 30, '适用于左西品牌商品',
  '["限左西品牌商品使用","单笔订单满200元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=zuoxi', '左西品牌专享', 65, 13, 1, 1
),
(
  '【哈吉斯】50元券', 'BRAND_HUGGIES_50', 'BRAND', 5, '哈吉斯', 'https://picsum.photos/200/200?random=huggies',
  'CASH', 50.00, 1000.00, 80, 1,
  'RELATIVE', 30, '适用于哈吉斯品牌商品',
  '["限哈吉斯品牌商品使用","单笔订单满1000元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=huggies', '哈吉斯品牌专享', 60, 14, 1, 1
),
(
  '【鄂尔多斯】50元券', 'BRAND_ERDOS_50', 'BRAND', 6, '鄂尔多斯', 'https://picsum.photos/200/200?random=erdos',
  'CASH', 50.00, 51.00, 120, 1,
  'RELATIVE', 30, '适用于鄂尔多斯品牌商品',
  '["限鄂尔多斯品牌商品使用","单笔订单满51元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=erdos', '鄂尔多斯品牌专享', 55, 15, 1, 1
);
