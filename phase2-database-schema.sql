-- ============================================
-- 第二阶段：营销管理新功能数据库表
-- ============================================

USE mall_member;

-- 1. 新人福利礼包表
CREATE TABLE IF NOT EXISTS `newbie_package` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '礼包ID',
  `name` VARCHAR(100) NOT NULL COMMENT '礼包名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '礼包描述',
  `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图片',
  `coupon_ids` VARCHAR(500) DEFAULT NULL COMMENT '包含的优惠券ID列表，逗号分隔',
  `valid_days` INT DEFAULT 7 COMMENT '有效天数',
  `receive_condition` VARCHAR(50) DEFAULT 'new_user' COMMENT '领取条件：new_user-新用户，first_login-首次登录',
  `total_limit` INT DEFAULT 0 COMMENT '总限制数量，0表示不限',
  `user_limit` INT DEFAULT 1 COMMENT '每人限领次数',
  `receive_count` INT DEFAULT 0 COMMENT '已领取数量',
  `use_count` INT DEFAULT 0 COMMENT '已使用数量',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新人福利礼包表';

-- 2. 新人福利领取记录表
CREATE TABLE IF NOT EXISTS `newbie_package_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `package_id` BIGINT NOT NULL COMMENT '礼包ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `receive_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
  `use_status` TINYINT DEFAULT 0 COMMENT '使用状态：0-未使用，1-部分使用，2-全部使用',
  PRIMARY KEY (`id`),
  KEY `idx_package_id` (`package_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新人福利领取记录表';

-- 3. 限时特价表
CREATE TABLE IF NOT EXISTS `flash_sale` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '特价ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(200) DEFAULT NULL COMMENT '商品名称（冗余）',
  `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片（冗余）',
  `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
  `activity_price` DECIMAL(10,2) NOT NULL COMMENT '活动价',
  `stock_limit` INT DEFAULT 0 COMMENT '库存限制，0表示不限',
  `user_limit` INT DEFAULT 1 COMMENT '每人限购数量',
  `sold_count` INT DEFAULT 0 COMMENT '已售数量',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_status_time` (`status`, `start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='限时特价表';

-- 4. 限时特价购买记录表
CREATE TABLE IF NOT EXISTS `flash_sale_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `flash_sale_id` BIGINT NOT NULL COMMENT '特价ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `quantity` INT NOT NULL COMMENT '购买数量',
  `price` DECIMAL(10,2) NOT NULL COMMENT '购买单价',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `order_id` BIGINT DEFAULT NULL COMMENT '订单ID',
  `purchase_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
  PRIMARY KEY (`id`),
  KEY `idx_flash_sale_id` (`flash_sale_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='限时特价购买记录表';

-- 5. 门店服务表
CREATE TABLE IF NOT EXISTS `store_service` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '服务ID',
  `name` VARCHAR(100) NOT NULL COMMENT '服务名称',
  `tag` VARCHAR(100) NOT NULL COMMENT '标签文字',
  `icon` VARCHAR(255) DEFAULT NULL COMMENT '图标URL',
  `bg_color` VARCHAR(100) DEFAULT NULL COMMENT '背景渐变色',
  `link_type` VARCHAR(20) DEFAULT 'page' COMMENT '链接类型：page-页面，url-链接，miniprogram-小程序',
  `link_target` VARCHAR(255) DEFAULT NULL COMMENT '跳转目标',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '服务描述',
  `click_count` INT DEFAULT 0 COMMENT '点击次数',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_sort` (`status`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店服务表';

-- ============================================
-- 插入测试数据
-- ============================================

-- 新人福利礼包测试数据
INSERT INTO `newbie_package` (`name`, `description`, `cover_image`, `coupon_ids`, `valid_days`, `receive_condition`, `total_limit`, `user_limit`, `status`, `sort_order`) VALUES
('新人大礼包', '注册即送超值礼包，包含3张优惠券', 'https://example.com/package1.jpg', '1,2,3', 7, 'new_user', 10000, 1, 1, 1),
('首单特惠包', '首次下单专享优惠券包', 'https://example.com/package2.jpg', '4,5', 15, 'first_order', 5000, 1, 1, 2),
('会员专享礼包', '升级会员即可领取', 'https://example.com/package3.jpg', '6,7,8', 30, 'vip_user', 0, 1, 1, 3);

-- 限时特价测试数据
INSERT INTO `flash_sale` (`product_id`, `product_name`, `product_image`, `original_price`, `activity_price`, `stock_limit`, `user_limit`, `start_time`, `end_time`, `status`, `sort_order`) VALUES
(1, '豆豆鸭冰糖过滤网', 'https://example.com/product1.jpg', 35.60, 16.80, 100, 2, '2025-11-17 10:00:00', '2025-11-30 23:59:59', 1, 1),
(2, '滑鼠印花马桶套', 'https://example.com/product2.jpg', 49.90, 19.90, 50, 1, '2025-11-17 10:00:00', '2025-11-30 23:59:59', 1, 2),
(3, '滴滴溶沫和备洗手液', 'https://example.com/product3.jpg', 59.90, 29.90, 200, 3, '2025-11-17 10:00:00', '2025-11-30 23:59:59', 1, 3);

-- 门店服务测试数据
INSERT INTO `store_service` (`name`, `tag`, `icon`, `bg_color`, `link_type`, `link_target`, `description`, `status`, `sort_order`) VALUES
('专享好物', '专享好物种草', 'https://example.com/icon1.png', 'linear-gradient(135deg, #ff6b6b 0%, #ff8787 100%)', 'page', '/pages/special/index', '发现更多好物', 1, 1),
('独享券', '小程序独享券', 'https://example.com/icon2.png', 'linear-gradient(135deg, #4ecdc4 0%, #63d471 100%)', 'page', '/pages/coupon/index', '领取专属优惠券', 1, 2),
('美丽邂逅', '一次美丽邂逅', 'https://example.com/icon3.png', 'linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)', 'page', '/pages/beauty/index', '美妆护肤专区', 1, 3),
('美食咖啡', '打卡美食咖啡厅', 'https://example.com/icon4.png', 'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)', 'page', '/pages/food/index', '探索美食天地', 1, 4),
('爱推荐', '商品爱推荐之夜', 'https://example.com/icon5.png', 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', 'page', '/pages/recommend/index', '每日精选推荐', 1, 5),
('寻香城材', '寻香城材', 'https://example.com/icon6.png', 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', 'page', '/pages/fragrance/index', '香氛香水专区', 1, 6),
('体验营', '文化体验训练营', 'https://example.com/icon7.png', 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', 'page', '/pages/culture/index', '文化活动体验', 1, 7),
('美妆作坊', '企业美妆相作坊', 'https://example.com/icon8.png', 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', 'page', '/pages/makeup/index', '专业美妆教学', 1, 8),
('美妆超值', '真实美妆超3元', 'https://example.com/icon9.png', 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)', 'page', '/pages/deal/index', '超值美妆特惠', 1, 9),
('肌时心', '肌时心美妆3分钟', 'https://example.com/icon10.png', 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)', 'page', '/pages/skincare/index', '3分钟护肤攻略', 1, 10);

-- 创建索引以提高查询性能
CREATE INDEX idx_flash_sale_time ON flash_sale(start_time, end_time);
CREATE INDEX idx_store_service_sort ON store_service(sort_order, status);

SELECT '数据库表创建完成！' AS message;
