-- ============================================
-- 增强现有表结构 - 支持银泰365功能
-- ============================================

USE mall_member;

-- ============================================
-- 1. 增强coupon表 - 添加银泰365所需字段
-- ============================================

-- 检查并添加品牌Logo字段
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS brand_logo VARCHAR(500) COMMENT '品牌Logo' AFTER min_amount;

-- 检查并添加封面图片字段
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS cover_image VARCHAR(500) COMMENT '封面图片' AFTER brand_logo;

-- 检查并添加详细描述字段
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS description VARCHAR(500) COMMENT '详细描述' AFTER cover_image;

-- 检查并添加适用分类字段
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS applicable_category VARCHAR(500) COMMENT '适用分类' AFTER description;

-- 检查并添加适用商品字段
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS applicable_products TEXT COMMENT '适用商品' AFTER applicable_category;

-- 检查并添加优先级字段
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS priority INT DEFAULT 0 COMMENT '优先级' AFTER applicable_products;

-- 检查并添加排序字段
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS sort_order INT DEFAULT 0 COMMENT '排序' AFTER priority;

-- 检查并添加有效天数字段
ALTER TABLE coupon ADD COLUMN IF NOT EXISTS valid_days INT DEFAULT 30 COMMENT '有效天数' AFTER sort_order;

-- ============================================
-- 2. 增强group_buying表 - 添加展示所需字段
-- ============================================

-- 检查并添加活动名称
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS activity_name VARCHAR(200) COMMENT '活动名称' AFTER id;

-- 检查并添加商品名称
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS product_name VARCHAR(200) COMMENT '商品名称' AFTER product_id;

-- 检查并添加商品图片
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS product_image VARCHAR(500) COMMENT '商品图片' AFTER product_name;

-- 检查并添加原价
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS original_price DECIMAL(10,2) COMMENT '原价' AFTER product_image;

-- 检查并添加总销量
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS total_sold INT DEFAULT 0 COMMENT '总销量' AFTER success_count;

-- 检查并添加库存
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS stock INT DEFAULT 0 COMMENT '库存' AFTER total_sold;

-- 检查并添加拼团时限
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS group_time_limit INT DEFAULT 24 COMMENT '拼团时限（小时）' AFTER stock;

-- 检查并添加活动描述
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS description TEXT COMMENT '活动描述' AFTER group_time_limit;

-- 检查并添加活动规则
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS rules TEXT COMMENT '活动规则' AFTER description;

-- 检查并添加排序字段
ALTER TABLE group_buying ADD COLUMN IF NOT EXISTS sort_order INT DEFAULT 0 COMMENT '排序' AFTER rules;

-- ============================================
-- 3. 创建member_service表（会员服务）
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
-- 4. 更新现有coupon数据 - 添加展示信息
-- ============================================

-- 为现有优惠券添加品牌Logo和描述
UPDATE coupon SET 
    brand_logo = 'https://via.placeholder.com/100x100/667eea/ffffff?text=银泰',
    description = CONCAT(coupon_name, ' - 先到先得'),
    sort_order = id,
    valid_days = 30
WHERE brand_logo IS NULL;

-- ============================================
-- 5. 更新现有group_buying数据 - 添加展示信息
-- ============================================

-- 为现有拼团活动添加必要信息
UPDATE group_buying SET 
    activity_name = CONCAT('拼团活动', id),
    product_name = CONCAT('商品', product_id),
    product_image = 'https://via.placeholder.com/300x300/667eea/ffffff?text=商品',
    original_price = group_price * 2,
    total_sold = success_count * min_people,
    stock = 1000,
    group_time_limit = 24,
    sort_order = id
WHERE activity_name IS NULL;

-- ============================================
-- 6. 插入会员服务测试数据
-- ============================================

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

-- ============================================
-- 7. 插入额外的优惠券测试数据
-- ============================================

INSERT INTO `coupon` (
    `coupon_name`, `coupon_type`, `amount`, `discount`, `min_amount`, 
    `brand_logo`, `description`, `total_count`, `per_limit`, `start_time`, 
    `end_time`, `status`, `sort_order`, `valid_days`
) VALUES
('天天领红包', 1, 1.00, NULL, 0, 
 'https://via.placeholder.com/100x100/ff4d4f/ffffff?text=红包', 
 '每日限量领取，先到先得', 10000, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 1, 1),
 
('男装棉服专柜100元券', 1, 100.00, NULL, 800, 
 'https://via.placeholder.com/100x100/667eea/ffffff?text=银泰', 
 '满800可用', 500, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 2, 30),
 
('【数码家电】50元券', 1, 50.00, NULL, 500, 
 'https://via.placeholder.com/100x100/43e97b/ffffff?text=银泰', 
 '满500可用', 1000, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 3, 30),
 
('美妆护肤满200减30', 1, 30.00, NULL, 200, 
 'https://via.placeholder.com/100x100/fa709a/ffffff?text=美妆', 
 '满200可用', 2000, 2, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), 1, 4, 15),
 
('运动户外8折券', 2, NULL, 0.80, 100, 
 'https://via.placeholder.com/100x100/4facfe/ffffff?text=运动', 
 '满100可用', 800, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, 5, 7);

-- ============================================
-- 8. 插入额外的拼团活动测试数据
-- ============================================

INSERT INTO `group_buying` (
    `activity_name`, `product_id`, `product_name`, `product_image`, 
    `original_price`, `group_price`, `min_people`, `current_people`, 
    `success_count`, `total_sold`, `stock`, `group_time_limit`, 
    `start_time`, `end_time`, `status`, `sort_order`
) VALUES
('【双面德绒】EXING男士半高领毛衣', 101, 'EXING男士半高领毛衣', 
 'https://via.placeholder.com/300x300/667eea/ffffff?text=毛衣', 
 499.00, 49.80, 2, 213, 213, 253, 500, 24, 
 NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 1),
 
('【怡合珍选】十支装成人双重防护口罩', 102, '十支装成人双重防护口罩', 
 'https://via.placeholder.com/300x300/43e97b/ffffff?text=口罩', 
 18.90, 9.90, 3, 88, 88, 99, 1000, 24, 
 NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 2),
 
('蔡洁娜柔润保湿露150g', 103, '蔡洁娜柔润保湿露', 
 'https://via.placeholder.com/300x300/fa709a/ffffff?text=保湿露', 
 168.00, 79.00, 2, 27, 27, 47, 300, 24, 
 NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 3),
 
('【男女款秋冬款软糯半高领双重防护针织衫】', 104, '秋冬软糯针织衫', 
 'https://via.placeholder.com/300x300/4facfe/ffffff?text=针织衫', 
 299.00, 99.90, 2, 34, 34, 46, 200, 24, 
 NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 4);

-- ============================================
-- 验证结果
-- ============================================

SELECT '=== coupon表结构（增强后）===' as info;
SHOW COLUMNS FROM coupon WHERE Field IN ('brand_logo', 'description', 'sort_order');

SELECT '=== group_buying表结构（增强后）===' as info;
SHOW COLUMNS FROM group_buying WHERE Field IN ('product_name', 'original_price', 'sort_order');

SELECT '=== member_service表 ===' as info;
SELECT COUNT(*) as service_count FROM member_service;

SELECT '=== 数据统计 ===' as info;
SELECT 
    (SELECT COUNT(*) FROM coupon WHERE status = 1) as '启用优惠券',
    (SELECT COUNT(*) FROM group_buying WHERE status = 1) as '进行中拼团',
    (SELECT COUNT(*) FROM member_service WHERE status = 1) as '可用服务';

SELECT '✅ 表结构增强完成！' as result;
