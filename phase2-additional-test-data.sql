-- ============================================
-- 第二阶段：额外测试数据
-- ============================================

USE mall_member;

-- 清空现有数据（如果需要重新插入）
-- TRUNCATE TABLE newbie_package;
-- TRUNCATE TABLE flash_sale;
-- TRUNCATE TABLE store_service;

-- ============================================
-- 新人福利礼包（更多测试数据）
-- ============================================

INSERT INTO `newbie_package` (`name`, `description`, `cover_image`, `coupon_ids`, `valid_days`, `receive_condition`, `total_limit`, `user_limit`, `receive_count`, `use_count`, `status`, `sort_order`) VALUES
('新人大礼包', '注册即送，包含满减券、折扣券、运费券', 'https://via.placeholder.com/400x200/667eea/ffffff?text=新人大礼包', '1,2,3', 7, 'new_user', 10000, 1, 1234, 856, 1, 10),
('首单特惠包', '首次下单立减50元，限时福利', 'https://via.placeholder.com/400x200/43e97b/ffffff?text=首单特惠', '4,5', 15, 'first_order', 5000, 1, 856, 623, 1, 9),
('会员专享礼包', '升级会员即可领取超值礼包', 'https://via.placeholder.com/400x200/fa709a/ffffff?text=会员专享', '6,7,8', 30, 'vip_user', 0, 1, 456, 298, 1, 8),
('生日特惠券包', '生日当月专属福利券', 'https://via.placeholder.com/400x200/4facfe/ffffff?text=生日福利', '9,10', 30, 'birthday', 0, 1, 234, 145, 1, 7),
('复购奖励包', '老用户回归专属礼包', 'https://via.placeholder.com/400x200/f093fb/ffffff?text=复购奖励', '11,12,13', 15, 'return_user', 3000, 1, 567, 389, 1, 6);

-- ============================================
-- 限时特价商品（更多测试数据）
-- ============================================

INSERT INTO `flash_sale` (`product_id`, `product_name`, `product_image`, `original_price`, `activity_price`, `stock_limit`, `user_limit`, `sold_count`, `start_time`, `end_time`, `status`, `sort_order`) VALUES
(1, '豆豆鸭冰糖过滤网', 'https://via.placeholder.com/200x200/ff6b6b/ffffff?text=豆豆鸭', 35.60, 16.80, 100, 2, 45, '2025-11-17 00:00:00', '2025-12-31 23:59:59', 1, 10),
(2, '滑鼠印花马桶套', 'https://via.placeholder.com/200x200/4ecdc4/ffffff?text=马桶套', 49.90, 19.90, 50, 1, 32, '2025-11-17 00:00:00', '2025-12-31 23:59:59', 1, 9),
(3, '滴滴溶沫洗手液', 'https://via.placeholder.com/200x200/ff9a9e/ffffff?text=洗手液', 59.90, 29.90, 200, 3, 87, '2025-11-17 00:00:00', '2025-12-31 23:59:59', 1, 8),
(4, '迪士尼充电宝20000mAh', 'https://via.placeholder.com/200x200/667eea/ffffff?text=充电宝', 129.00, 99.00, 150, 2, 126, '2025-11-17 10:00:00', '2025-11-30 23:59:59', 1, 7),
(5, '小米手环6 NFC版', 'https://via.placeholder.com/200x200/f093fb/ffffff?text=手环', 249.00, 229.00, 80, 1, 68, '2025-11-18 00:00:00', '2025-11-25 23:59:59', 1, 6),
(6, '韩国蜂蜜柚子茶1kg', 'https://via.placeholder.com/200x200/4facfe/ffffff?text=柚子茶', 45.00, 29.90, 300, 5, 234, '2025-11-17 00:00:00', '2025-12-31 23:59:59', 1, 5),
(7, '日式陶瓷餐具套装', 'https://via.placeholder.com/200x200/43e97b/ffffff?text=餐具', 128.00, 89.90, 60, 1, 45, '2025-11-20 00:00:00', '2025-12-15 23:59:59', 1, 4),
(8, 'FILA斐乐童鞋', 'https://via.placeholder.com/200x200/fa709a/ffffff?text=童鞋', 640.00, 224.00, 40, 1, 28, '2025-11-17 00:00:00', '2025-11-30 23:59:59', 1, 3),
(9, '施华洛世奇耳环', 'https://via.placeholder.com/200x200/ffecd2/ffffff?text=耳环', 459.00, 359.00, 20, 1, 15, '2025-11-22 00:00:00', '2025-12-05 23:59:59', 0, 2),
(10, '无印良品收纳盒套装', 'https://via.placeholder.com/200x200/a8edea/ffffff?text=收纳盒', 89.00, 59.00, 120, 3, 89, '2025-11-17 00:00:00', '2025-12-31 23:59:59', 1, 1);

