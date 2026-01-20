-- 最终正确的测试数据插入脚本
-- 基于真实表结构，确保字段名完全匹配

SET NAMES utf8mb4;
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_RESULTS = utf8mb4;
SET CHARACTER_SET_CONNECTION = utf8mb4;

USE mall_member;

-- 1. promotions表 (字段: title, subtitle, description, image, type, start_time, end_time, status, shop_id)
INSERT INTO promotions (title, subtitle, description, image, type, start_time, end_time, status, shop_id, created_at, updated_at) VALUES
('双十一狂欢节', '全场5折起', '全场5折起，满300减50，超值优惠不容错过', 'https://cdn.example.com/promotions/1111.jpg', 'flash_sale', '2025-11-01 00:00:00', '2025-11-11 23:59:59', 1, 1, NOW(), NOW()),
('每日秒杀', '10点准时开抢', '每天10点限时秒杀，手慢无', 'https://cdn.example.com/promotions/flash.jpg', 'flash_sale', '2025-11-01 00:00:00', '2025-12-31 23:59:59', 1, 1, NOW(), NOW()),
('新人特惠', '首单立减20元', '新用户首单立减20元，注册即送', 'https://cdn.example.com/promotions/new.jpg', 'discount', NOW(), DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, 1, NOW(), NOW());

-- 2. group_buying表
INSERT INTO group_buying (product_id, promotion_id, group_price, min_people, max_people, current_people, success_count, status, start_time, end_time, created_at, updated_at) VALUES
(1, 1, 199.00, 3, 5, 0, 120, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW()),
(2, 1, 399.00, 2, 3, 0, 85, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW());

-- 3. system_config表 (字段: config_key, config_value, description)
INSERT INTO system_config (config_key, config_value, description, created_at, updated_at) VALUES
('app_name', '商贸城会员小程序', '应用名称', NOW(), NOW()),
('app_version', '1.0.0', '当前版本号', NOW(), NOW()),
('customer_service_phone', '400-1234-567', '客服电话', NOW(), NOW()),
('customer_service_wechat', 'mall_service', '客服微信号', NOW(), NOW()),
('free_shipping_amount', '99', '包邮金额（元）', NOW(), NOW()),
('point_expire_days', '365', '积分有效期（天）', NOW(), NOW()),
('point_exchange_rate', '100', '100积分=1元', NOW(), NOW()),
('order_auto_cancel_minutes', '30', '订单自动取消时间（分钟）', NOW(), NOW()),
('order_auto_complete_days', '7', '订单自动完成天数', NOW(), NOW()),
('max_cart_items', '20', '购物车最大商品数', NOW(), NOW());

SELECT '✅ 数据插入完成！' AS status;

-- 验证
SELECT 'promotions' AS 表名, COUNT(*) AS 记录数 FROM promotions
UNION ALL SELECT 'group_buying', COUNT(*) FROM group_buying
UNION ALL SELECT 'system_config', COUNT(*) FROM system_config;
