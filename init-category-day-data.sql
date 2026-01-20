-- ================================================
-- 品类日功能 - 数据库表和测试数据
-- ================================================

-- 1. 创建品类日活动表
DROP TABLE IF EXISTS `category_day`;
CREATE TABLE `category_day` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_name` VARCHAR(100) NOT NULL COMMENT '活动名称',
  `category_id` BIGINT(20) NOT NULL COMMENT '品类ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '品类名称',
  `banner_image` VARCHAR(500) DEFAULT NULL COMMENT '活动banner图片',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '活动描述',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-已结束，1-进行中，2-未开始',
  `sort_order` INT(11) DEFAULT 0 COMMENT '排序权重',
  `view_count` INT(11) DEFAULT 0 COMMENT '浏览次数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品类日活动表';

-- 2. 创建品类日商品关联表
DROP TABLE IF EXISTS `category_day_product`;
CREATE TABLE `category_day_product` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_day_id` BIGINT(20) NOT NULL COMMENT '品类日活动ID',
  `product_id` BIGINT(20) NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
  `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
  `promotion_price` DECIMAL(10,2) NOT NULL COMMENT '活动价',
  `stock` INT(11) DEFAULT 0 COMMENT '活动库存',
  `sold_count` INT(11) DEFAULT 0 COMMENT '已售数量',
  `sort_order` INT(11) DEFAULT 0 COMMENT '排序权重',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_day_id` (`category_day_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品类日活动商品表';

-- ================================================
-- 插入测试数据
-- ================================================

-- 1. 插入品类日活动数据
INSERT INTO `category_day` (`activity_name`, `category_id`, `category_name`, `banner_image`, `description`, `start_time`, `end_time`, `status`, `sort_order`, `view_count`) VALUES
('美妆日-护肤专场', 61, '美妆护肤', '/uploads/category-day/beauty-banner.jpg', '大牌美妆5折起，限时抢购！', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 6 DAY), 1, 1, 1580),
('运动日-跑步专场', 84, '运动户外', '/uploads/category-day/sports-banner.jpg', '运动装备满减，健康生活从这里开始', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY), 1, 2, 980),
('女装日-秋冬新品', 65, '女装', '/uploads/category-day/women-banner.jpg', '秋冬新品上市，时尚穿搭推荐', NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, 3, 1320),
('家居日-生活好物', 72, '家居日用', '/uploads/category-day/home-banner.jpg', '品质家居，温馨生活每一天', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 0, 4, 650),
('食品日-零食狂欢', 78, '食品生鲜', '/uploads/category-day/food-banner.jpg', '囤货好时机，零食满199减50', DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 9 DAY), 2, 5, 0),
('数码日-3C专场', 90, '数码家电', '/uploads/category-day/digital-banner.jpg', '数码好物推荐，科技改变生活', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY), 1, 6, 2150),
('母婴日-呵护成长', 95, '母婴儿童', '/uploads/category-day/baby-banner.jpg', '宝宝用品全场8折，品质之选', NOW(), DATE_ADD(NOW(), INTERVAL 6 DAY), 1, 7, 580);

-- 2. 插入品类日商品数据

-- 美妆日商品（活动ID: 1）
INSERT INTO `category_day_product` (`category_day_id`, `product_id`, `product_name`, `product_image`, `original_price`, `promotion_price`, `stock`, `sold_count`, `sort_order`, `status`) VALUES
(1, 1, 'SK-II神仙水230ml', '/uploads/products/skii-essence.jpg', 1690.00, 1299.00, 200, 156, 1, 1),
(1, 2, '雅诗兰黛小棕瓶精华50ml', '/uploads/products/estee-serum.jpg', 890.00, 699.00, 150, 128, 2, 1),
(1, 3, '兰蔻粉水400ml', '/uploads/products/lancome-toner.jpg', 520.00, 399.00, 300, 245, 3, 1),
(1, 4, '海蓝之谜面霜60ml', '/uploads/products/lamer-cream.jpg', 2980.00, 2499.00, 80, 45, 4, 1),
(1, 5, '资生堂红腰子精华', '/uploads/products/shiseido-essence.jpg', 680.00, 499.00, 180, 167, 5, 1),
(1, 6, '倩碧黄油125ml', '/uploads/products/clinique-lotion.jpg', 365.00, 289.00, 250, 198, 6, 1);

-- 运动日商品（活动ID: 2）
INSERT INTO `category_day_product` (`category_day_id`, `product_id`, `product_name`, `product_image`, `original_price`, `promotion_price`, `stock`, `sold_count`, `sort_order`, `status`) VALUES
(2, 10, '耐克Air Max气垫跑鞋', '/uploads/products/nike-shoes.jpg', 899.00, 699.00, 150, 89, 1, 1),
(2, 11, '阿迪达斯运动外套', '/uploads/products/adidas-jacket.jpg', 599.00, 399.00, 200, 134, 2, 1),
(2, 12, 'Under Armour压缩衣', '/uploads/products/ua-shirt.jpg', 399.00, 279.00, 180, 98, 3, 1),
(2, 13, '李宁运动裤男款', '/uploads/products/lining-pants.jpg', 299.00, 199.00, 250, 167, 4, 1),
(2, 14, 'PUMA运动背包', '/uploads/products/puma-bag.jpg', 299.00, 199.00, 160, 112, 5, 1);

-- 女装日商品（活动ID: 3）
INSERT INTO `category_day_product` (`category_day_id`, `product_id`, `product_name`, `product_image`, `original_price`, `promotion_price`, `stock`, `sold_count`, `sort_order`, `status`) VALUES
(3, 20, 'ONLY毛衣女秋冬款', '/uploads/products/only-sweater.jpg', 459.00, 299.00, 180, 95, 1, 1),
(3, 21, 'VERO MODA连衣裙', '/uploads/products/vero-dress.jpg', 699.00, 499.00, 120, 78, 2, 1),
(3, 22, '优衣库羽绒服女', '/uploads/products/uniqlo-down.jpg', 799.00, 599.00, 200, 143, 3, 1),
(3, 23, 'ZARA风衣外套', '/uploads/products/zara-coat.jpg', 899.00, 699.00, 100, 67, 4, 1),
(3, 24, 'H&M针织开衫', '/uploads/products/hm-cardigan.jpg', 299.00, 199.00, 250, 189, 5, 1);

-- 数码日商品（活动ID: 6）
INSERT INTO `category_day_product` (`category_day_id`, `product_id`, `product_name`, `product_image`, `original_price`, `promotion_price`, `stock`, `sold_count`, `sort_order`, `status`) VALUES
(6, 30, '小米13 Pro 5G手机', '/uploads/products/xiaomi-phone.jpg', 4999.00, 4499.00, 100, 67, 1, 1),
(6, 31, 'AirPods Pro 2代', '/uploads/products/airpods.jpg', 1899.00, 1699.00, 150, 112, 2, 1),
(6, 32, '华为MateBook笔记本', '/uploads/products/huawei-laptop.jpg', 5999.00, 5499.00, 80, 45, 3, 1),
(6, 33, '罗技无线鼠标', '/uploads/products/logitech-mouse.jpg', 199.00, 149.00, 300, 234, 4, 1),
(6, 34, '小米充电宝20000mAh', '/uploads/products/xiaomi-powerbank.jpg', 149.00, 99.00, 500, 378, 5, 1);

-- 母婴日商品（活动ID: 7）
INSERT INTO `category_day_product` (`category_day_id`, `product_id`, `product_name`, `product_image`, `original_price`, `promotion_price`, `stock`, `sold_count`, `sort_order`, `status`) VALUES
(7, 40, '好奇纸尿裤XL码', '/uploads/products/huggies-diaper.jpg', 199.00, 159.00, 300, 89, 1, 1),
(7, 41, '贝亲奶瓶套装', '/uploads/products/pigeon-bottle.jpg', 299.00, 239.00, 150, 67, 2, 1),
(7, 42, '飞鹤奶粉3段800g', '/uploads/products/feihe-milk.jpg', 358.00, 299.00, 200, 123, 3, 1),
(7, 43, '巴拉巴拉儿童外套', '/uploads/products/balabala-jacket.jpg', 299.00, 199.00, 180, 98, 4, 1),
(7, 44, '费雪玩具早教套装', '/uploads/products/fisher-toy.jpg', 399.00, 299.00, 120, 67, 5, 1);

-- ================================================
-- 数据统计
-- ================================================

SELECT 
    '品类日活动统计' AS '统计类型',
    COUNT(*) AS '总数',
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '进行中',
    SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) AS '已结束',
    SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) AS '未开始'
FROM category_day;

SELECT 
    '品类日商品统计' AS '统计类型',
    COUNT(*) AS '总商品数',
    SUM(sold_count) AS '总销量',
    SUM(stock) AS '总库存'
FROM category_day_product;

-- 查看进行中的品类日活动
SELECT 
    id,
    activity_name AS '活动名称',
    category_name AS '品类',
    DATE_FORMAT(start_time, '%Y-%m-%d') AS '开始日期',
    DATE_FORMAT(end_time, '%Y-%m-%d') AS '结束日期',
    view_count AS '浏览量',
    status AS '状态'
FROM category_day
WHERE status = 1
ORDER BY sort_order;

-- 查看热门品类日商品
SELECT 
    cd.activity_name AS '活动名称',
    cdp.product_name AS '商品名称',
    cdp.original_price AS '原价',
    cdp.promotion_price AS '活动价',
    cdp.sold_count AS '销量',
    cdp.stock AS '库存'
FROM category_day_product cdp
JOIN category_day cd ON cdp.category_day_id = cd.id
WHERE cd.status = 1
ORDER BY cdp.sold_count DESC
LIMIT 10;

-- 完成
SELECT '✅ 品类日功能数据初始化完成！' AS '状态';
