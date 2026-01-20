-- ========================================
-- 喵街好价管理 - 数据库初始化脚本
-- ========================================
-- 用途：创建喵街好价商品表并插入测试数据
-- 执行方式：mysql -uroot -p123456 mall_member < init-good-price-data.sql

USE mall_member;

-- ========================================
-- 1. 创建喵街好价商品表
-- ========================================

DROP TABLE IF EXISTS `good_price`;

CREATE TABLE `good_price` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `product_image` VARCHAR(255) DEFAULT '' COMMENT '商品图片URL',
  
  -- 价格信息
  `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
  `current_price` DECIMAL(10,2) NOT NULL COMMENT '现价',
  `discount_rate` DECIMAL(3,2) COMMENT '折扣率（如0.5表示5折）',
  
  -- 促销类型
  `promotion_type` VARCHAR(20) DEFAULT 'normal' COMMENT '促销类型：normal-普通特价, flash-秒杀, group-拼团, discount-折扣',
  `promotion_label` VARCHAR(50) DEFAULT '' COMMENT '促销标签（如：限时特惠、新品上市）',
  
  -- 库存信息
  `stock` INT DEFAULT 0 COMMENT '库存数量',
  `total_sold` INT DEFAULT 0 COMMENT '已售数量',
  
  -- 展示设置
  `sort_order` INT DEFAULT 0 COMMENT '排序（数字越小越靠前）',
  `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐 0-否 1-是',
  `is_hot` TINYINT DEFAULT 0 COMMENT '是否热卖 0-否 1-是',
  `is_new` TINYINT DEFAULT 0 COMMENT '是否新品 0-否 1-是',
  
  -- 活动时间
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  
  -- 状态
  `status` TINYINT DEFAULT 1 COMMENT '状态 0-下架 1-上架',
  
  -- 关联信息（可选）
  `related_id` BIGINT COMMENT '关联活动ID（如拼团ID、秒杀ID等）',
  `related_type` VARCHAR(20) COMMENT '关联类型（group_buying, flash_sale等）',
  
  -- 系统字段
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '是否删除 0-否 1-是',
  
  PRIMARY KEY (`id`),
  INDEX `idx_product_id` (`product_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_sort_order` (`sort_order`),
  INDEX `idx_start_time` (`start_time`),
  INDEX `idx_end_time` (`end_time`),
  INDEX `idx_promotion_type` (`promotion_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='喵街好价商品表';

-- ========================================
-- 2. 插入测试数据
-- ========================================

INSERT INTO `good_price` 
(`product_id`, `product_name`, `product_image`, `original_price`, `current_price`, `discount_rate`, 
`promotion_type`, `promotion_label`, `stock`, `total_sold`, `sort_order`, 
`is_recommend`, `is_hot`, `is_new`, `start_time`, `end_time`, `status`, `related_id`, `related_type`) 
VALUES
-- 拼团商品
(1, '高端护肤套装3件套', 'https://picsum.photos/400/400?random=1', 599.00, 299.00, 0.50, 
'group', '限时拼团', 500, 1234, 1, 
1, 1, 0, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, 1, 'group_buying'),

(2, '时尚运动鞋 透气舒适', 'https://picsum.photos/400/400?random=2', 399.00, 199.00, 0.50, 
'group', '3人成团', 300, 856, 2, 
1, 1, 0, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, 2, 'group_buying'),

-- 秒杀商品
(3, '无线蓝牙耳机 降噪版', 'https://picsum.photos/400/400?random=3', 299.00, 99.00, 0.33, 
'flash', '今日秒杀', 200, 567, 3, 
1, 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

(4, '智能手环 运动版', 'https://picsum.photos/400/400?random=4', 199.00, 89.00, 0.45, 
'flash', '限量秒杀', 150, 423, 4, 
1, 1, 0, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

-- 普通特价
(5, '进口零食大礼包', 'https://picsum.photos/400/400?random=5', 168.00, 88.00, 0.52, 
'normal', '限时特惠', 400, 789, 5, 
1, 1, 0, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

(6, '经典名著套装10册', 'https://picsum.photos/400/400?random=6', 299.00, 159.00, 0.53, 
'normal', '新品上市', 300, 234, 6, 
1, 0, 1, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

-- 折扣商品
(7, '口红套装礼盒', 'https://picsum.photos/400/400?random=7', 280.00, 180.00, 0.64, 
'discount', '限时6.4折', 200, 456, 7, 
0, 1, 0, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

(8, '婴儿纸尿裤组合装', 'https://picsum.photos/400/400?random=8', 198.00, 138.00, 0.70, 
'discount', '母婴特惠', 350, 678, 8, 
0, 1, 0, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

-- 更多商品
(9, '智能扫地机器人', 'https://picsum.photos/400/400?random=9', 1299.00, 899.00, 0.69, 
'normal', '智能家电', 180, 234, 9, 
1, 0, 1, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

(10, '保温杯304不锈钢', 'https://picsum.photos/400/400?random=10', 99.00, 49.00, 0.49, 
'flash', '半价秒杀', 500, 892, 10, 
1, 1, 0, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

(11, '电动牙刷充电式', 'https://picsum.photos/400/400?random=11', 299.00, 159.00, 0.53, 
'normal', '护牙必备', 250, 445, 11, 
0, 0, 1, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL),

(12, '羊毛围巾礼盒装', 'https://picsum.photos/400/400?random=12', 199.00, 99.00, 0.50, 
'discount', '冬季特惠', 300, 567, 12, 
0, 1, 0, NOW(), DATE_ADD(NOW(), INTERVAL 365 DAY), 1, NULL, NULL);

-- ========================================
-- 3. 验证数据
-- ========================================

-- 查看表结构
SELECT '========== 表结构 ==========' AS info;
DESC good_price;

-- 查看数据统计
SELECT '========== 数据统计 ==========' AS info;
SELECT 
    COUNT(*) AS '总商品数',
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '上架商品数',
    SUM(CASE WHEN is_recommend = 1 THEN 1 ELSE 0 END) AS '推荐商品数',
    SUM(CASE WHEN is_hot = 1 THEN 1 ELSE 0 END) AS '热卖商品数',
    SUM(CASE WHEN is_new = 1 THEN 1 ELSE 0 END) AS '新品商品数'
FROM good_price;

-- 按促销类型统计
SELECT '========== 促销类型统计 ==========' AS info;
SELECT 
    promotion_type AS '促销类型',
    COUNT(*) AS '商品数量',
    AVG(discount_rate) AS '平均折扣',
    SUM(total_sold) AS '总销量'
FROM good_price
GROUP BY promotion_type
ORDER BY COUNT(*) DESC;

-- 查看所有商品列表
SELECT '========== 商品列表 ==========' AS info;
SELECT 
    id AS 'ID',
    product_name AS '商品名称',
    promotion_type AS '类型',
    original_price AS '原价',
    current_price AS '现价',
    CONCAT(discount_rate * 10, '折') AS '折扣',
    stock AS '库存',
    total_sold AS '已售',
    CASE 
        WHEN is_recommend = 1 THEN '推荐' 
        ELSE '' 
    END AS '标签1',
    CASE 
        WHEN is_hot = 1 THEN '热卖' 
        ELSE '' 
    END AS '标签2',
    CASE 
        WHEN is_new = 1 THEN '新品' 
        ELSE '' 
    END AS '标签3',
    CASE 
        WHEN status = 1 THEN '上架' 
        ELSE '下架' 
    END AS '状态'
FROM good_price
ORDER BY sort_order;

-- ========================================
-- 完成提示
-- ========================================
SELECT '✅ 喵街好价数据初始化完成！' AS status, 
       '已创建表并插入12条测试数据' AS message;
