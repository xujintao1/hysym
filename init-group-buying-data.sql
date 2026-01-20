-- 拼团活动测试数据
-- 设置UTF-8编码
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 删除现有数据
DELETE FROM group_buying;

-- 插入测试数据（一条一条插入，确保中文正确）
INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) 
VALUES ('爆款护肤套装拼团', 1, '【爆款】高端护肤套装3件套', 'https://picsum.photos/400/400?random=1', 599.00, 299.00, 3, 5, 500, 1234, 2, 412, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY));

INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) 
VALUES ('时尚运动鞋拼团', 2, '时尚运动鞋 透气舒适', 'https://picsum.photos/400/400?random=2', 399.00, 199.00, 5, 10, 300, 856, 5, 171, 1, NOW(), DATE_ADD(NOW(), INTERVAL 10 DAY));

INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) 
VALUES ('智能家电拼购', 3, '智能扫地机器人', 'https://picsum.photos/400/400?random=3', 1299.00, 899.00, 2, 3, 200, 423, 1, 211, 1, NOW(), DATE_ADD(NOW(), INTERVAL 5 DAY));

INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) 
VALUES ('进口零食大礼包', 4, '进口零食大礼包', 'https://picsum.photos/400/400?random=4', 168.00, 88.00, 10, 20, 1000, 2345, 15, 234, 1, NOW(), DATE_ADD(NOW(), INTERVAL 3 DAY));

INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) 
VALUES ('经典图书套装', 5, '经典名著套装10册', 'https://picsum.photos/400/400?random=5', 299.00, 159.00, 3, 5, 500, 678, 2, 226, 1, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY));

INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) 
VALUES ('数码配件精选', 6, '无线蓝牙耳机', 'https://picsum.photos/400/400?random=6', 199.00, 99.00, 5, 8, 800, 1567, 3, 313, 1, NOW(), DATE_ADD(NOW(), INTERVAL 12 DAY));

INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) 
VALUES ('美妆爆品', 7, '口红套装礼盒', 'https://picsum.photos/400/400?random=7', 280.00, 180.00, 3, 5, 600, 934, 2, 311, 1, NOW(), DATE_ADD(NOW(), INTERVAL 8 DAY));

INSERT INTO group_buying (activity_name, product_id, product_name, product_image, original_price, group_price, min_people, max_people, stock, total_sold, current_people, success_count, status, start_time, end_time) 
VALUES ('母婴用品特惠', 8, '婴儿纸尿裤组合装', 'https://picsum.photos/400/400?random=8', 198.00, 138.00, 5, 10, 1200, 2156, 6, 431, 1, NOW(), DATE_ADD(NOW(), INTERVAL 6 DAY));

-- 验证插入结果
SELECT 
  id,
  activity_name AS '活动名称',
  product_name AS '商品名称',
  original_price AS '原价',
  group_price AS '拼团价',
  min_people AS '成团人数',
  stock AS '库存',
  total_sold AS '已售',
  status AS '状态'
FROM group_buying
ORDER BY total_sold DESC;

-- 统计信息
SELECT 
  COUNT(*) AS '拼团活动总数',
  SUM(stock) AS '总库存',
  SUM(total_sold) AS '总销量',
  AVG(group_price) AS '平均拼团价'
FROM group_buying
WHERE status = 1;
