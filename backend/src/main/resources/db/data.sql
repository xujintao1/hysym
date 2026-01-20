-- 商贸城会员管理系统初始数据

USE mall_member;

-- 插入管理员数据
INSERT INTO sys_admin (username, password, real_name, phone, email, status) VALUES
('admin', '$2a$10$7JB720yubVSOfvVWind4MeOYz4qZZQqL6jaxzUDEVxG1I4tYkbPGO', '系统管理员', '13800138000', 'admin@mallmember.com', 1);
-- 密码是：123456

-- 插入店铺数据
INSERT INTO shop (shop_name, shop_desc, contact_phone, address, business_hours, status) VALUES
('西安钟楼开元商城', '西安市中心繁华商业区，提供优质购物体验', '029-87654321', '西安市碑林区钟楼开元商城', '10:00-22:00', 1),
('杭州下沙银泰百货', '杭州下沙高教园区银泰百货，时尚购物首选', '0571-87654321', '杭州市江干区下沙银泰城', '10:00-22:00', 1),
('仙桃银泰百货', '仙桃市中心银泰百货，品质生活从这里开始', '0728-87654321', '仙桃市仙桃大道银泰百货', '10:00-21:30', 1),
('杭州西湖银泰百货', '杭州西湖区银泰百货，湖畔购物新体验', '0571-87654322', '杭州市西湖区文三路银泰百货', '10:00-22:00', 1);

-- 插入商品分类数据
INSERT INTO product_category (category_name, parent_id, icon, sort_order, status) VALUES
('电子数码', 0, 'https://picsum.photos/100/100?random=20', 1, 1),
('服装鞋帽', 0, 'https://picsum.photos/100/100?random=21', 2, 1),
('运动户外', 0, 'https://picsum.photos/100/100?random=22', 3, 1),
('美妆个护', 0, 'https://picsum.photos/100/100?random=23', 4, 1),
('手机通讯', 1, 'https://picsum.photos/100/100?random=24', 1, 1),
('电脑办公', 1, 'https://picsum.photos/100/100?random=25', 2, 1),
('男装', 2, 'https://picsum.photos/100/100?random=26', 1, 1),
('女装', 2, 'https://picsum.photos/100/100?random=27', 2, 1),
('运动鞋', 3, 'https://picsum.photos/100/100?random=28', 1, 1),
('健身器材', 3, 'https://picsum.photos/100/100?random=29', 2, 1);

-- 插入品牌数据
INSERT INTO brand (brand_name, brand_logo, brand_desc, brand_tag, sort_order, status) VALUES
('Apple', 'https://picsum.photos/200/200?random=10', '苹果官方品牌', '科技', 1, 1),
('Samsung', 'https://picsum.photos/200/200?random=11', '三星电子', '电子', 2, 1),
('Nike', 'https://picsum.photos/200/200?random=12', '运动品牌', '运动', 3, 1),
('Adidas', 'https://picsum.photos/200/200?random=13', '运动服装', '服装', 4, 1),
('小米', 'https://picsum.photos/200/200?random=14', '科技品牌', '科技', 5, 1);

