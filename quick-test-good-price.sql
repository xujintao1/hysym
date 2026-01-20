-- 喵街好价 - 快速测试数据
-- 生成时间: 2024-11-18
-- 用途: 快速验证功能，包含10条精选数据

USE mall_member;

-- 清空旧数据（如需要）
-- DELETE FROM good_price;

-- 插入测试数据（10条精选商品）
INSERT INTO good_price (
    product_id, product_name, product_image,
    original_price, current_price, discount_rate,
    promotion_type, promotion_label,
    stock, total_sold,
    is_recommend, is_hot, is_new,
    sort_order, start_time, end_time, status
) VALUES
-- Nike运动鞋系列
(1, 'Nike Air Max 270 男子运动鞋', 'https://picsum.photos/400/400?random=1',
 999, 699, 0.70, 'flash', '限时秒杀', 150, 89, 1, 1, 0, 1,
 '2024-11-18 00:00:00', '2024-11-25 23:59:59', 1),

(2, 'Nike React 女子跑步鞋', 'https://picsum.photos/400/400?random=2',
 799, 559, 0.70, 'normal', '新品上市', 200, 45, 1, 0, 1, 2,
 '2024-11-18 00:00:00', '2024-11-30 23:59:59', 1),

-- Adidas运动装备
(3, 'Adidas 三叶草经典卫衣', 'https://picsum.photos/400/400?random=3',
 599, 419, 0.70, 'discount', '限时折扣', 300, 156, 1, 1, 0, 3,
 '2024-11-18 00:00:00', '2024-11-25 23:59:59', 1),

(4, 'Adidas 运动长裤 男款', 'https://picsum.photos/400/400?random=4',
 399, 279, 0.70, 'group', '拼团优惠', 400, 234, 0, 1, 0, 4,
 '2024-11-18 00:00:00', '2024-11-28 23:59:59', 1),

-- ELLASSAY时尚女装
(5, 'ELLASSAY 羊绒大衣 女款', 'https://picsum.photos/400/400?random=5',
 2999, 1999, 0.67, 'normal', '品质推荐', 50, 23, 1, 0, 0, 5,
 '2024-11-18 00:00:00', '2024-12-18 23:59:59', 1),

(6, 'ELLASSAY 真丝连衣裙', 'https://picsum.photos/400/400?random=6',
 1599, 1119, 0.70, 'flash', '热卖爆款', 80, 67, 1, 1, 0, 6,
 '2024-11-18 00:00:00', '2024-11-25 23:59:59', 1),

-- ZARA快时尚
(7, 'ZARA 修身西装外套 女', 'https://picsum.photos/400/400?random=7',
 799, 559, 0.70, 'discount', '季末清仓', 120, 89, 0, 1, 0, 7,
 '2024-11-18 00:00:00', '2024-11-30 23:59:59', 1),

(8, 'ZARA 牛仔裤 男款', 'https://picsum.photos/400/400?random=8',
 399, 279, 0.70, 'normal', '超值优惠', 250, 145, 0, 0, 0, 8,
 '2024-11-18 00:00:00', '2024-12-01 23:59:59', 1),

-- Uniqlo优衣库
(9, 'Uniqlo 羽绒服 轻便款', 'https://picsum.photos/400/400?random=9',
 699, 489, 0.70, 'group', '拼团特惠', 500, 312, 1, 1, 0, 9,
 '2024-11-18 00:00:00', '2024-11-30 23:59:59', 1),

(10, 'Uniqlo 基础款T恤 3件装', 'https://picsum.photos/400/400?random=10',
 199, 139, 0.70, 'normal', '限时特惠', 800, 456, 0, 1, 0, 10,
 '2024-11-18 00:00:00', '2024-12-25 23:59:59', 1);

-- 验证数据
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS online_count,
    SUM(CASE WHEN is_recommend = 1 THEN 1 ELSE 0 END) AS recommend_count,
    SUM(CASE WHEN is_hot = 1 THEN 1 ELSE 0 END) AS hot_count,
    SUM(total_sold) AS total_sales
FROM good_price;

-- 按促销类型统计
SELECT 
    promotion_type,
    COUNT(*) AS count,
    AVG(discount_rate) AS avg_discount
FROM good_price
GROUP BY promotion_type;

-- 显示最新添加的商品
SELECT id, product_name, original_price, current_price, promotion_label, status
FROM good_price
ORDER BY id DESC
LIMIT 10;
