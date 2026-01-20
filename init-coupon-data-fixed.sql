-- ========================================
-- 优惠券测试数据初始化（修正版）
-- 说明：这些优惠券将被新人福利礼包引用
-- ========================================

USE mall_member;
SET NAMES utf8mb4;

-- 清空旧数据
TRUNCATE TABLE user_coupon;
TRUNCATE TABLE coupon;

-- ========================================
-- 新人福利专属优惠券（ID: 1-3）
-- 对应礼包1：银泰新人限时礼遇
-- coupon_type: 1=代金券, 2=折扣券
-- ========================================

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (1, '新人专享满300减30', '新用户注册专属优惠券', 1, 30.00, 300.00, 10000, 856, 1234, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 1, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (2, '新人专享满500减50', '新用户注册专属优惠券', 1, 50.00, 500.00, 10000, 523, 856, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 2, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (3, '新人专享满800减80', '新用户注册专属优惠券', 1, 80.00, 800.00, 10000, 234, 523, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 3, NOW(), NOW());

-- ========================================
-- 品类专享优惠券（ID: 4-7）
-- 对应礼包2：品类专享福利包
-- ========================================

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (4, '美妆护肤满200减20', '美妆护肤品类专享优惠券', 1, 20.00, 200.00, 5000, 289, 345, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, 4, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (5, '时尚女装满300减30', '时尚女装品类专享优惠券', 1, 30.00, 300.00, 5000, 156, 289, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, 5, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (6, '居家生活满150减15', '居家生活品类专享优惠券', 1, 15.00, 150.00, 5000, 267, 456, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, 6, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, discount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (7, '数码家电9折优惠券', '数码家电品类折扣券', 2, 0.90, 500.00, 3000, 123, 234, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, 7, NOW(), NOW());

-- ========================================
-- 会员升级优惠券（ID: 8-12）
-- 对应礼包3：会员升级福利
-- ========================================

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (8, 'VIP专享满1000减100', '会员升级专属优惠券', 1, 100.00, 1000.00, 3000, 89, 123, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1, 8, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, discount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (9, '奢侈品专区8.8折', '会员升级专属折扣券', 2, 0.88, 2000.00, 2000, 67, 89, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1, 9, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (10, '全场通用满500减60', '会员升级专属优惠券', 1, 60.00, 500.00, 5000, 156, 267, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1, 10, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (11, '生日特权券满200减50', '会员生日专属优惠券', 1, 50.00, 200.00, 1000, 234, 456, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1, 11, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, discount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (12, '超级会员日全场9折', '超级会员日专属折扣券', 2, 0.90, 300.00, 10000, 1234, 2345, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1, 12, NOW(), NOW());

-- ========================================
-- 首次登录优惠券（ID: 13-14）
-- 对应礼包4：首次登录礼包
-- ========================================

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (13, '首单立减20元', '首次登录专属优惠券', 1, 20.00, 100.00, 0, 3421, 5678, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, 13, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, discount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (14, '首购全场9.5折', '首次登录专属折扣券', 2, 0.95, 50.00, 0, 2134, 3421, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, 14, NOW(), NOW());

-- ========================================
-- 额外通用优惠券（ID: 15-20）
-- ========================================

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (15, '周末狂欢满200减25', '周末促销活动优惠券', 1, 25.00, 200.00, 5000, 1000, 1234, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 15, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, discount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (16, '限时秒杀全场8折', '限时秒杀活动折扣券', 2, 0.80, 100.00, 3000, 1234, 2456, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), 1, 16, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (17, '拼团专享满100减10', '拼团活动专属优惠券', 1, 10.00, 100.00, 10000, 3456, 5678, NOW(), DATE_ADD(NOW(), INTERVAL 20 DAY), 1, 17, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (18, '品牌日专属满600减70', '品牌日促销优惠券', 1, 70.00, 600.00, 2000, 456, 678, NOW(), DATE_ADD(NOW(), INTERVAL 25 DAY), 1, 18, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, amount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (19, '超值满减满400减40', '超值满减活动优惠券', 1, 40.00, 400.00, 8000, 2345, 3456, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 19, NOW(), NOW());

INSERT INTO coupon (id, coupon_name, description, coupon_type, discount, min_amount, total_count, used_count, receive_count, start_time, end_time, status, sort_order, create_time, update_time) VALUES (20, '月末清仓全场7.5折', '月末清仓活动折扣券', 2, 0.75, 200.00, 5000, 1234, 2345, NOW(), DATE_ADD(NOW(), INTERVAL 10 DAY), 1, 20, NOW(), NOW());

SELECT id, coupon_name, description FROM coupon ORDER BY id;