-- 插入商品数据
INSERT INTO product (product_name, category_id, brand_id, main_image, images, price, original_price, stock, sales_count, description, status, is_recommend, sort_order) VALUES
('iPhone 15 Pro', 5, 1, 'https://picsum.photos/400/400?random=30', '["https://picsum.photos/400/400?random=31","https://picsum.photos/400/400?random=32"]', 7999.00, 8999.00, 50, 1250, '苹果最新旗舰手机，搭载A17 Pro芯片', 1, 1, 1),
('MacBook Pro 14', 6, 1, 'https://picsum.photos/400/400?random=33', '["https://picsum.photos/400/400?random=34","https://picsum.photos/400/400?random=35"]', 14999.00, 16999.00, 30, 680, '专业级笔记本电脑，适合开发和设计', 1, 1, 2),
('Galaxy S24', 5, 2, 'https://picsum.photos/400/400?random=36', '["https://picsum.photos/400/400?random=37","https://picsum.photos/400/400?random=38"]', 5999.00, 6999.00, 80, 890, '三星旗舰手机，拍照功能强大', 1, 1, 3),
('Air Jordan 1', 9, 3, 'https://picsum.photos/400/400?random=39', '["https://picsum.photos/400/400?random=40","https://picsum.photos/400/400?random=41"]', 1399.00, 1599.00, 120, 2300, '经典篮球鞋，时尚百搭', 1, 1, 4),
('Ultraboost 22', 9, 4, 'https://picsum.photos/400/400?random=42', '["https://picsum.photos/400/400?random=43","https://picsum.photos/400/400?random=44"]', 1299.00, 1499.00, 200, 1800, '专业跑步鞋，舒适透气', 1, 1, 5),
('小米14', 5, 5, 'https://picsum.photos/400/400?random=45', '["https://picsum.photos/400/400?random=46","https://picsum.photos/400/400?random=47"]', 3999.00, 4299.00, 150, 3200, '性价比旗舰，徕卡影像', 1, 1, 6),
('iPad Pro', 6, 1, 'https://picsum.photos/400/400?random=48', '["https://picsum.photos/400/400?random=49","https://picsum.photos/400/400?random=50"]', 6799.00, 7299.00, 60, 920, '专业平板电脑，支持Apple Pencil', 1, 1, 7),
('Nike Dunk Low', 9, 3, 'https://picsum.photos/400/400?random=51', '["https://picsum.photos/400/400?random=52","https://picsum.photos/400/400?random=53"]', 899.00, 999.00, 300, 1560, '潮流板鞋，街头风格', 1, 1, 8);

