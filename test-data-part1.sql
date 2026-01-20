-- ========================================
-- 商贸城会员系统 - 测试数据 Part 1
-- 基础数据：会员、商品、分类、品牌
-- ========================================

USE mall_member;

-- ========================================
-- 1. 会员等级数据
-- ========================================
INSERT INTO member_levels (level_name, level_value, min_points, max_points, discount_rate, point_ratio, created_at, updated_at) VALUES
('普通会员', 0, 0, 999, 1.00, 1.0, NOW(), NOW()),
('银卡会员', 1, 1000, 4999, 0.95, 1.2, NOW(), NOW()),
('金卡会员', 2, 5000, 9999, 0.90, 1.5, NOW(), NOW()),
('钻石会员', 3, 10000, 999999, 0.85, 2.0, NOW(), NOW());

-- ========================================
-- 2. 会员用户数据（10个测试用户）
-- ========================================
INSERT INTO member_user (username, phone, nickname, avatar, level_id, balance, points, total_spent, order_count, status, created_at, updated_at) VALUES
('user001', '13800138001', '张三', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user001', 3, 500.00, 12500, 15000.00, 45, 1, NOW(), NOW()),
('user002', '13900139002', '李四', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user002', 2, 300.00, 8300, 8000.00, 28, 1, NOW(), NOW()),
('user003', '13700137003', '王五', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user003', 2, 150.00, 6800, 6500.00, 22, 1, NOW(), NOW()),
('user004', '13600136004', '赵六', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user004', 1, 80.00, 2500, 2800.00, 12, 1, NOW(), NOW()),
('user005', '13500135005', '孙七', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user005', 1, 50.00, 1800, 1200.00, 8, 1, NOW(), NOW()),
('user006', '13400134006', '周八', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user006', 0, 20.00, 350, 500.00, 3, 1, NOW(), NOW()),
('user007', '13300133007', '吴九', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user007', 0, 10.00, 180, 200.00, 2, 1, NOW(), NOW()),
('user008', '13200132008', '郑十', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user008', 2, 400.00, 7500, 7200.00, 25, 1, NOW(), NOW()),
('user009', '13100131009', '陈一', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user009', 1, 200.00, 3200, 3500.00, 15, 1, NOW(), NOW()),
('user010', '13000130010', '刘二', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user010', 0, 5.00, 100, 150.00, 1, 1, NOW(), NOW());

-- ========================================
-- 3. 用户地址数据
-- ========================================
INSERT INTO user_address (user_id, receiver_name, receiver_phone, province, city, district, detail_address, postal_code, is_default, tag, create_time, update_time) VALUES
(1, '张三', '13800138001', '浙江省', '杭州市', '西湖区', '文三路xxx号xxx小区xx栋xxx室', '310013', 1, '家', NOW(), NOW()),
(1, '张三', '13800138001', '浙江省', '杭州市', '滨江区', '江南大道xxx号xxx大厦xxx室', '310051', 0, '公司', NOW(), NOW()),
(2, '李四', '13900139002', '江苏省', '苏州市', '姑苏区', '观前街xxx号', '215000', 1, '家', NOW(), NOW()),
(3, '王五', '13700137003', '上海市', '浦东新区', '陆家嘴', '世纪大道xxx号', '200120', 1, '家', NOW(), NOW()),
(4, '赵六', '13600136004', '广东省', '深圳市', '南山区', '科技园xxx路xxx号', '518000', 1, '家', NOW(), NOW());

-- ========================================
-- 4. 商品分类数据
-- ========================================
INSERT INTO categories (name, parent_id, icon, sort_order, is_show, created_at, updated_at) VALUES
('服装', NULL, 'icon-clothes', 1, 1, NOW(), NOW()),
('美妆', NULL, 'icon-beauty', 2, 1, NOW(), NOW()),
('食品', NULL, 'icon-food', 3, 1, NOW(), NOW()),
('家居', NULL, 'icon-home', 4, 1, NOW(), NOW()),
('运动', NULL, 'icon-sports', 5, 1, NOW(), NOW());

-- ========================================
-- 5. 品牌数据
-- ========================================
INSERT INTO brand (name, logo, description, is_featured, status, created_at, updated_at) VALUES
('迪奥', 'https://cdn.example.com/brands/dior.jpg', '国际奢侈品牌', 1, 1, NOW(), NOW()),
('耐克', 'https://cdn.example.com/brands/nike.jpg', '全球运动品牌', 1, 1, NOW(), NOW()),
('优衣库', 'https://cdn.example.com/brands/uniqlo.jpg', '日系快时尚', 1, 1, NOW(), NOW());

SELECT '✅ Part 1 数据插入完成！' AS status;
