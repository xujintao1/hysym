-- ==========================================
-- 重置会员服务表数据
-- 先清空，再插入测试数据
-- ==========================================

USE mall_member;

-- 1. 清空会员服务表
TRUNCATE TABLE member_service;

-- 2. 插入会员服务测试数据

-- ========== 惠员服务类 ==========

INSERT INTO member_service (name, description, cover_image, category, service_type, original_price, vip_price, service_location, service_time, booking_required, booking_phone, usage_count, sort_order, status) VALUES
('专属优惠券', '每月领取会员专属优惠券，享受更多折扣优惠', NULL, '惠员服务', 'free', 0.00, 0.00, '线上领取', '每月1日-月底', 0, '', 1234, 1, 1),
('生日礼遇', '生日当月享受特别折扣和精美礼品', NULL, '惠员服务', 'free', 0.00, 0.00, '全店通用', '生日当月', 0, '', 856, 2, 1),
('积分翻倍', '会员日消费积分翻倍，快速累积积分兑好礼', NULL, '惠员服务', 'free', 0.00, 0.00, '全店通用', '每月会员日', 0, '', 1567, 3, 1),
('新品优先购', '新品上市会员优先购买，抢先体验最新商品', NULL, '惠员服务', 'free', 0.00, 0.00, '全店通用', '新品上市期', 0, '', 923, 4, 1),
('免费停车', '会员购物满额即可享受免费停车服务', NULL, '惠员服务', 'free', 20.00, 0.00, '地下停车场', '营业时间内', 0, '', 1845, 5, 1),
('购物礼遇', '单笔消费满额即赠精美礼品，多买多送', NULL, '惠员服务', 'free', 0.00, 0.00, '全店通用', '全年', 0, '', 1456, 6, 1);

-- ========== 洗衣洗车类 ==========

INSERT INTO member_service (name, description, cover_image, category, service_type, original_price, vip_price, service_location, service_time, booking_required, booking_phone, usage_count, sort_order, status) VALUES
('洗衣服务', '会员专享洗衣优惠，品质保证，快速便捷', NULL, '洗衣洗车', 'paid', 50.00, 35.00, '3楼服务台', '10:00-20:00', 1, '0571-88888888', 423, 7, 1),
('精致洗鞋', '专业洗鞋护理，让你的鞋子焕然一新', NULL, '洗衣洗车', 'paid', 30.00, 20.00, '3楼服务台', '10:00-20:00', 1, '0571-88888888', 312, 8, 1),
('洗车服务', '会员专享洗车优惠，精洗内外，让爱车焕然一新', NULL, '洗衣洗车', 'paid', 80.00, 50.00, 'B2停车场', '9:00-21:00', 1, '0571-88889999', 689, 9, 1),
('奢侈品护理', '奢侈品包包、皮具专业护理保养服务', NULL, '洗衣洗车', 'paid', 200.00, 150.00, '3楼服务台', '10:00-20:00', 1, '0571-88888888', 156, 10, 1);

-- ========== 美容美发类 ==========

INSERT INTO member_service (name, description, cover_image, category, service_type, original_price, vip_price, service_location, service_time, booking_required, booking_phone, usage_count, sort_order, status) VALUES
('美发造型', '专业发型师设计，会员享受优惠价格', NULL, '美容美发', 'paid', 200.00, 150.00, '4楼美发沙龙', '10:00-21:00', 1, '0571-88887777', 534, 11, 1),
('美甲服务', '时尚美甲设计，会员专享优惠套餐', NULL, '美容美发', 'paid', 150.00, 100.00, '4楼美甲店', '10:00-21:00', 1, '0571-88887777', 445, 12, 1),
('SPA护理', '放松身心的SPA护理服务，会员专享折扣', NULL, '美容美发', 'paid', 500.00, 350.00, '5楼SPA馆', '10:00-22:00', 1, '0571-88886666', 278, 13, 1);

-- ========== 餐饮服务类 ==========

INSERT INTO member_service (name, description, cover_image, category, service_type, original_price, vip_price, service_location, service_time, booking_required, booking_phone, usage_count, sort_order, status) VALUES
('餐饮折扣', '会员在指定餐厅用餐享受8.5折优惠', NULL, '餐饮服务', 'free', 0.00, 0.00, '5-6楼餐饮区', '全天', 0, '', 1823, 14, 1),
('下午茶套餐', '会员专享下午茶套餐，精致点心配好茶', NULL, '餐饮服务', 'paid', 98.00, 68.00, '5楼咖啡厅', '14:00-17:00', 1, '0571-88885555', 567, 15, 1);

-- ========== 儿童服务类 ==========

INSERT INTO member_service (name, description, cover_image, category, service_type, original_price, vip_price, service_location, service_time, booking_required, booking_phone, usage_count, sort_order, status) VALUES
('儿童乐园', '儿童游乐场所，会员儿童免费玩2小时', NULL, '儿童服务', 'free', 50.00, 0.00, '6楼儿童乐园', '10:00-20:00', 0, '', 892, 16, 1),
('儿童摄影', '专业儿童摄影服务，会员享受套餐优惠', NULL, '儿童服务', 'paid', 599.00, 399.00, '6楼摄影工作室', '10:00-18:00', 1, '0571-88884444', 234, 17, 1);

-- ========== 其他服务类 ==========

INSERT INTO member_service (name, description, cover_image, category, service_type, original_price, vip_price, service_location, service_time, booking_required, booking_phone, usage_count, sort_order, status) VALUES
('寄存服务', '会员免费寄存购物袋和随身物品', NULL, '其他服务', 'free', 10.00, 0.00, '1楼服务台', '营业时间内', 0, '', 1678, 18, 1),
('礼品包装', '会员购物免费提供精美礼品包装服务', NULL, '其他服务', 'free', 20.00, 0.00, '各楼层服务台', '营业时间内', 0, '', 945, 19, 1),
('快递服务', '会员购物可享受商品免费配送到家服务', NULL, '其他服务', 'free', 30.00, 0.00, '全店', '全天', 0, '', 1234, 20, 1);

-- 3. 查看插入结果
SELECT 
    id,
    name AS '服务名称',
    category AS '分类',
    CASE 
        WHEN service_type = 'free' THEN '免费'
        WHEN service_type = 'paid' THEN '付费'
    END AS '类型',
    CASE 
        WHEN service_type = 'free' THEN '免费'
        ELSE CONCAT('¥', vip_price)
    END AS '会员价',
    CASE 
        WHEN booking_required = 1 THEN '需预约'
        ELSE '无需预约'
    END AS '预约',
    usage_count AS '使用次数',
    status AS '状态'
FROM member_service
ORDER BY sort_order;

-- 4. 按分类统计
SELECT 
    category AS '分类',
    COUNT(*) AS '数量',
    SUM(CASE WHEN service_type = 'free' THEN 1 ELSE 0 END) AS '免费服务',
    SUM(CASE WHEN service_type = 'paid' THEN 1 ELSE 0 END) AS '付费服务'
FROM member_service
GROUP BY category
ORDER BY MIN(sort_order);

-- 完成提示
SELECT '✅ 会员服务数据重置完成！共插入 20 条数据' AS 'Status';
