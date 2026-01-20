-- ========================================
-- 优惠券测试数据初始化
-- 说明：这些优惠券将被新人福利礼包引用
-- ========================================

USE mall_member;
SET NAMES utf8mb4;

-- 清空旧数据
TRUNCATE TABLE user_coupons;
TRUNCATE TABLE coupons;

-- ========================================
-- 新人福利专属优惠券（ID: 1-3）
-- 对应礼包1：银泰新人限时礼遇
-- ========================================

-- 1. 满300减30优惠券
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(1, '新人专享满300减30', 'CASH', 30.00, 300.00, 10000, 1234, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW());

-- 2. 满500减50优惠券
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(2, '新人专享满500减50', 'CASH', 50.00, 500.00, 10000, 856, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW());

-- 3. 满800减80优惠券
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(3, '新人专享满800减80', 'CASH', 80.00, 800.00, 10000, 523, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW());

-- ========================================
-- 品类专享优惠券（ID: 4-7）
-- 对应礼包2：品类专享福利包
-- ========================================

-- 4. 美妆护肤满200减20
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(4, '美妆护肤满200减20', 'CASH', 20.00, 200.00, 5000, 345, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, NOW());

-- 5. 时尚女装满300减30
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(5, '时尚女装满300减30', 'CASH', 30.00, 300.00, 5000, 289, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, NOW());

-- 6. 居家生活满150减15
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(6, '居家生活满150减15', 'CASH', 15.00, 150.00, 5000, 456, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, NOW());

-- 7. 数码家电9折优惠
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(7, '数码家电9折优惠券', 'DISCOUNT', 0.90, 500.00, 3000, 234, NOW(), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, NOW());

-- ========================================
-- 会员升级优惠券（ID: 8-12）
-- 对应礼包3：会员升级福利
-- ========================================

-- 8. VIP专享满1000减100
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(8, 'VIP专享满1000减100', 'CASH', 100.00, 1000.00, 3000, 123, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1, NOW());

-- 9. 奢侈品专区8.8折
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(9, '奢侈品专区8.8折', 'DISCOUNT', 0.88, 2000.00, 2000, 89, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1, NOW());

-- 10. 全场通用满500减60
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(10, '全场通用满500减60', 'CASH', 60.00, 500.00, 5000, 267, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1, NOW());

-- 11. 生日特权券满200减50
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(11, '生日特权券满200减50', 'CASH', 50.00, 200.00, 1000, 456, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1, NOW());

-- 12. 超级会员日9折券
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(12, '超级会员日全场9折', 'DISCOUNT', 0.90, 300.00, 10000, 2345, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1, NOW());

-- ========================================
-- 首次登录优惠券（ID: 13-14）
-- 对应礼包4：首次登录礼包
-- ========================================

-- 13. 首单立减20元
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(13, '首单立减20元', 'CASH', 20.00, 100.00, 0, 5678, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, NOW());

-- 14. 首购9.5折优惠
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(14, '首购全场9.5折', 'DISCOUNT', 0.95, 50.00, 0, 3421, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, NOW());

-- ========================================
-- 额外通用优惠券（ID: 15-20）
-- 供其他促销活动使用
-- ========================================

-- 15. 周末狂欢满200减25
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(15, '周末狂欢满200减25', 'CASH', 25.00, 200.00, 5000, 1234, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW());

-- 16. 限时秒杀8折券
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(16, '限时秒杀全场8折', 'DISCOUNT', 0.80, 100.00, 3000, 2456, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), 1, NOW());

-- 17. 拼团专享满100减10
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(17, '拼团专享满100减10', 'CASH', 10.00, 100.00, 10000, 5678, NOW(), DATE_ADD(NOW(), INTERVAL 20 DAY), 1, NOW());

-- 18. 品牌日专属满600减70
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(18, '品牌日专属满600减70', 'CASH', 70.00, 600.00, 2000, 678, NOW(), DATE_ADD(NOW(), INTERVAL 25 DAY), 1, NOW());

-- 19. 超值满减满400减40
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(19, '超值满减满400减40', 'CASH', 40.00, 400.00, 8000, 3456, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW());

-- 20. 月末清仓7.5折
INSERT INTO coupons 
(id, name, type, value, min_amount, total_count, used_count, start_time, end_time, status, created_at) 
VALUES 
(20, '月末清仓全场7.5折', 'DISCOUNT', 0.75, 200.00, 5000, 2345, NOW(), DATE_ADD(NOW(), INTERVAL 10 DAY), 1, NOW());

-- ========================================
-- 验证数据
-- ========================================

SELECT '========== 优惠券数据插入成功 ==========' AS info;

-- 查看所有优惠券
SELECT 
  id AS 'ID',
  name AS '优惠券名称',
  type AS '类型',
  CASE type
    WHEN 'CASH' THEN CONCAT('¥', value)
    WHEN 'DISCOUNT' THEN CONCAT(value * 10, '折')
    ELSE value
  END AS '优惠值',
  CONCAT('满', min_amount, '可用') AS '使用条件',
  total_count AS '发行总数',
  used_count AS '已使用',
  CASE status
    WHEN 1 THEN '有效'
    ELSE '无效'
  END AS '状态'
FROM coupons
ORDER BY id;

-- 统计信息
SELECT 
  COUNT(*) AS '优惠券总数',
  SUM(CASE WHEN type = 'CASH' THEN 1 ELSE 0 END) AS '代金券数量',
  SUM(CASE WHEN type = 'DISCOUNT' THEN 1 ELSE 0 END) AS '折扣券数量',
  SUM(total_count) AS '总发行量',
  SUM(used_count) AS '总使用量'
FROM coupons;

-- 新人福利礼包关联的优惠券
SELECT '========== 新人福利礼包关联的优惠券 ==========' AS info;

SELECT 
  '礼包1：银泰新人限时礼遇' AS '礼包名称',
  GROUP_CONCAT(name SEPARATOR ' | ') AS '包含优惠券'
FROM coupons
WHERE id IN (1, 2, 3);

SELECT 
  '礼包2：品类专享福利包' AS '礼包名称',
  GROUP_CONCAT(name SEPARATOR ' | ') AS '包含优惠券'
FROM coupons
WHERE id IN (4, 5, 6, 7);

SELECT 
  '礼包3：会员升级福利' AS '礼包名称',
  GROUP_CONCAT(name SEPARATOR ' | ') AS '包含优惠券'
FROM coupons
WHERE id IN (8, 9, 10, 11, 12);

SELECT 
  '礼包4：首次登录礼包' AS '礼包名称',
  GROUP_CONCAT(name SEPARATOR ' | ') AS '包含优惠券'
FROM coupons
WHERE id IN (13, 14);

SELECT '✅ 优惠券数据初始化完成！' AS 状态;
