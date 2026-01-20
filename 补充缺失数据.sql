-- ========================================
-- 补充缺失的测试数据
-- ========================================

USE mall_member;

-- ========================================
-- 1. 补充商品分类 (product_category)
-- 字段: category_name, parent_id, sort_order, icon, status
-- ========================================
INSERT INTO product_category (category_name, parent_id, sort_order, icon, status, create_time, update_time, deleted) VALUES
('服装', 0, 1, 'icon-clothes', 1, NOW(), NOW(), 0),
('美妆', 0, 2, 'icon-beauty', 1, NOW(), NOW(), 0),
('食品', 0, 3, 'icon-food', 1, NOW(), NOW(), 0),
('运动', 0, 4, 'icon-sports', 1, NOW(), NOW(), 0),
('家居', 0, 5, 'icon-home', 1, NOW(), NOW(), 0),
('女装', 1, 1, NULL, 1, NOW(), NOW(), 0),
('男装', 1, 2, NULL, 1, NOW(), NOW(), 0),
('童装', 1, 3, NULL, 1, NOW(), NOW(), 0),
('口红', 2, 1, NULL, 1, NOW(), NOW(), 0),
('面膜', 2, 2, NULL, 1, NOW(), NOW(), 0);

-- ========================================
-- 2. 补充商品 (product)
-- 字段: product_name, product_code, category_id, brand_id, shop_id, main_image, price, original_price, cost_price, stock, sales_count, description, status, is_recommend
-- ========================================
INSERT INTO product (product_name, product_code, category_id, brand_id, shop_id, main_image, price, original_price, cost_price, stock, sales_count, description, status, is_recommend, sort_order, create_time, update_time, deleted) VALUES
('迪奥999口红', 'P001', 9, 1, 1, 'https://cdn.example.com/products/dior999.jpg', 280.00, 350.00, 150.00, 500, 1200, '经典正红色，持久显色', 1, 1, 1, NOW(), NOW(), 0),
('耐克Air Max', 'P002', 4, 2, 1, 'https://cdn.example.com/products/nike.jpg', 599.00, 899.00, 300.00, 200, 350, '舒适透气运动鞋', 1, 1, 2, NOW(), NOW(), 0),
('优衣库T恤', 'P003', 6, 3, 1, 'https://cdn.example.com/products/uniqlo.jpg', 79.00, 99.00, 30.00, 1000, 2500, '纯棉舒适', 1, 1, 3, NOW(), NOW(), 0),
('雅诗兰黛小棕瓶', 'P004', 10, 5, 1, 'https://cdn.example.com/products/estee.jpg', 680.00, 780.00, 350.00, 200, 500, '修护精华', 1, 1, 4, NOW(), NOW(), 0),
('海蓝之谜面霜', 'P005', 10, 4, 1, 'https://cdn.example.com/products/lamer.jpg', 2100.00, 2500.00, 1200.00, 50, 120, '传奇面霜', 1, 0, 5, NOW(), NOW(), 0);

-- ========================================
-- 3. 补充订单明细 (order_item)
-- 字段: order_id, product_id, product_name, product_image, product_price, quantity, total_price
-- ========================================
INSERT INTO order_item (order_id, product_id, product_name, product_image, product_price, quantity, total_price, create_time) VALUES
(1, 1, '迪奥999口红', 'https://cdn.example.com/products/dior999.jpg', 280.00, 1, 280.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(2, 2, '耐克Air Max', 'https://cdn.example.com/products/nike.jpg', 599.00, 1, 599.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(3, 3, '优衣库T恤', 'https://cdn.example.com/products/uniqlo.jpg', 79.00, 2, 158.00, DATE_SUB(NOW(), INTERVAL 2 DAY));

-- ========================================
-- 4. 补充促销活动 (promotions)
-- 字段: name, type, description, start_time, end_time, status, created_at, updated_at
-- ========================================
INSERT INTO promotions (name, type, description, start_time, end_time, status, created_at, updated_at) VALUES
('双十一狂欢节', 'festival', '全场5折起，满300减50', '2025-11-01 00:00:00', '2025-11-11 23:59:59', 1, NOW(), NOW()),
('每日秒杀', 'flash_sale', '每天10点限时秒杀', '2025-11-01 00:00:00', '2025-12-31 23:59:59', 1, NOW(), NOW()),
('满减活动', 'full_reduction', '满100减10，满200减30', '2025-11-01 00:00:00', '2025-11-30 23:59:59', 1, NOW(), NOW()),
('新人特惠', 'new_user', '新用户首单立减20元', NULL, NULL, 1, NOW(), NOW());

-- ========================================
-- 5. 补充拼团活动 (group_buying)
-- 字段: product_id, promotion_id, group_price, min_people, max_people, current_people, success_count, status, start_time, end_time
-- ========================================
INSERT INTO group_buying (product_id, promotion_id, group_price, min_people, max_people, current_people, success_count, status, start_time, end_time, created_at, updated_at) VALUES
(1, 1, 199.00, 3, 5, 0, 120, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW()),
(2, 1, 399.00, 2, 3, 0, 85, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW()),
(4, 1, 499.00, 3, 5, 0, 65, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW());

-- ========================================
-- 6. 补充系统配置 (system_config)
-- 字段: config_key, config_value, config_desc, created_at, updated_at
-- ========================================
INSERT INTO system_config (config_key, config_value, config_desc, created_at, updated_at) VALUES
('app_name', '商贸城会员小程序', '应用名称', NOW(), NOW()),
('app_version', '1.0.0', '当前版本', NOW(), NOW()),
('customer_service_phone', '400-1234-567', '客服电话', NOW(), NOW()),
('customer_service_wechat', 'mall_service', '客服微信号', NOW(), NOW()),
('point_expire_days', '365', '积分有效期（天）', NOW(), NOW()),
('point_exchange_rate', '100', '100积分=1元', NOW(), NOW()),
('free_shipping_amount', '99', '包邮金额（元）', NOW(), NOW()),
('order_auto_cancel_minutes', '30', '订单自动取消时间（分钟）', NOW(), NOW()),
('order_auto_complete_days', '7', '订单自动完成天数', NOW(), NOW()),
('refund_auto_agree_days', '3', '退款自动同意天数', NOW(), NOW());

-- ========================================
-- 验证补充的数据
-- ========================================

SELECT '✅ 数据补充完成！' AS status;

SELECT 'product_category' AS tbl, COUNT(*) AS cnt FROM product_category
UNION ALL SELECT 'product', COUNT(*) FROM product
UNION ALL SELECT 'order_item', COUNT(*) FROM order_item
UNION ALL SELECT 'promotions', COUNT(*) FROM promotions
UNION ALL SELECT 'group_buying', COUNT(*) FROM group_buying
UNION ALL SELECT 'system_config', COUNT(*) FROM system_config;
