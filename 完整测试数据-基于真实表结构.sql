-- ========================================
-- 商贸城会员系统 - 完整测试数据
-- 基于Docker中MySQL的真实表结构
-- 创建时间: 2025-11-17
-- ========================================

USE mall_member;

-- ========================================
-- 1. 会员等级数据 (member_levels表)
-- 字段: id, name, min_points, discount, description, created_at
-- ========================================

INSERT INTO member_levels (name, min_points, discount, description, created_at) VALUES
('普通会员', 0, 1.00, '新注册用户默认等级，无折扣', NOW()),
('银卡会员', 1000, 0.95, '累计消费满1000元升级，享受9.5折优惠', NOW()),
('金卡会员', 5000, 0.90, '累计消费满5000元升级，享受9折优惠', NOW()),
('钻石会员', 10000, 0.85, '累计消费满10000元升级，享受8.5折优惠，专属客服', NOW());

-- ========================================
-- 2. 用户数据 (users表)
-- 字段: username, password, nickname, avatar, phone, email, balance, points, status, created_at, updated_at
-- 密码: 统一使用 "123456" 的BCrypt加密值
-- ========================================

INSERT INTO users (username, password, nickname, avatar, phone, email, balance, points, status, created_at, updated_at) VALUES
('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhangsan', '13800138001', 'zhangsan@example.com', 500.00, 12500, 1, NOW(), NOW()),
('lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', 'https://api.dicebear.com/7.x/avataaars/svg?seed=lisi', '13900139002', 'lisi@example.com', 300.00, 8300, 1, NOW(), NOW()),
('wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王五', 'https://api.dicebear.com/7.x/avataaars/svg?seed=wangwu', '13700137003', 'wangwu@example.com', 150.00, 6800, 1, NOW(), NOW()),
('zhaoliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵六', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhaoliu', '13600136004', 'zhaoliu@example.com', 80.00, 2500, 1, NOW(), NOW()),
('sunqi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '孙七', 'https://api.dicebear.com/7.x/avataaars/svg?seed=sunqi', '13500135005', 'sunqi@example.com', 50.00, 1800, 1, NOW(), NOW()),
('zhouba', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '周八', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhouba', '13400134006', 'zhouba@example.com', 20.00, 350, 1, NOW(), NOW()),
('wujiu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '吴九', 'https://api.dicebear.com/7.x/avataaars/svg?seed=wujiu', '13300133007', 'wujiu@example.com', 10.00, 180, 1, NOW(), NOW()),
('zhengshi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '郑十', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhengshi', '13200132008', 'zhengshi@example.com', 400.00, 7500, 1, NOW(), NOW()),
('chenyi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '陈一', 'https://api.dicebear.com/7.x/avataaars/svg?seed=chenyi', '13100131009', 'chenyi@example.com', 200.00, 3200, 1, NOW(), NOW()),
('liuer', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '刘二', 'https://api.dicebear.com/7.x/avataaars/svg?seed=liuer', '13000130010', 'liuer@example.com', 5.00, 100, 1, NOW(), NOW());

-- ========================================
-- 3. 用户地址数据 (user_address表)
-- 字段: user_id, receiver_name, receiver_phone, province, city, district, detail_address, postal_code, is_default, tag, create_time, update_time
-- ========================================

INSERT INTO user_address (user_id, receiver_name, receiver_phone, province, city, district, detail_address, postal_code, is_default, tag, create_time, update_time) VALUES
(1, '张三', '13800138001', '浙江省', '杭州市', '西湖区', '文三路123号阳光小区3栋202室', '310013', 1, '家', NOW(), NOW()),
(1, '张三', '13800138001', '浙江省', '杭州市', '滨江区', '江南大道188号科技园A座10楼', '310051', 0, '公司', NOW(), NOW()),
(2, '李四', '13900139002', '江苏省', '苏州市', '姑苏区', '观前街88号', '215000', 1, '家', NOW(), NOW()),
(2, '李四', '13900139002', '江苏省', '苏州市', '工业园区', '星港街168号创业大厦', '215000', 0, '公司', NOW(), NOW()),
(3, '王五', '13700137003', '上海市', '浦东新区', '陆家嘴', '世纪大道1000号环球金融中心', '200120', 1, '家', NOW(), NOW()),
(4, '赵六', '13600136004', '广东省', '深圳市', '南山区', '科技园南区深圳湾科技生态园', '518000', 1, '家', NOW(), NOW()),
(5, '孙七', '13500135005', '北京市', '朝阳区', '三里屯', '工体北路8号三里屯SOHO', '100000', 1, '家', NOW(), NOW()),
(6, '周八', '13400134006', '四川省', '成都市', '武侯区', '天府大道999号', '610000', 1, '家', NOW(), NOW()),
(7, '吴九', '13300133007', '湖北省', '武汉市', '武昌区', '中南路18号', '430000', 1, '家', NOW(), NOW()),
(8, '郑十', '13200132008', '浙江省', '杭州市', '拱墅区', '莫干山路200号', '310011', 1, '家', NOW(), NOW());

-- ========================================
-- 4. 积分记录数据 (points_record表)
-- 字段: user_id, points, type, rule_type, source, order_id, expire_time, status, remark, create_time
-- type: 1-增加, 2-减少
-- ========================================

-- 张三的积分记录
INSERT INTO points_record (user_id, points, type, rule_type, source, order_id, expire_time, status, remark, create_time) VALUES
(1, 100, 1, 'REGISTER', 'system', NULL, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '新用户注册奖励', DATE_SUB(NOW(), INTERVAL 30 DAY)),
(1, 5, 1, 'SIGN_IN', 'daily', NULL, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '每日签到', DATE_SUB(NOW(), INTERVAL 29 DAY)),
(1, 500, 1, 'CONSUME', 'order', 1, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '订单消费获得积分', DATE_SUB(NOW(), INTERVAL 28 DAY)),
(1, 10, 1, 'REVIEW', 'product', 1, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '商品评价奖励', DATE_SUB(NOW(), INTERVAL 27 DAY)),
(1, 300, 1, 'CONSUME', 'order', 2, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '订单消费获得积分', DATE_SUB(NOW(), INTERVAL 25 DAY)),
(1, -50, 2, 'EXCHANGE', 'coupon', NULL, NULL, 1, '积分兑换优惠券', DATE_SUB(NOW(), INTERVAL 24 DAY)),
(1, 5, 1, 'SIGN_IN', 'daily', NULL, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '每日签到', DATE_SUB(NOW(), INTERVAL 23 DAY)),
(1, 30, 1, 'SIGN_IN', 'daily', NULL, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '连续签到7天奖励', DATE_SUB(NOW(), INTERVAL 19 DAY)),
(1, 800, 1, 'CONSUME', 'order', 3, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '订单消费获得积分', DATE_SUB(NOW(), INTERVAL 15 DAY)),
(1, 3, 1, 'SHARE', 'product', NULL, DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, '分享商品奖励', DATE_SUB(NOW(), INTERVAL 10 DAY));

-- 李四的积分记录
INSERT INTO points_record (user_id, points, type, rule_type, source, remark, create_time) VALUES
(2, 100, 1, 'REGISTER', 'system', '新用户注册奖励', DATE_SUB(NOW(), INTERVAL 25 DAY)),
(2, 400, 1, 'CONSUME', 'order', '订单消费获得积分', DATE_SUB(NOW(), INTERVAL 23 DAY)),
(2, 5, 1, 'SIGN_IN', 'daily', '每日签到', DATE_SUB(NOW(), INTERVAL 22 DAY)),
(2, 300, 1, 'CONSUME', 'order', '订单消费获得积分', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(2, 10, 1, 'REVIEW', 'product', '商品评价奖励', DATE_SUB(NOW(), INTERVAL 18 DAY));

-- 其他用户的签到记录
INSERT INTO points_record (user_id, points, type, rule_type, source, remark, create_time) VALUES
(3, 5, 1, 'SIGN_IN', 'daily', '每日签到', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 5, 1, 'SIGN_IN', 'daily', '每日签到', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 5, 1, 'SIGN_IN', 'daily', '每日签到', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(6, 5, 1, 'SIGN_IN', 'daily', '每日签到', NOW()),
(7, 5, 1, 'SIGN_IN', 'daily', '每日签到', NOW()),
(8, 5, 1, 'SIGN_IN', 'daily', '每日签到', NOW()),
(9, 5, 1, 'SIGN_IN', 'daily', '每日签到', NOW()),
(10, 5, 1, 'SIGN_IN', 'daily', '每日签到', NOW());

-- ========================================
-- 5. 轮播图数据 (banner表)
-- 查询banner表的字段结构
-- ========================================

-- ========================================
-- 验证插入的数据
-- ========================================

SELECT '✅ 测试数据插入完成！' AS status;
SELECT '会员等级' AS 表名, COUNT(*) AS 数量 FROM member_levels
UNION ALL SELECT '用户', COUNT(*) FROM users
UNION ALL SELECT '用户地址', COUNT(*) FROM user_address
UNION ALL SELECT '积分记录', COUNT(*) FROM points_record;

-- ========================================
-- 查看插入的数据
-- ========================================

SELECT '--- 会员等级列表 ---' AS info;
SELECT id, name, min_points, discount, description FROM member_levels;

SELECT '--- 用户列表（显示前5个） ---' AS info;
SELECT id, username, nickname, phone, balance, points, status FROM users LIMIT 5;

SELECT '--- 用户地址（显示前5个） ---' AS info;
SELECT id, user_id, receiver_name, province, city, district, is_default FROM user_address LIMIT 5;

SELECT '--- 积分记录（显示前10条） ---' AS info;
SELECT id, user_id, points, type, rule_type, source, remark, create_time FROM points_record ORDER BY create_time DESC LIMIT 10;