-- 插入会员用户数据（示例数据）
INSERT INTO member_user (openid, nickname, avatar_url, gender, phone, member_level, points, balance, total_consumption, status) VALUES
('wx_openid_001', '张三', 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', 1, '13800138001', 2, 1500, 299.50, 2580.00, 1),
('wx_openid_002', '李四', 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', 2, '13800138002', 1, 500, 150.00, 850.00, 1),
('wx_openid_003', '王五', 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', 1, '13800138003', 3, 3200, 1200.00, 8500.00, 1),
('wx_openid_004', '赵六', 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', 2, '13800138004', 1, 200, 50.00, 320.00, 1);

-- 插入优惠券数据
INSERT INTO coupon (coupon_name, coupon_type, amount, discount, min_amount, total_count, used_count, start_time, end_time, status) VALUES
('新人专享券', 1, 20.00, NULL, 100.00, 1000, 230, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1),
('满减券50-10', 1, 10.00, NULL, 50.00, 5000, 1250, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1),
('9折优惠券', 2, NULL, 0.10, 200.00, 2000, 680, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1),
('满减券200-50', 1, 50.00, NULL, 200.00, 3000, 890, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1),
('限时秒杀券', 1, 100.00, NULL, 500.00, 500, 320, '2024-01-01 00:00:00', '2024-06-30 23:59:59', 1);

-- 插入轮播图数据
INSERT INTO banner (title, image_url, link_url, link_type, sort_order, status, start_time, end_time) VALUES
('双11大促销', 'https://picsum.photos/750/300?random=1', 'https://mall.example.com/sale', 1, 1, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('新用户专享', 'https://picsum.photos/750/300?random=2', 'https://mall.example.com/newbie', 1, 2, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('品牌特卖', 'https://picsum.photos/750/300?random=3', '/pages/brand/brand', 2, 3, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('限时秒杀', 'https://picsum.photos/750/300?random=4', 'https://mall.example.com/seckill', 1, 4, 0, '2024-01-01 00:00:00', '2024-12-31 23:59:59');

-- 插入测试数据
-- 用户数据
INSERT INTO users (username, password, nickname, avatar, phone, email, balance, points, status) VALUES
('testuser1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8ioctKQVkbhRfiDOKen/b7DfYMWfm', '张小明', 'https://example.com/avatar1.jpg', '13800138001', 'user1@test.com', 99.50, 520, 1),
('testuser2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8ioctKQVkbhRfiDOKen/b7DfYMWfm', '李小花', 'https://example.com/avatar2.jpg', '13800138002', 'user2@test.com', 199.00, 1200, 1),
('testuser3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8ioctKQVkbhRfiDOKen/b7DfYMWfm', '王小强', 'https://example.com/avatar3.jpg', '13800138003', 'user3@test.com', 50.00, 88, 1),
('testuser4', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8ioctKQVkbhRfiDOKen/b7DfYMWfm', '赵小美', 'https://example.com/avatar4.jpg', '13800138004', 'user4@test.com', 599.99, 2888, 1),
('testuser5', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8ioctKQVkbhRfiDOKen/b7DfYMWfm', '刘小东', 'https://example.com/avatar5.jpg', '13800138005', 'user5@test.com', 30.00, 66, 1);

-- 商品数据
INSERT INTO products (name, description, price, origin_price, image, category, stock, sales, status) VALUES
('iPhone 15 Pro 256GB', '最新款iPhone，搭载A17 Pro芯片，拍照更清晰，性能更强大', 8999.00, 9999.00, 'https://example.com/iphone15.jpg', '手机数码', 50, 128, 1),
('华为Mate 60 Pro', '华为最新旗舰手机，搭载麒麟9000S芯片，支持卫星通话', 6999.00, 7999.00, 'https://example.com/mate60.jpg', '手机数码', 30, 89, 1),
('优衣库男士POLO衫', '纯棉舒适POLO衫，透气吸汗，多色可选', 199.00, 299.00, 'https://example.com/polo.jpg', '服装鞋包', 200, 567, 1),
('MacBook Pro 14英寸', 'M3芯片MacBook Pro，专业级性能，创作者首选', 14999.00, 16999.00, 'https://example.com/macbook.jpg', '电脑办公', 20, 45, 1),
('优衣库女士连衣裙', '春季新款连衣裙，时尚百搭，舒适面料', 299.00, 399.00, 'https://example.com/dress.jpg', '服装鞋包', 150, 234, 1),
('小米13 Pro', '徕卡专业摄影，骁龙8 Gen2处理器', 4299.00, 4999.00, 'https://example.com/mi13.jpg', '手机数码', 80, 156, 1),
('Nike Air Max运动鞋', '经典气垫跑鞋，舒适缓震', 899.00, 1199.00, 'https://example.com/nike.jpg', '服装鞋包', 60, 78, 1),
('戴尔XPS 13笔记本', '超轻薄设计，商务办公首选', 8999.00, 9999.00, 'https://example.com/dell.jpg', '电脑办公', 25, 34, 1);

-- 店铺数据
INSERT INTO shops (name, description, logo, location, phone, status) VALUES
('品牌旗舰店', '汇聚全球知名品牌，提供最优质的商品和服务', 'https://example.com/shop1.jpg', '上海市浦东新区陆家嘴金融中心', '400-888-8888', 1),
('潮流时尚馆', '时尚潮流商品专营店，引领潮流风向标', 'https://example.com/shop2.jpg', '北京市朝阳区三里屯太古里', '400-999-9999', 1),
('数码科技城', '专业数码产品销售，正品保障', 'https://example.com/shop3.jpg', '深圳市南山区科技园', '400-777-7777', 1);

-- 订单数据
INSERT INTO orders (order_no, user_id, total_amount, pay_amount, status, pay_time, ship_time, complete_time, remark) VALUES
('ORD20231201001', 1, 8999.00, 8999.00, 'COMPLETED', '2023-12-01 10:30:00', '2023-12-01 15:00:00', '2023-12-05 16:30:00', '请尽快发货'),
('ORD20231201002', 2, 6999.00, 6999.00, 'SHIPPED', '2023-12-01 14:20:00', '2023-12-02 09:00:00', NULL, ''),
('ORD20231201003', 3, 299.00, 299.00, 'PAID', '2023-12-01 16:45:00', NULL, NULL, '颜色要蓝色'),
('ORD20231201004', 4, 14999.00, NULL, 'PENDING', NULL, NULL, NULL, ''),
('ORD20231201005', 5, 299.00, 289.00, 'COMPLETED', '2023-12-01 18:30:00', '2023-12-02 10:00:00', '2023-12-08 14:20:00', '有优惠券');

-- 订单明细数据
INSERT INTO order_items (order_id, product_id, product_name, product_image, price, quantity, total_amount) VALUES
(1, 1, 'iPhone 15 Pro 256GB', 'https://example.com/iphone15.jpg', 8999.00, 1, 8999.00),
(2, 2, '华为Mate 60 Pro', 'https://example.com/mate60.jpg', 6999.00, 1, 6999.00),
(3, 5, '优衣库女士连衣裙', 'https://example.com/dress.jpg', 299.00, 1, 299.00),
(4, 4, 'MacBook Pro 14英寸', 'https://example.com/macbook.jpg', 14999.00, 1, 14999.00),
(5, 5, '优衣库女士连衣裙', 'https://example.com/dress.jpg', 299.00, 1, 299.00);

-- 购物车数据
INSERT INTO carts (user_id, product_id, quantity) VALUES
(1, 1, 1),
(1, 3, 2),
(2, 2, 1),
(3, 5, 1);

-- 会员等级数据
INSERT INTO member_levels (name, min_points, discount, description) VALUES
('普通会员', 0, 1.00, '注册即可成为普通会员'),
('银卡会员', 1000, 0.95, '消费满1000积分可升级为银卡会员，享受95折优惠'),
('金卡会员', 5000, 0.90, '消费满5000积分可升级为金卡会员，享受90折优惠'),
('钻石会员', 10000, 0.85, '消费满10000积分可升级为钻石会员，享受85折优惠');

-- 优惠券数据
INSERT INTO coupons (name, type, value, min_amount, total_count, used_count, start_time, end_time, status) VALUES
('新人专享券', 'CASH', 50.00, 200.00, 1000, 156, '2023-12-01 00:00:00', '2024-03-31 23:59:59', 1),
('满减优惠券', 'CASH', 100.00, 500.00, 500, 89, '2023-12-01 00:00:00', '2024-02-29 23:59:59', 1),
('全场8折券', 'DISCOUNT', 0.20, 300.00, 200, 45, '2023-12-15 00:00:00', '2024-01-15 23:59:59', 1),
('免运费券', 'CASH', 15.00, 0.00, 2000, 567, '2023-12-01 00:00:00', '2024-06-30 23:59:59', 1);

-- 用户优惠券数据
INSERT INTO user_coupons (user_id, coupon_id, status, used_time, order_id) VALUES
(1, 1, 1, '2023-12-01 10:30:00', 1),
(2, 2, 0, NULL, NULL),
(3, 4, 0, NULL, NULL),
(4, 3, 0, NULL, NULL),
(5, 1, 1, '2023-12-01 18:30:00', 5);

-- 系统配置数据
INSERT INTO system_config (config_key, config_value, description) VALUES
('site_name', '商贸城会员系统', '网站名称'),
('site_logo', 'https://example.com/logo.png', '网站Logo'),
('contact_phone', '400-888-8888', '客服电话'),
('contact_email', 'service@mall.com', '客服邮箱'),
('free_shipping_amount', '299', '免运费金额'),
('points_rate', '100', '积分兑换比例(100积分=1元)'),
('default_avatar', 'https://example.com/default-avatar.png', '默认头像');
