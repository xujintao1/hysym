-- 插入最后3个空表的数据

USE mall_member;

-- 1. 促销活动表 (promotions)
INSERT INTO promotions (name, type, description, start_time, end_time, status, created_at, updated_at) VALUES
('双十一狂欢节', 'festival', '全场5折起，满300减50', '2025-11-01 00:00:00', '2025-11-11 23:59:59', 1, NOW(), NOW()),
('每日秒杀', 'flash_sale', '每天10点限时秒杀', '2025-11-01 00:00:00', '2025-12-31 23:59:59', 1, NOW(), NOW()),
('新人特惠', 'new_user', '新用户首单立减20元', NULL, NULL, 1, NOW(), NOW());

-- 2. 拼团活动表 (group_buying)
INSERT INTO group_buying (product_id, promotion_id, group_price, min_people, max_people, current_people, success_count, status, start_time, end_time, created_at, updated_at) VALUES
(1, 1, 199.00, 3, 5, 0, 120, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW()),
(2, 1, 399.00, 2, 3, 0, 85, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), NOW(), NOW());

-- 3. 系统配置表 (system_config)
INSERT INTO system_config (config_key, config_value, config_desc, created_at, updated_at) VALUES
('app_name', '商贸城会员小程序', '应用名称', NOW(), NOW()),
('customer_service_phone', '400-1234-567', '客服电话', NOW(), NOW()),
('free_shipping_amount', '99', '包邮金额', NOW(), NOW()),
('point_expire_days', '365', '积分有效期', NOW(), NOW()),
('order_auto_cancel_minutes', '30', '订单自动取消时间', NOW(), NOW());

-- 验证
SELECT '✅ 插入完成' AS result;
SELECT COUNT(*) AS promotions_count FROM promotions;
SELECT COUNT(*) AS group_buying_count FROM group_buying;
SELECT COUNT(*) AS system_config_count FROM system_config;
