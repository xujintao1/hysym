-- 商贸城会员系统 - 符合实际表结构的数据插入脚本

USE mall_member;

-- 清空现有数据
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE banner;
TRUNCATE TABLE brand;
TRUNCATE TABLE product_category;
TRUNCATE TABLE product;
TRUNCATE TABLE coupon;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 轮播广告数据（符合实际表结构）
INSERT INTO banner (id, title, image_url, link_url, link_type, sort_order, status, start_time, end_time) VALUES
(1, '双11大促销', 'https://picsum.photos/750/300?random=1', 'https://mall.example.com/sale', 1, 1, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
(2, '新用户专享', 'https://picsum.photos/750/300?random=2', 'https://mall.example.com/newbie', 1, 2, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
(3, '品牌特卖', 'https://picsum.photos/750/300?random=3', '/pages/brand/brand', 2, 3, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
(4, '限时秒杀', 'https://picsum.photos/750/300?random=4', 'https://mall.example.com/seckill', 1, 4, 0, '2024-01-01 00:00:00', '2024-12-31 23:59:59');

-- 2. 品牌数据（使用正确的字段名）
INSERT INTO brand (id, brand_name, brand_logo, brand_desc, brand_tag, sort_order, status) VALUES
(1, 'Apple', 'https://picsum.photos/200/200?random=10', '苹果官方品牌', '科技', 1, 1),
(2, 'Samsung', 'https://picsum.photos/200/200?random=11', '三星电子', '电子', 2, 1),
(3, 'Nike', 'https://picsum.photos/200/200?random=12', '运动品牌', '运动', 3, 1),
(4, 'Adidas', 'https://picsum.photos/200/200?random=13', '运动服装', '服装', 4, 1),
(5, '小米', 'https://picsum.photos/200/200?random=14', '科技品牌', '科技', 5, 1);

-- 3. 商品分类数据（使用正确的字段名）
INSERT INTO product_category (id, category_name, parent_id, icon, sort_order, status) VALUES
(1, '电子数码', 0, 'https://picsum.photos/100/100?random=20', 1, 1),
(2, '服装鞋帽', 0, 'https://picsum.photos/100/100?random=21', 2, 1),
(3, '运动户外', 0, 'https://picsum.photos/100/100?random=22', 3, 1),
(4, '美妆个护', 0, 'https://picsum.photos/100/100?random=23', 4, 1),
(5, '手机通讯', 1, 'https://picsum.photos/100/100?random=24', 1, 1),
(6, '电脑办公', 1, 'https://picsum.photos/100/100?random=25', 2, 1),
(7, '男装', 2, 'https://picsum.photos/100/100?random=26', 1, 1),
(8, '女装', 2, 'https://picsum.photos/100/100?random=27', 2, 1),
(9, '运动鞋', 3, 'https://picsum.photos/100/100?random=28', 1, 1),
(10, '健身器材', 3, 'https://picsum.photos/100/100?random=29', 2, 1);

-- 4. 商品数据（使用正确的字段名）
INSERT INTO product (id, product_name, category_id, brand_id, main_image, images, price, original_price, stock, sales_count, description, status, is_recommend, sort_order) VALUES
(1, 'iPhone 15 Pro', 5, 1, 'https://picsum.photos/400/400?random=30', '["https://picsum.photos/400/400?random=31","https://picsum.photos/400/400?random=32"]', 7999.00, 8999.00, 50, 1250, '苹果最新旗舰手机，搭载A17 Pro芯片', 1, 1, 1),
(2, 'MacBook Pro 14', 6, 1, 'https://picsum.photos/400/400?random=33', '["https://picsum.photos/400/400?random=34","https://picsum.photos/400/400?random=35"]', 14999.00, 16999.00, 30, 680, '专业级笔记本电脑，适合开发和设计', 1, 1, 2),
(3, 'Galaxy S24', 5, 2, 'https://picsum.photos/400/400?random=36', '["https://picsum.photos/400/400?random=37","https://picsum.photos/400/400?random=38"]', 5999.00, 6999.00, 80, 890, '三星旗舰手机，拍照功能强大', 1, 1, 3),
(4, 'Air Jordan 1', 9, 3, 'https://picsum.photos/400/400?random=39', '["https://picsum.photos/400/400?random=40","https://picsum.photos/400/400?random=41"]', 1399.00, 1599.00, 120, 2300, '经典篮球鞋，时尚百搭', 1, 1, 4),
(5, 'Ultraboost 22', 9, 4, 'https://picsum.photos/400/400?random=42', '["https://picsum.photos/400/400?random=43","https://picsum.photos/400/400?random=44"]', 1299.00, 1499.00, 200, 1800, '专业跑步鞋，舒适透气', 1, 1, 5),
(6, '小米14', 5, 5, 'https://picsum.photos/400/400?random=45', '["https://picsum.photos/400/400?random=46","https://picsum.photos/400/400?random=47"]', 3999.00, 4299.00, 150, 3200, '性价比旗舰，徕卡影像', 1, 1, 6),
(7, 'iPad Pro', 6, 1, 'https://picsum.photos/400/400?random=48', '["https://picsum.photos/400/400?random=49","https://picsum.photos/400/400?random=50"]', 6799.00, 7299.00, 60, 920, '专业平板电脑，支持Apple Pencil', 1, 1, 7),
(8, 'Nike Dunk Low', 9, 3, 'https://picsum.photos/400/400?random=51', '["https://picsum.photos/400/400?random=52","https://picsum.photos/400/400?random=53"]', 899.00, 999.00, 300, 1560, '潮流板鞋，街头风格', 1, 1, 8);

-- 注意：coupon表需要根据实际结构调整，先查看表结构
-- 验证coupon表字段
DESCRIBE coupon;

-- 验证数据插入结果
SELECT 
    '轮播广告' as table_name, COUNT(*) as record_count FROM banner
UNION ALL
SELECT 
    '品牌' as table_name, COUNT(*) as record_count FROM brand
UNION ALL
SELECT 
    '商品分类' as table_name, COUNT(*) as record_count FROM product_category
UNION ALL
SELECT 
    '商品' as table_name, COUNT(*) as record_count FROM product;

-- 插入会员用户数据
INSERT INTO `member_user` (`username`, `phone`, `email`, `nickname`, `avatar`, `gender`, `birthday`, `level`, `points`, `balance`, `status`, `last_login`, `create_time`, `update_time`) VALUES
('user001', '13800138000', 'zhang@example.com', '张三', '/images/avatar1.jpg', 1, '1990-05-15', 2, 1280, 156.50, 1, '2024-11-14 09:30:00', NOW(), NOW()),
('user002', '13900139000', 'li@example.com', '李四', '/images/avatar2.jpg', 2, '1988-08-22', 3, 2150, 89.20, 1, '2024-11-14 08:45:00', NOW(), NOW()),
('user003', '13700137000', 'wang@example.com', '王五', '/images/avatar3.jpg', 1, '1992-12-03', 1, 580, 200.00, 1, '2024-11-13 20:15:00', NOW(), NOW());

-- 插入用户优惠券关联数据
INSERT INTO `user_coupon` (`user_id`, `coupon_id`, `status`, `used_time`, `create_time`, `update_time`) VALUES
(1, 1, 1, '2024-11-14 10:30:00', '2024-11-10 15:20:00', NOW()),
(1, 2, 0, NULL, '2024-11-12 09:30:00', NOW()),
(2, 3, 0, NULL, '2024-11-13 14:15:00', NOW()),
(3, 1, 0, NULL, '2024-11-14 08:00:00', NOW());

-- 更新商品销量统计
UPDATE `product` SET `sales` = (
    SELECT COALESCE(SUM(oi.quantity), 0) 
    FROM `order_item` oi 
    INNER JOIN `order` o ON oi.order_id = o.id 
    WHERE oi.product_id = product.id 
    AND o.order_status IN (2, 3, 4)
    AND o.deleted = 0 
    AND oi.deleted = 0
);
