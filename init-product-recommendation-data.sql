-- ================================================
-- 商品推荐表（用于首页猜你喜欢等推荐位）
-- ================================================

-- 1. 创建商品推荐表
DROP TABLE IF EXISTS `product_recommendation`;
CREATE TABLE `product_recommendation` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '推荐ID',
  `position` VARCHAR(50) NOT NULL COMMENT '推荐位置(home_guess-首页猜你喜欢, home_hot-首页热销)',
  `product_id` BIGINT(20) NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `product_image` VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
  `price` DECIMAL(10,2) DEFAULT NULL COMMENT '当前价格',
  `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
  `tags` VARCHAR(200) DEFAULT NULL COMMENT '推荐标签(多个用逗号分隔)',
  `location` VARCHAR(200) DEFAULT NULL COMMENT '所在门店/地点',
  `sort_order` INT(11) DEFAULT 0 COMMENT '排序权重(数字越大越靠前)',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态(0-禁用, 1-启用)',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_position_status` (`position`, `status`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品推荐表';

-- ================================================
-- 测试数据
-- ================================================

-- 2. 首页猜你喜欢推荐商品（8个）
INSERT INTO `product_recommendation` 
(`position`, `product_id`, `product_name`, `product_image`, `price`, `original_price`, `tags`, `location`, `sort_order`, `status`) 
VALUES
('home_guess', 1, '迪士尼联名大容量充电宝', 'https://picsum.photos/400/400?random=prod1', 99.00, 129.00, '热销,联名款', '西安钟楼开元商城', 8, 1),
('home_guess', 2, 'FILA斐乐童鞋BOA旋钮闪灯休闲运动鞋潮鞋', 'https://picsum.photos/400/400?random=prod2', 224.00, 640.00, '童装,运动', '杭州下沙银泰百货', 7, 1),
('home_guess', 3, '施华洛世奇Swarovski新款时尚耳环', 'https://picsum.photos/400/400?random=prod3', 359.00, 459.00, '珠宝,新品', '上海南翔银泰城', 6, 1),
('home_guess', 4, '小米手环6 NFC版', 'https://picsum.photos/400/400?random=prod4', 229.00, 249.00, '数码,智能', '深圳华强北银泰in99', 5, 1),
('home_guess', 5, 'SK-II神仙水230ml经典限定版', 'https://picsum.photos/400/400?random=prod5', 1299.00, 1690.00, '护肤,爆款', '北京西单大悦城', 4, 1),
('home_guess', 6, '阿迪达斯经典三叶草运动鞋', 'https://picsum.photos/400/400?random=prod6', 569.00, 899.00, '运动,经典', '成都春熙路银泰', 3, 1),
('home_guess', 7, '戴森吹风机HD08专业护发', 'https://picsum.photos/400/400?random=prod7', 2990.00, 3390.00, '家电,高端', '广州天河城', 2, 1),
('home_guess', 8, 'MAC魅可口红套装礼盒', 'https://picsum.photos/400/400?random=prod8', 399.00, 560.00, '美妆,套装', '南京德基广场', 1, 1);

-- 3. 首页热销推荐（可选，暂时不用）
INSERT INTO `product_recommendation` 
(`position`, `product_id`, `product_name`, `product_image`, `price`, `original_price`, `tags`, `location`, `sort_order`, `status`) 
VALUES
('home_hot', 101, '雅诗兰黛小棕瓶精华50ml', 'https://picsum.photos/400/400?random=hot1', 899.00, 1180.00, '爆款,必买', '上海环球港', 10, 1),
('home_hot', 102, '兰蔻小黑瓶精华肌底液30ml', 'https://picsum.photos/400/400?random=hot2', 799.00, 1050.00, '热销,经典', '北京SKP', 9, 1);

-- ================================================
-- 数据验证查询
-- ================================================

-- 查看首页猜你喜欢的推荐商品
SELECT 
    id,
    product_name AS '商品名称',
    price AS '价格',
    original_price AS '原价',
    tags AS '标签',
    location AS '门店',
    sort_order AS '排序',
    status AS '状态'
FROM product_recommendation
WHERE position = 'home_guess'
ORDER BY sort_order DESC;

-- 统计各位置的推荐数量
SELECT 
    position AS '推荐位置',
    COUNT(*) AS '商品数量',
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用数量'
FROM product_recommendation
GROUP BY position;

SELECT '=== 商品推荐数据初始化完成 ===' AS '';
