-- 商贸城会员系统 - 测试数据初始化脚本

USE mall_member;

-- 清空现有数据
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE banner;
TRUNCATE TABLE brand;
TRUNCATE TABLE product_category;
TRUNCATE TABLE product;
TRUNCATE TABLE product_stock;
TRUNCATE TABLE coupon;
TRUNCATE TABLE user;
TRUNCATE TABLE orders;
TRUNCATE TABLE order_item;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 插入轮播广告数据
INSERT INTO banner (id, title, image_url, link_type, link_url, start_time, end_time, sort_order, status, create_time, update_time) VALUES
(1, '双11大促销', 'https://example.com/banner1.jpg', 1, 'https://mall.example.com/sale', '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1, 1, NOW(), NOW()),
(2, '新用户专享', 'https://example.com/banner2.jpg', 1, 'https://mall.example.com/newbie', '2024-01-01 00:00:00', '2024-12-31 23:59:59', 2, 1, NOW(), NOW()),
(3, '品牌特卖', 'https://example.com/banner3.jpg', 2, '/pages/brand/brand', '2024-01-01 00:00:00', '2024-12-31 23:59:59', 3, 1, NOW(), NOW()),
(4, '限时秒杀', 'https://example.com/banner4.jpg', 1, 'https://mall.example.com/seckill', '2024-01-01 00:00:00', '2024-12-31 23:59:59', 4, 0, NOW(), NOW());

-- 2. 插入品牌数据
INSERT INTO brand (id, name, logo_url, description, status, create_time, update_time) VALUES
(1, 'Apple', 'https://example.com/apple-logo.jpg', '苹果官方品牌', 1, NOW(), NOW()),
(2, 'Samsung', 'https://example.com/samsung-logo.jpg', '三星电子', 1, NOW(), NOW()),
(3, 'Nike', 'https://example.com/nike-logo.jpg', '运动品牌', 1, NOW(), NOW()),
(4, 'Adidas', 'https://example.com/adidas-logo.jpg', '运动服装', 1, NOW(), NOW()),
(5, '小米', 'https://example.com/xiaomi-logo.jpg', '科技品牌', 1, NOW(), NOW());

-- 3. 插入商品分类数据
INSERT INTO product_category (id, name, icon_url, parent_id, sort_order, status, create_time, update_time) VALUES
(1, '电子数码', 'https://example.com/electronics.svg', 0, 1, 1, NOW(), NOW()),
(2, '服装鞋帽', 'https://example.com/clothing.svg', 0, 2, 1, NOW(), NOW()),
(3, '运动户外', 'https://example.com/sports.svg', 0, 3, 1, NOW(), NOW()),
(4, '美妆个护', 'https://example.com/beauty.svg', 0, 4, 1, NOW(), NOW()),
(5, '手机通讯', 'https://example.com/phone.svg', 1, 1, 1, NOW(), NOW()),
(6, '电脑办公', 'https://example.com/computer.svg', 1, 2, 1, NOW(), NOW()),
(7, '男装', 'https://example.com/menswear.svg', 2, 1, 1, NOW(), NOW()),
(8, '女装', 'https://example.com/womenswear.svg', 2, 2, 1, NOW(), NOW()),
(9, '运动鞋', 'https://example.com/sneakers.svg', 3, 1, 1, NOW(), NOW()),
(10, '健身器材', 'https://example.com/fitness.svg', 3, 2, 1, NOW(), NOW());

-- 4. 插入商品数据
INSERT INTO product (id, name, description, category_id, brand_id, price, original_price, main_image, images, status, sort_order, sales_count, stock_quantity, create_time, update_time) VALUES
(1, 'iPhone 15 Pro', '苹果最新旗舰手机', 5, 1, 7999.00, 8999.00, 'https://example.com/iphone15.jpg', '["https://example.com/iphone15-1.jpg","https://example.com/iphone15-2.jpg"]', 1, 1, 1250, 50, NOW(), NOW()),
(2, 'MacBook Pro 14', '专业级笔记本电脑', 6, 1, 14999.00, 16999.00, 'https://example.com/macbook.jpg', '["https://example.com/macbook-1.jpg","https://example.com/macbook-2.jpg"]', 1, 2, 680, 30, NOW(), NOW()),
(3, 'Galaxy S24', '三星旗舰手机', 5, 2, 5999.00, 6999.00, 'https://example.com/galaxy.jpg', '["https://example.com/galaxy-1.jpg","https://example.com/galaxy-2.jpg"]', 1, 3, 890, 80, NOW(), NOW()),
(4, 'Air Jordan 1', '经典篮球鞋', 9, 3, 1399.00, 1599.00, 'https://example.com/jordan1.jpg', '["https://example.com/jordan1-1.jpg","https://example.com/jordan1-2.jpg"]', 1, 4, 2300, 120, NOW(), NOW()),
(5, 'Ultraboost 22', '跑步运动鞋', 9, 4, 1299.00, 1499.00, 'https://example.com/ultraboost.jpg', '["https://example.com/ultraboost-1.jpg","https://example.com/ultraboost-2.jpg"]', 1, 5, 1800, 200, NOW(), NOW()),
(6, '小米14', '性价比旗舰', 5, 5, 3999.00, 4299.00, 'https://example.com/xiaomi14.jpg', '["https://example.com/xiaomi14-1.jpg","https://example.com/xiaomi14-2.jpg"]', 1, 6, 3200, 150, NOW(), NOW()),
(7, 'iPad Pro', '专业平板电脑', 6, 1, 6799.00, 7299.00, 'https://example.com/ipad.jpg', '["https://example.com/ipad-1.jpg","https://example.com/ipad-2.jpg"]', 1, 7, 920, 60, NOW(), NOW()),
(8, 'Nike Dunk Low', '潮流板鞋', 9, 3, 899.00, 999.00, 'https://example.com/dunk.jpg', '["https://example.com/dunk-1.jpg","https://example.com/dunk-2.jpg"]', 1, 8, 1560, 300, NOW(), NOW());

-- 5. 插入商品库存数据
INSERT INTO product_stock (id, product_id, stock_quantity, reserved_quantity, sold_quantity, warning_threshold, create_time, update_time) VALUES
(1, 1, 50, 0, 1250, 10, NOW(), NOW()),
(2, 2, 30, 0, 680, 5, NOW(), NOW()),
(3, 3, 80, 0, 890, 15, NOW(), NOW()),
(4, 4, 120, 0, 2300, 20, NOW(), NOW()),
(5, 5, 200, 0, 1800, 30, NOW(), NOW()),
(6, 6, 150, 0, 3200, 25, NOW(), NOW()),
(7, 7, 60, 0, 920, 10, NOW(), NOW()),
(8, 8, 300, 0, 1560, 50, NOW(), NOW());

-- 6. 插入用户数据
INSERT INTO user (id, openid, nickname, avatar, phone, gender, birthday, registration_time, last_login_time, points, level, status, create_time, update_time) VALUES
(1, 'wx_test_001', '张三', 'https://example.com/avatar1.jpg', '13800138001', 1, '1990-05-15', NOW(), NOW(), 1520, 2, 1, NOW(), NOW()),
(2, 'wx_test_002', '李四', 'https://example.com/avatar2.jpg', '13800138002', 0, '1985-03-20', NOW(), NOW(), 2850, 3, 1, NOW(), NOW()),
(3, 'wx_test_003', '王五', 'https://example.com/avatar3.jpg', '13800138003', 1, '1992-08-10', NOW(), NOW(), 680, 1, 1, NOW(), NOW()),
(4, 'wx_test_004', '赵六', 'https://example.com/avatar4.jpg', '13800138004', 0, '1988-12-25', NOW(), NOW(), 3420, 4, 1, NOW(), NOW()),
(5, 'wx_test_005', '钱七', 'https://example.com/avatar5.jpg', '13800138005', 1, '1995-07-08', NOW(), NOW(), 950, 1, 1, NOW(), NOW());

-- 7. 插入优惠券数据
INSERT INTO coupon (id, title, description, coupon_type, discount_amount, discount_percentage, minimum_amount, total_quantity, used_quantity, start_time, end_time, is_newbie, status, create_time, update_time) VALUES
(1, '新人专享券', '新用户注册专享优惠券', 1, 20.00, NULL, 100.00, 1000, 230, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1, 1, NOW(), NOW()),
(2, '满减券50-10', '满50减10元优惠券', 1, 10.00, NULL, 50.00, 5000, 1250, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0, 1, NOW(), NOW()),
(3, '9折优惠券', '全场商品9折优惠', 2, NULL, 10.00, 200.00, 2000, 680, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0, 1, NOW(), NOW()),
(4, '满减券200-50', '满200减50元优惠券', 1, 50.00, NULL, 200.00, 3000, 890, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0, 1, NOW(), NOW()),
(5, '限时秒杀券', '限时抢购专用券', 1, 100.00, NULL, 500.00, 500, 320, '2024-01-01 00:00:00', '2024-06-30 23:59:59', 0, 1, NOW(), NOW());

-- 8. 插入订单数据
INSERT INTO orders (id, order_no, user_id, total_amount, discount_amount, final_amount, payment_method, payment_status, order_status, shipping_address, shipping_name, shipping_phone, remark, create_time, update_time) VALUES
(1, 'ORD202401001', 1, 7999.00, 20.00, 7979.00, 1, 1, 2, '北京市朝阳区xxx街道xxx号', '张三', '13800138001', '请尽快发货', NOW(), NOW()),
(2, 'ORD202401002', 2, 1399.00, 10.00, 1389.00, 2, 1, 3, '上海市浦东新区xxx路xxx号', '李四', '13800138002', '', NOW(), NOW()),
(3, 'ORD202401003', 3, 5999.00, 0.00, 5999.00, 1, 1, 1, '广州市天河区xxx大道xxx号', '王五', '13800138003', '', NOW(), NOW()),
(4, 'ORD202401004', 4, 2698.00, 50.00, 2648.00, 3, 1, 4, '深圳市南山区xxx街xxx号', '赵六', '13800138004', '送货上门', NOW(), NOW()),
(5, 'ORD202401005', 1, 899.00, 0.00, 899.00, 1, 0, 1, '北京市朝阳区xxx街道xxx号', '张三', '13800138001', '', NOW(), NOW());

-- 9. 插入订单项数据
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, quantity, price, total_price, create_time, update_time) VALUES
(1, 1, 1, 'iPhone 15 Pro', 'https://example.com/iphone15.jpg', 1, 7999.00, 7999.00, NOW(), NOW()),
(2, 2, 4, 'Air Jordan 1', 'https://example.com/jordan1.jpg', 1, 1399.00, 1399.00, NOW(), NOW()),
(3, 3, 3, 'Galaxy S24', 'https://example.com/galaxy.jpg', 1, 5999.00, 5999.00, NOW(), NOW()),
(4, 4, 5, 'Ultraboost 22', 'https://example.com/ultraboost.jpg', 1, 1299.00, 1299.00, NOW(), NOW()),
(5, 4, 4, 'Air Jordan 1', 'https://example.com/jordan1.jpg', 1, 1399.00, 1399.00, NOW(), NOW()),
(6, 5, 8, 'Nike Dunk Low', 'https://example.com/dunk.jpg', 1, 899.00, 899.00, NOW(), NOW());

-- 验证数据插入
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
    '商品' as table_name, COUNT(*) as record_count FROM product
UNION ALL
SELECT 
    '商品库存' as table_name, COUNT(*) as record_count FROM product_stock
UNION ALL
SELECT 
    '用户' as table_name, COUNT(*) as record_count FROM user
UNION ALL
SELECT 
    '优惠券' as table_name, COUNT(*) as record_count FROM coupon
UNION ALL
SELECT 
    '订单' as table_name, COUNT(*) as record_count FROM orders
UNION ALL
SELECT 
    '订单项' as table_name, COUNT(*) as record_count FROM order_item;