-- ============================================
-- 门店服务（完整10个服务）
-- ============================================

INSERT INTO `store_service` (`name`, `tag`, `icon`, `bg_color`, `link_type`, `link_target`, `description`, `click_count`, `status`, `sort_order`) VALUES
('专享好物', '专享好物种草', 'https://via.placeholder.com/80x80/ff6b6b/ffffff?text=🎁', 'linear-gradient(135deg, #ff6b6b 0%, #ff8787 100%)', 'page', '/pages/special/index', '发现更多好物推荐', 123, 1, 1),
('独享券', '小程序独享券', 'https://via.placeholder.com/80x80/4ecdc4/ffffff?text=🎫', 'linear-gradient(135deg, #4ecdc4 0%, #63d471 100%)', 'page', '/pages/coupon/index', '领取专属优惠券', 98, 1, 2),
('美丽邂逅', '一次美丽邂逅', 'https://via.placeholder.com/80x80/ff9a9e/ffffff?text=💄', 'linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)', 'page', '/pages/beauty/index', '美妆护肤专区', 156, 1, 3),
('美食咖啡', '打卡美食咖啡厅', 'https://via.placeholder.com/80x80/ffecd2/ffffff?text=☕', 'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)', 'page', '/pages/food/index', '探索美食天地', 89, 1, 4),
('爱推荐', '商品爱推荐之夜', 'https://via.placeholder.com/80x80/667eea/ffffff?text=❤️', 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', 'page', '/pages/recommend/index', '每日精选推荐', 234, 1, 5),
('寻香城材', '寻香城材专区', 'https://via.placeholder.com/80x80/f093fb/ffffff?text=🌸', 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', 'page', '/pages/fragrance/index', '香氛香水专区', 67, 1, 6),
('体验营', '文化体验训练营', 'https://via.placeholder.com/80x80/4facfe/ffffff?text=🎨', 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', 'page', '/pages/culture/index', '文化活动体验', 45, 1, 7),
('美妆作坊', '企业美妆相作坊', 'https://via.placeholder.com/80x80/43e97b/ffffff?text=💅', 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', 'page', '/pages/makeup/index', '专业美妆教学', 78, 1, 8),
('美妆超值', '真实美妆超3元', 'https://via.placeholder.com/80x80/fa709a/ffffff?text=💰', 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)', 'page', '/pages/deal/index', '超值美妆特惠', 112, 1, 9),
('肌时心', '肌时心美妆3分钟', 'https://via.placeholder.com/80x80/a8edea/ffffff?text=✨', 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)', 'page', '/pages/skincare/index', '3分钟护肤攻略', 92, 1, 10);

-- ============================================
-- 查看插入结果
-- ============================================

SELECT '=== 新人礼包 ===' as '数据类型';
SELECT id, name, description, valid_days, receive_count, use_count, status FROM newbie_package ORDER BY sort_order DESC;

SELECT '=== 限时特价 ===' as '数据类型';
SELECT id, product_name, original_price, activity_price, stock_limit, sold_count, status FROM flash_sale ORDER BY sort_order DESC;

SELECT '=== 门店服务 ===' as '数据类型';
SELECT id, name, tag, click_count, status, sort_order FROM store_service ORDER BY sort_order;

SELECT '=== 数据统计 ===' as '统计信息';
SELECT 
    (SELECT COUNT(*) FROM newbie_package) as '新人礼包数',
    (SELECT COUNT(*) FROM flash_sale) as '限时特价数',
    (SELECT COUNT(*) FROM store_service) as '门店服务数',
    (SELECT SUM(receive_count) FROM newbie_package) as '累计领取数',
    (SELECT SUM(sold_count) FROM flash_sale) as '累计销售数',
    (SELECT SUM(click_count) FROM store_service) as '累计点击数';
