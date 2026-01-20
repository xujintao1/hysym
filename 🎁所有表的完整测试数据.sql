-- ========================================
-- 商贸城会员系统 - 所有表的完整测试数据
-- 基于Docker MySQL真实表结构
-- 创建时间: 2025-11-17
-- ========================================

USE mall_member;

-- 清理提示（谨慎使用）
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE ...
-- SET FOREIGN_KEY_CHECKS = 1;

-- ========================================
-- 1. 店铺表 (shop) - 先插入，因为其他表有外键依赖
-- ========================================
INSERT INTO shop (shop_name, shop_logo, shop_desc, contact_phone, address, business_hours, status, create_time, update_time, deleted) VALUES
('商贸城旗舰店', 'https://cdn.example.com/shop/logo.png', '商贸城官方旗舰店，品质保证', '400-1234-567', '浙江省杭州市西湖区文三路123号', '09:00-22:00', 1, NOW(), NOW(), 0);

-- ========================================
-- 2. 会员等级表 (member_levels) - 已有数据，跳过
-- ========================================

-- ========================================
-- 3. 后台管理员表 (sys_admin)
-- ========================================
INSERT INTO sys_admin (username, password, real_name, phone, email, role, status, last_login_time, create_time, update_time) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000000', 'admin@example.com', 'super_admin', 1, NOW(), NOW(), NOW()),
('manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '运营经理', '13900000001', 'manager@example.com', 'admin', 1, NOW(), NOW(), NOW());

-- ========================================
-- 4. 小程序会员表 (member_user)
-- ========================================
INSERT INTO member_user (openid, unionid, nickname, avatar_url, gender, phone, member_level, points, balance, total_consumption, status, last_login_time, create_time, update_time, deleted) VALUES
('oMini001', 'uUnion001', '张三', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user001', 1, '13800138001', 3, 12500, 500.00, 15000.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 30 DAY), NOW(), 0),
('oMini002', 'uUnion002', '李四', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user002', 1, '13900139002', 2, 8300, 300.00, 8000.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 25 DAY), NOW(), 0),
('oMini003', 'uUnion003', '王五', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user003', 2, '13700137003', 2, 6800, 150.00, 6500.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 20 DAY), NOW(), 0),
('oMini004', 'uUnion004', '赵六', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user004', 1, '13600136004', 1, 2500, 80.00, 2800.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 15 DAY), NOW(), 0);

-- ========================================
-- 5. 品牌表 (brand)
-- ========================================
INSERT INTO brand (brand_name, brand_logo, brand_desc, brand_tag, sort_order, status, create_time, update_time, deleted) VALUES
('迪奥', 'https://cdn.example.com/brands/dior.jpg', '法国奢侈品牌，时尚先锋', '奢侈品', 1, 1, NOW(), NOW(), 0),
('耐克', 'https://cdn.example.com/brands/nike.jpg', '全球知名运动品牌', '运动', 2, 1, NOW(), NOW(), 0),
('优衣库', 'https://cdn.example.com/brands/uniqlo.jpg', '日系快时尚品牌', '快时尚', 3, 1, NOW(), NOW(), 0),
('海蓝之谜', 'https://cdn.example.com/brands/lamer.jpg', '顶级护肤品牌', '护肤', 4, 1, NOW(), NOW(), 0),
('雅诗兰黛', 'https://cdn.example.com/brands/estee.jpg', '国际美妆品牌', '美妆', 5, 1, NOW(), NOW(), 0);

-- ========================================
-- 6. 商品分类表 (product_category)
-- ========================================
INSERT INTO product_category (parent_id, category_name, category_icon, category_image, sort_order, level, status, create_time, update_time, deleted) VALUES
(0, '服装', 'icon-clothes', 'https://cdn.example.com/category/clothes.jpg', 1, 1, 1, NOW(), NOW(), 0),
(0, '美妆', 'icon-beauty', 'https://cdn.example.com/category/beauty.jpg', 2, 1, 1, NOW(), NOW(), 0),
(0, '食品', 'icon-food', 'https://cdn.example.com/category/food.jpg', 3, 1, 1, NOW(), NOW(), 0),
(0, '运动', 'icon-sports', 'https://cdn.example.com/category/sports.jpg', 4, 1, 1, NOW(), NOW(), 0),
(0, '家居', 'icon-home', 'https://cdn.example.com/category/home.jpg', 5, 1, 1, NOW(), NOW(), 0),
(1, '女装', NULL, NULL, 1, 2, 1, NOW(), NOW(), 0),
(1, '男装', NULL, NULL, 2, 2, 1, NOW(), NOW(), 0),
(2, '口红', NULL, NULL, 1, 2, 1, NOW(), NOW(), 0),
(2, '面膜', NULL, NULL, 2, 2, 1, NOW(), NOW(), 0);

-- ========================================
-- 7. 商品表 (product)
-- ========================================
INSERT INTO product (product_name, product_desc, category_id, brand_id, original_price, sell_price, cost_price, stock, sales, main_image, detail_images, status, is_hot, is_new, is_recommend, shop_id, create_time, update_time, deleted) VALUES
('迪奥999口红', '经典正红色，适合各种场合，持久显色', 8, 1, 350.00, 280.00, 150.00, 500, 1200, 'https://cdn.example.com/products/dior999.jpg', 'https://cdn.example.com/products/dior999_1.jpg,https://cdn.example.com/products/dior999_2.jpg', 1, 1, 0, 1, 1, NOW(), NOW(), 0),
('耐克Air Max运动鞋', '经典气垫设计，舒适透气', 4, 2, 899.00, 599.00, 300.00, 200, 350, 'https://cdn.example.com/products/nike_airmax.jpg', NULL, 1, 1, 1, 1, 1, NOW(), NOW(), 0),
('优衣库纯棉T恤', '纯棉舒适，多色可选', 6, 3, 99.00, 79.00, 30.00, 1000, 2500, 'https://cdn.example.com/products/uniqlo_tshirt.jpg', NULL, 1, 1, 0, 1, 1, NOW(), NOW(), 0),
('雅诗兰黛小棕瓶', '修护精华，改善肌肤', 9, 5, 780.00, 680.00, 350.00, 200, 500, 'https://cdn.example.com/products/estee_brown.jpg', NULL, 1, 1, 0, 1, 1, NOW(), NOW(), 0),
('海蓝之谜面霜', '传奇面霜，深层滋养', 9, 4, 2500.00, 2100.00, 1200.00, 50, 120, 'https://cdn.example.com/products/lamer_cream.jpg', NULL, 1, 0, 0, 1, 1, NOW(), NOW(), 0);

-- ========================================
-- 8. 轮播图表 (banner)
-- ========================================
INSERT INTO banner (title, image_url, link_url, link_type, sort_order, status, start_time, end_time, shop_id, create_time, update_time, deleted) VALUES
('双十一狂欢购', 'https://cdn.example.com/banners/1111.jpg', '/pages/activity/1111', 2, 1, 1, '2025-11-01 00:00:00', '2025-11-11 23:59:59', 1, NOW(), NOW(), 0),
('新品上市', 'https://cdn.example.com/banners/new.jpg', '/pages/product/1', 1, 2, 1, NULL, NULL, 1, NOW(), NOW(), 0),
('会员专享', 'https://cdn.example.com/banners/vip.jpg', '/pages/member/benefits', 2, 3, 1, NULL, NULL, 1, NOW(), NOW(), 0),
('限时秒杀', 'https://cdn.example.com/banners/flash.jpg', '/pages/activity/flash', 2, 4, 1, NULL, NULL, 1, NOW(), NOW(), 0),
('品牌特卖', 'https://cdn.example.com/banners/brand.jpg', 'https://www.example.com', 3, 5, 1, NULL, NULL, 1, NOW(), NOW(), 0);

-- ========================================
-- 9. 优惠券表 (coupon)
-- ========================================
INSERT INTO coupon (coupon_name, coupon_type, amount, discount, min_amount, total_count, used_count, per_limit, max_discount, receive_count, start_time, end_time, status, shop_id, create_time, update_time, deleted) VALUES
('满100减20券', 1, 20.00, NULL, 100.00, 5000, 800, 3, NULL, 1200, NOW(), DATE_ADD(NOW(), INTERVAL 2 MONTH), 1, 1, NOW(), NOW(), 0),
('9折优惠券', 2, NULL, 0.90, 0.00, 2000, 220, 2, 50.00, 450, NOW(), DATE_ADD(NOW(), INTERVAL 1 MONTH), 1, 1, NOW(), NOW(), 0),
('新人专享券', 1, 30.00, NULL, 0.00, 10000, 350, 1, NULL, 2500, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 1, 1, NOW(), NOW(), 0);

-- ========================================
-- 10. 用户优惠券表 (user_coupon)
-- ========================================
INSERT INTO user_coupon (user_id, coupon_id, status, receive_time, use_time, expire_time, order_id) VALUES
(1, 1, 0, NOW(), NULL, DATE_ADD(NOW(), INTERVAL 2 MONTH), NULL),
(1, 2, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 1 MONTH), NULL),
(2, 3, 0, NOW(), NULL, DATE_ADD(NOW(), INTERVAL 3 MONTH), NULL);

-- ========================================
-- 11. 导航表 (navigation)
-- ========================================
INSERT INTO navigation (name, icon, type, target, badge, sort_order, status, create_time, update_time) VALUES
('惠员', 'https://cdn.example.com/icons/member.svg', 'page', '/pages/member/index', NULL, 1, 1, NOW(), NOW()),
('每日红包', 'https://cdn.example.com/icons/daily.svg', 'page', '/pages/activity/daily', '新', 2, 1, NOW(), NOW()),
('抽奖', 'https://cdn.example.com/icons/lottery.svg', 'page', '/pages/activity/lottery', NULL, 3, 1, NOW(), NOW()),
('领券', 'https://cdn.example.com/icons/coupon.svg', 'page', '/pages/coupon/list', 'HOT', 4, 1, NOW(), NOW()),
('拼团', 'https://cdn.example.com/icons/group.svg', 'page', '/pages/group/list', NULL, 5, 1, NOW(), NOW()),
('秒杀', 'https://cdn.example.com/icons/flash.svg', 'page', '/pages/activity/flash', NULL, 6, 1, NOW(), NOW()),
('美妆馆', 'https://cdn.example.com/icons/beauty.svg', 'category', '2', NULL, 7, 1, NOW(), NOW()),
('运动馆', 'https://cdn.example.com/icons/sports.svg', 'category', '4', NULL, 8, 1, NOW(), NOW()),
('停车缴费', 'https://cdn.example.com/icons/parking.svg', 'external', 'https://parking.example.com', NULL, 9, 1, NOW(), NOW());

-- ========================================
-- 12. 物流公司表 (logistics_company)
-- ========================================
INSERT INTO logistics_company (code, name, logo, status, sort_order, create_time) VALUES
('SF', '顺丰速运', 'https://cdn.example.com/logistics/sf.png', 1, 1, NOW()),
('YTO', '圆通快递', 'https://cdn.example.com/logistics/yto.png', 1, 2, NOW()),
('ZTO', '中通快递', 'https://cdn.example.com/logistics/zto.png', 1, 3, NOW()),
('YD', '韵达快递', 'https://cdn.example.com/logistics/yd.png', 1, 4, NOW()),
('STO', '申通快递', 'https://cdn.example.com/logistics/sto.png', 1, 5, NOW());

-- ========================================
-- 13. 订单表 (order)
-- ========================================
INSERT INTO `order` (order_no, user_id, shop_id, total_amount, pay_amount, buyer_message, freight, discount_amount, coupon_id, payment_type, order_status, pay_status, pay_time, delivery_time, finish_time, receiver_name, receiver_phone, receiver_province, receiver_city, receiver_district, receiver_address, create_time, update_time, deleted) VALUES
('202511170001', 1, 1, 300.00, 280.00, '请尽快发货', 10.00, 30.00, 1, 1, 4, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), '张三', '13800138001', '浙江省', '杭州市', '西湖区', '文三路123号', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 0),
('202511170002', 1, 1, 680.00, 680.00, NULL, 0.00, 0.00, NULL, 1, 3, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, '张三', '13800138001', '浙江省', '杭州市', '滨江区', '江南大道188号', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0),
('202511170003', 2, 1, 599.00, 599.00, '周末收货', 0.00, 0.00, NULL, 1, 2, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NULL, NULL, '李四', '13900139002', '江苏省', '苏州市', '姑苏区', '观前街88号', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 0),
('202511170004', 3, 1, 158.00, 158.00, NULL, 10.00, 0.00, NULL, 2, 1, 0, NULL, NULL, NULL, '王五', '13700137003', '上海市', '浦东新区', '陆家嘴', '世纪大道1000号', NOW(), NOW(), 0);

-- ========================================
-- 14. 订单明细表 (order_item)
-- ========================================
INSERT INTO order_item (order_id, product_id, product_name, product_image, price, quantity, total_amount, create_time) VALUES
(1, 1, '迪奥999口红', 'https://cdn.example.com/products/dior999.jpg', 280.00, 1, 280.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(2, 4, '雅诗兰黛小棕瓶', 'https://cdn.example.com/products/estee_brown.jpg', 680.00, 1, 680.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(3, 2, '耐克Air Max运动鞋', 'https://cdn.example.com/products/nike_airmax.jpg', 599.00, 1, 599.00, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(4, 3, '优衣库纯棉T恤', 'https://cdn.example.com/products/uniqlo_tshirt.jpg', 79.00, 2, 158.00, NOW());

-- ========================================
-- 15. 购物车表 (shopping_cart)
-- ========================================
INSERT INTO shopping_cart (user_id, product_id, sku_id, quantity, selected, create_time, update_time) VALUES
(1, 3, NULL, 2, 1, NOW(), NOW()),
(1, 2, NULL, 1, 0, NOW(), NOW()),
(2, 1, NULL, 1, 1, NOW(), NOW()),
(3, 5, NULL, 1, 1, NOW(), NOW());

-- ========================================
-- 16. 积分规则表 (points_rule)
-- ========================================
INSERT INTO points_rule (rule_type, rule_name, points_value, max_points_per_day, description, status, create_time, update_time) VALUES
('REGISTER', '新用户注册', 100, NULL, '新用户注册赠送100积分', 1, NOW(), NOW()),
('SIGN_IN', '每日签到', 5, 5, '每日签到获得5积分', 1, NOW(), NOW()),
('CONSUME', '订单消费', 1, NULL, '每消费1元获得1积分（按订单金额）', 1, NOW(), NOW()),
('REVIEW', '商品评价', 10, 30, '每次商品评价获得10积分，每日最多3次', 1, NOW(), NOW()),
('SHARE', '分享商品', 3, 9, '分享商品获得3积分，每日最多3次', 1, NOW(), NOW()),
('INVITE', '邀请好友', 50, NULL, '邀请好友注册获得50积分', 1, NOW(), NOW());

-- ========================================
-- 17. 签到记录表 (sign_in_record)
-- ========================================
INSERT INTO sign_in_record (user_id, sign_date, points, continuous_days, create_time) VALUES
(1, CURDATE(), 5, 7, NOW()),
(1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 5, 6, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, CURDATE(), 5, 3, NOW()),
(3, CURDATE(), 5, 1, NOW());

-- ========================================
-- 18. 促销活动表 (promotions)
-- ========================================
INSERT INTO promotions (name, type, description, start_time, end_time, status, created_at, updated_at) VALUES
('双十一狂欢节', 'festival', '全场5折起，满300减50', '2025-11-01 00:00:00', '2025-11-11 23:59:59', 1, NOW(), NOW()),
('每日秒杀', 'flash_sale', '每天10点限时秒杀', '2025-11-01 00:00:00', '2025-12-31 23:59:59', 1, NOW(), NOW()),
('新人特惠', 'new_user', '新用户首单立减20元', NULL, NULL, 1, NOW(), NOW());

-- ========================================
-- 19. 拼团活动表 (group_buying)
-- ========================================
INSERT INTO group_buying (product_id, promotion_id, group_price, min_people, max_people, current_people, success_count, status, start_time, end_time, created_at, updated_at) VALUES
(1, 1, 199.00, 3, 5, 0, 120, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW()),
(2, 1, 399.00, 2, 3, 0, 85, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW());

-- ========================================
-- 20. 系统配置表 (system_config)
-- ========================================
INSERT INTO system_config (config_key, config_value, config_desc, created_at, updated_at) VALUES
('app_name', '商贸城会员小程序', '应用名称', NOW(), NOW()),
('customer_service_phone', '400-1234-567', '客服电话', NOW(), NOW()),
('point_expire_days', '365', '积分有效期（天）', NOW(), NOW()),
('free_shipping_amount', '99', '包邮金额（元）', NOW(), NOW()),
('order_auto_cancel_minutes', '30', '订单自动取消时间（分钟）', NOW(), NOW());

-- ========================================
-- 验证插入的数据
-- ========================================

SELECT '✅ 所有测试数据插入完成！' AS status;

-- 统计各表数据量
SELECT 'shop' AS tbl, COUNT(*) AS cnt FROM shop
UNION ALL SELECT 'users', COUNT(*) FROM users
UNION ALL SELECT 'member_user', COUNT(*) FROM member_user
UNION ALL SELECT 'member_levels', COUNT(*) FROM member_levels
UNION ALL SELECT 'brand', COUNT(*) FROM brand
UNION ALL SELECT 'product_category', COUNT(*) FROM product_category
UNION ALL SELECT 'product', COUNT(*) FROM product
UNION ALL SELECT 'banner', COUNT(*) FROM banner
UNION ALL SELECT 'coupon', COUNT(*) FROM coupon
UNION ALL SELECT 'user_coupon', COUNT(*) FROM user_coupon
UNION ALL SELECT 'navigation', COUNT(*) FROM navigation
UNION ALL SELECT 'logistics_company', COUNT(*) FROM logistics_company
UNION ALL SELECT 'order', COUNT(*) FROM `order`
UNION ALL SELECT 'order_item', COUNT(*) FROM order_item
UNION ALL SELECT 'shopping_cart', COUNT(*) FROM shopping_cart
UNION ALL SELECT 'points_record', COUNT(*) FROM points_record
UNION ALL SELECT 'points_rule', COUNT(*) FROM points_rule
UNION ALL SELECT 'sign_in_record', COUNT(*) FROM sign_in_record
UNION ALL SELECT 'promotions', COUNT(*) FROM promotions
UNION ALL SELECT 'group_buying', COUNT(*) FROM group_buying
UNION ALL SELECT 'system_config', COUNT(*) FROM system_config
UNION ALL SELECT 'user_address', COUNT(*) FROM user_address;
