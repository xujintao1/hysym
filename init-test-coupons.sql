-- 插入测试优惠券数据

-- 品牌券（Nike）
INSERT INTO coupon (name, coupon_code, coupon_category, brand_id, brand_name, brand_logo, cover_image, type, amount, min_amount, total_count, received_count, used_count, limit_per_user, validity_type, valid_days, priority, sort_order, status, is_shown)
VALUES 
('【Nike】满200减50券', 'BRAND_NIKE_50', 'BRAND', 43, 'Nike', 'https://img.alicdn.com/imgextra/i3/6000000005082/O1CN01xzRq1v1pqNH8ZJfBq_!!6000000005082-2-tps-200-200.png', 'https://img.alicdn.com/imgextra/i3/6000000005082/O1CN01xzRq1v1pqNH8ZJfBq_!!6000000005082-2-tps-200-200.png', 'CASH', 50.00, 200.00, 1000, 0, 0, 1, 'RELATIVE', 7, 80, 1, 1, 1),

('【Adidas】满300减30券', 'BRAND_ADIDAS_30', 'BRAND', 44, 'Adidas', 'https://img.alicdn.com/imgextra/i2/O1CN01LdP6GN1Qj8zJZXvFo_!!6000000002010-2-tps-200-200.png', 'https://img.alicdn.com/imgextra/i2/O1CN01LdP6GN1Qj8zJZXvFo_!!6000000002010-2-tps-200-200.png', 'CASH', 30.00, 300.00, 800, 0, 0, 2, 'RELATIVE', 15, 70, 2, 1, 1),

('【星巴克】8折优惠券', 'BRAND_STARBUCKS_80', 'BRAND', 45, '星巴克', 'https://img.alicdn.com/imgextra/i1/6000000003798/O1CN01xHQZ0V1kQwN4rN8JF_!!6000000003798-2-tps-200-200.png', 'https://img.alicdn.com/imgextra/i1/6000000003798/O1CN01xHQZ0V1kQwN4rN8JF_!!6000000003798-2-tps-200-200.png', 'DISCOUNT', 0.8, 0.00, 500, 0, 0, 1, 'RELATIVE', 7, 60, 3, 1, 1);

-- 品类券
INSERT INTO coupon (name, coupon_code, coupon_category, category_id, category_name, cover_image, type, amount, min_amount, total_count, received_count, used_count, limit_per_user, validity_type, valid_days, priority, sort_order, status, is_shown)
VALUES 
('【男装】满100减20券', 'CAT_MENS_20', 'CATEGORY', 1, '男装', 'https://img.alicdn.com/bao/uploaded/i4/2206667638103/O1CN01WqFxn71Q6zPqF3CRf_!!2206667638103.jpg', 'CASH', 20.00, 100.00, 2000, 0, 0, 3, 'RELATIVE', 30, 50, 1, 1, 1),

('【女装】满150减30券', 'CAT_WOMENS_30', 'CATEGORY', 2, '女装', 'https://img.alicdn.com/bao/uploaded/i2/2206613025467/O1CN01RqvLHD1vF3fYQwK9k_!!2206613025467.jpg', 'CASH', 30.00, 150.00, 1500, 0, 0, 2, 'RELATIVE', 30, 50, 2, 1, 1),

('【美妆】满50减10券', 'CAT_BEAUTY_10', 'CATEGORY', 3, '美妆', 'https://img.alicdn.com/bao/uploaded/i3/1043551131/O1CN01eXFdDa1X8nBqQ7RXz_!!1043551131.jpg', 'CASH', 10.00, 50.00, 3000, 0, 0, 5, 'RELATIVE', 15, 60, 3, 1, 1),

('【运动】满200减50券', 'CAT_SPORTS_50', 'CATEGORY', 4, '运动', 'https://img.alicdn.com/bao/uploaded/i1/6000000001234/O1CN01AbCdEF1pQr8sT9Uv8_!!6000000001234.jpg', 'CASH', 50.00, 200.00, 1000, 0, 0, 2, 'RELATIVE', 30, 55, 4, 1, 1);
