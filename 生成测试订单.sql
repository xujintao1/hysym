-- 生成测试订单数据
USE mall_member;

-- 待支付订单
INSERT INTO `order` (order_no, user_id, shop_id, total_amount, pay_amount, order_status, pay_status, 
                     receiver_name, receiver_phone, receiver_address, create_time, update_time)
VALUES 
('ORD202511170001', 1, 1, 299.00, 299.00, 1, 0, '张三', '13800138001', '北京市朝阳区xxx路', NOW(), NOW()),
('ORD202511170002', 2, 1, 599.00, 599.00, 1, 0, '李四', '13800138002', '上海市浦东新区xxx路', NOW(), NOW());

-- 已支付订单（使用 payment_type 而不是 pay_method）
INSERT INTO `order` (order_no, user_id, shop_id, total_amount, pay_amount, order_status, pay_status, payment_type, pay_time,
                     receiver_name, receiver_phone, receiver_address, create_time, update_time)
VALUES 
('ORD202511170003', 1, 1, 899.00, 899.00, 2, 1, 1, NOW(), '张三', '13800138001', '北京市朝阳区xxx路', NOW(), NOW()),
('ORD202511170004', 3, 1, 399.00, 399.00, 2, 1, 2, NOW(), '王五', '13800138003', '广州市天河区xxx路', NOW(), NOW());

-- 已发货订单（使用 delivery_time 而不是 deliver_time）
INSERT INTO `order` (order_no, user_id, shop_id, total_amount, pay_amount, order_status, pay_status, payment_type, pay_time, delivery_time,
                     logistics_company, logistics_no, receiver_name, receiver_phone, receiver_address, create_time, update_time)
VALUES 
('ORD202511160001', 2, 1, 599.00, 599.00, 3, 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), 
 '顺丰速运', 'SF1234567890', '李四', '13800138002', '上海市浦东新区xxx路', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW());

-- 已完成订单
INSERT INTO `order` (order_no, user_id, shop_id, total_amount, pay_amount, order_status, pay_status, payment_type, pay_time, delivery_time, finish_time,
                     logistics_company, logistics_no, receiver_name, receiver_phone, receiver_address, create_time, update_time)
VALUES 
('ORD202511150001', 1, 1, 899.00, 899.00, 4, 1, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY),
 '顺丰速运', 'SF9999888877', '张三', '13800138001', '北京市朝阳区xxx路', DATE_SUB(NOW(), INTERVAL 6 DAY), NOW());

-- 验证
SELECT COUNT(*) AS '新增订单数' FROM `order` WHERE DATE(create_time) = CURDATE();
