-- ========================================
-- 商贸城会员系统 - 所有表的完整测试数据
-- 基于Docker MySQL真实表结构
-- ========================================

USE mall_member;

-- 1. 店铺表
INSERT INTO shop (shop_name, shop_logo, shop_desc, contact_phone, address, business_hours, status, create_time, update_time, deleted) VALUES
('商贸城旗舰店', 'https://cdn.example.com/shop/logo.png', '商贸城官方旗舰店，品质保证', '400-1234-567', '浙江省杭州市西湖区文三路123号', '09:00-22:00', 1, NOW(), NOW(), 0);

-- 2. 小程序会员表
INSERT INTO member_user (openid, unionid, nickname, avatar_url, gender, phone, member_level, points, balance, total_consumption, status, last_login_time, create_time, update_time, deleted) VALUES
('oMini001', 'uUnion001', '张三', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user001', 1, '13800138001', 3, 12500, 500.00, 15000.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 30 DAY), NOW(), 0),
('oMini002', 'uUnion002', '李四', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user002', 1, '13900139002', 2, 8300, 300.00, 8000.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 25 DAY), NOW(), 0),
('oMini003', 'uUnion003', '王五', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user003', 2, '13700137003', 2, 6800, 150.00, 6500.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 20 DAY), NOW(), 0),
('oMini004', 'uUnion004', '赵六', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user004', 1, '13600136004', 1, 2500, 80.00, 2800.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 15 DAY), NOW(), 0);

-- 3. 品牌表
INSERT INTO brand (brand_name, brand_logo, brand_desc, brand_tag, sort_order, status, create_time, update_time, deleted) VALUES
('迪奥', 'https://cdn.example.com/brands/dior.jpg', '法国奢侈品牌', '奢侈品', 1, 1, NOW(), NOW(), 0),
('耐克', 'https://cdn.example.com/brands/nike.jpg', '全球运动品牌', '运动', 2, 1, NOW(), NOW(), 0),
('优衣库', 'https://cdn.example.com/brands/uniqlo.jpg', '日系快时尚', '快时尚', 3, 1, NOW(), NOW(), 0);

-- 4. 商品分类表
INSERT INTO product_category (parent_id, category_name, category_icon, category_image, sort_order, level, status, create_time, update_time, deleted) VALUES
(0, '服装', 'icon-clothes', 'https://cdn.example.com/category/clothes.jpg', 1, 1, 1, NOW(), NOW(), 0),
(0, '美妆', 'icon-beauty', 'https://cdn.example.com/category/beauty.jpg', 2, 1, 1, NOW(), NOW(), 0),
(0, '运动', 'icon-sports', 'https://cdn.example.com/category/sports.jpg', 3, 1, 1, NOW(), NOW(), 0);

-- 5. 商品表
INSERT INTO product (product_name, product_desc, category_id, brand_id, original_price, sell_price, cost_price, stock, sales, main_image, status, is_hot, is_new, is_recommend, shop_id, create_time, update_time, deleted) VALUES
('迪奥999口红', '经典正红色口红', 2, 1, 350.00, 280.00, 150.00, 500, 1200, 'https://cdn.example.com/products/dior999.jpg', 1, 1, 0, 1, 1, NOW(), NOW(), 0),
('耐克运动鞋', '舒适透气运动鞋', 3, 2, 899.00, 599.00, 300.00, 200, 350, 'https://cdn.example.com/products/nike.jpg', 1, 1, 1, 1, 1, NOW(), NOW(), 0),
('优衣库T恤', '纯棉舒适T恤', 1, 3, 99.00, 79.00, 30.00, 1000, 2500, 'https://cdn.example.com/products/uniqlo.jpg', 1, 1, 0, 1, 1, NOW(), NOW(), 0);

-- 6. 轮播图
INSERT INTO banner (title, image_url, link_url, link_type, sort_order, status, start_time, end_time, shop_id, create_time, update_time, deleted) VALUES
('双十一活动', 'https://cdn.example.com/banners/1111.jpg', '/pages/activity/1111', 2, 1, 1, '2025-11-01 00:00:00', '2025-11-11 23:59:59', 1, NOW(), NOW(), 0),
('新品上市', 'https://cdn.example.com/banners/new.jpg', '/pages/product/1', 1, 2, 1, NULL, NULL, 1, NOW(), NOW(), 0);

-- 7. 优惠券
INSERT INTO coupon (coupon_name, coupon_type, amount, discount, min_amount, total_count, used_count, per_limit, receive_count, start_time, end_time, status, shop_id, create_time, update_time, deleted) VALUES
('满100减20', 1, 20.00, NULL, 100.00, 5000, 800, 3, 1200, NOW(), DATE_ADD(NOW(), INTERVAL 2 MONTH), 1, 1, NOW(), NOW(), 0),
('9折优惠券', 2, NULL, 0.90, 0.00, 2000, 220, 2, 450, NOW(), DATE_ADD(NOW(), INTERVAL 1 MONTH), 1, 1, NOW(), NOW(), 0);

-- 8. 导航
INSERT INTO navigation (name, icon, type, target, badge, sort_order, status, create_time, update_time) VALUES
('惠员', 'https://cdn.example.com/icons/member.svg', 'page', '/pages/member/index', NULL, 1, 1, NOW(), NOW()),
('领券', 'https://cdn.example.com/icons/coupon.svg', 'page', '/pages/coupon/list', 'HOT', 2, 1, NOW(), NOW()),
('拼团', 'https://cdn.example.com/icons/group.svg', 'page', '/pages/group/list', NULL, 3, 1, NOW(), NOW());

-- 9. 物流公司
INSERT INTO logistics_company (code, name, logo, status, sort_order, create_time) VALUES
('SF', '顺丰速运', 'https://cdn.example.com/logistics/sf.png', 1, 1, NOW()),
('YTO', '圆通快递', 'https://cdn.example.com/logistics/yto.png', 1, 2, NOW()),
('ZTO', '中通快递', 'https://cdn.example.com/logistics/zto.png', 1, 3, NOW());

-- 10. 订单
INSERT INTO `order` (order_no, user_id, shop_id, total_amount, pay_amount, freight, discount_amount, payment_type, order_status, pay_status, pay_time, receiver_name, receiver_phone, receiver_province, receiver_city, receiver_district, receiver_address, create_time, update_time, deleted) VALUES
('202511170001', 1, 1, 300.00, 280.00, 10.00, 30.00, 1, 4, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), '张三', '13800138001', '浙江省', '杭州市', '西湖区', '文三路123号', DATE_SUB(NOW(), INTERVAL 10 DAY), NOW(), 0),
('202511170002', 2, 1, 599.00, 599.00, 0.00, 0.00, 1, 2, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), '李四', '13900139002', '江苏省', '苏州市', '姑苏区', '观前街88号', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW(), 0);

-- 11. 订单明细
INSERT INTO order_item (order_id, product_id, product_name, product_image, price, quantity, total_amount, create_time) VALUES
(1, 1, '迪奥999口红', 'https://cdn.example.com/products/dior999.jpg', 280.00, 1, 280.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(2, 2, '耐克运动鞋', 'https://cdn.example.com/products/nike.jpg', 599.00, 1, 599.00, DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 12. 购物车
INSERT INTO shopping_cart (user_id, product_id, quantity, selected, create_time, update_time) VALUES
(1, 3, 2, 1, NOW(), NOW()),
(2, 1, 1, 1, NOW(), NOW());

-- 13. 积分规则
INSERT INTO points_rule (rule_type, rule_name, points_value, max_points_per_day, description, status, create_time, update_time) VALUES
('REGISTER', '新用户注册', 100, NULL, '新用户注册赠送100积分', 1, NOW(), NOW()),
('SIGN_IN', '每日签到', 5, 5, '每日签到获得5积分', 1, NOW(), NOW()),
('CONSUME', '订单消费', 1, NULL, '每消费1元获得1积分', 1, NOW(), NOW());

-- 14. 签到记录
INSERT INTO sign_in_record (user_id, sign_date, points, continuous_days, create_time) VALUES
(1, CURDATE(), 5, 7, NOW()),
(2, CURDATE(), 5, 3, NOW());

-- 15. 促销活动
INSERT INTO promotions (name, type, description, start_time, end_time, status, created_at, updated_at) VALUES
('双十一狂欢', 'festival', '全场5折起', '2025-11-01 00:00:00', '2025-11-11 23:59:59', 1, NOW(), NOW());

-- 16. 拼团活动
INSERT INTO group_buying (product_id, promotion_id, group_price, min_people, max_people, success_count, status, start_time, end_time, created_at, updated_at) VALUES
(1, 1, 199.00, 3, 5, 120, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW());

-- 17. 系统配置
INSERT INTO system_config (config_key, config_value, config_desc, created_at, updated_at) VALUES
('app_name', '商贸城会员小程序', '应用名称', NOW(), NOW()),
('customer_service_phone', '400-1234-567', '客服电话', NOW(), NOW()),
('free_shipping_amount', '99', '包邮金额', NOW(), NOW());

SELECT '✅ 所有测试数据插入完成' AS status;
