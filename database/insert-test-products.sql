-- 插入测试商品数据（用于订单测试）

-- 清空现有测试数据（可选）
-- DELETE FROM product WHERE id < 100;

-- 插入测试商品
INSERT INTO product (id, name, category_id, brand_id, price, original_price, stock, sales, status, 
                     main_image, description, create_time, update_time) 
VALUES
(1, '潮流T恤', 1, 1, 99.00, 199.00, 999, 1234, 1, 
 'https://via.placeholder.com/300x300/FF6B6B/FFFFFF?text=T-Shirt', 
 '时尚潮流T恤，舒适透气', NOW(), NOW()),
 
(2, '休闲牛仔裤', 1, 1, 199.00, 399.00, 888, 567, 1, 
 'https://via.placeholder.com/300x300/4ECDC4/FFFFFF?text=Jeans', 
 '经典休闲牛仔裤，百搭必备', NOW(), NOW()),
 
(3, '运动鞋', 2, 2, 299.00, 599.00, 666, 890, 1, 
 'https://via.placeholder.com/300x300/95E1D3/FFFFFF?text=Shoes', 
 '轻便舒适运动鞋，适合日常穿着', NOW(), NOW()),
 
(4, '双肩背包', 3, 3, 159.00, 299.00, 555, 432, 1, 
 'https://via.placeholder.com/300x300/F38181/FFFFFF?text=Backpack', 
 '大容量双肩背包，商务休闲两用', NOW(), NOW()),
 
(5, '时尚手表', 4, 4, 399.00, 799.00, 333, 210, 1, 
 'https://via.placeholder.com/300x300/AA96DA/FFFFFF?text=Watch', 
 '精致时尚手表，品质保证', NOW(), NOW()),

(6, '无线耳机', 5, 5, 199.00, 399.00, 777, 654, 1, 
 'https://via.placeholder.com/300x300/FCBAD3/FFFFFF?text=Earphone', 
 '蓝牙5.0无线耳机，音质清晰', NOW(), NOW()),

(7, '智能手环', 5, 5, 149.00, 299.00, 888, 543, 1, 
 'https://via.placeholder.com/300x300/A8D8EA/FFFFFF?text=Band', 
 '智能运动手环，健康监测', NOW(), NOW()),

(8, '保温杯', 6, 6, 79.00, 159.00, 999, 876, 1, 
 'https://via.placeholder.com/300x300/FFE5B4/FFFFFF?text=Cup', 
 '不锈钢保温杯，保温保冷', NOW(), NOW()),

(9, '太阳镜', 4, 4, 129.00, 259.00, 666, 321, 1, 
 'https://via.placeholder.com/300x300/D4A5A5/FFFFFF?text=Glasses', 
 '时尚太阳镜，UV防护', NOW(), NOW()),

(10, '围巾', 1, 1, 89.00, 179.00, 555, 234, 1, 
 'https://via.placeholder.com/300x300/FFAAA5/FFFFFF?text=Scarf', 
 '羊毛围巾，柔软保暖', NOW(), NOW())

ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    price = VALUES(price),
    stock = VALUES(stock),
    status = 1,
    update_time = NOW();

-- 验证插入
SELECT id, name, price, stock, status FROM product WHERE id <= 10;
