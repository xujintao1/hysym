USE mall_member;

TRUNCATE TABLE banner;

INSERT INTO banner (title, image_url, link_url, link_type, sort_order, start_time, end_time, status, shop_id) VALUES
('双11狂欢购物节', 'https://picsum.photos/750/400?random=banner1', '/pages/activity/detail?id=1', 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NULL),
('新品上市特惠', 'https://picsum.photos/750/400?random=banner2', '123', 2, 2, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NULL),
('品牌联合大促', 'https://picsum.photos/750/400?random=banner3', '61', 3, 3, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NULL),
('限时秒杀 每日10点', 'https://picsum.photos/750/400?random=banner4', '/pages/flash-sale/index', 1, 4, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NULL),
('会员专享福利', 'https://picsum.photos/750/400?random=banner5', '/pages/member-service/index', 1, 5, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NULL),
('超值拼团 3人成团', 'https://picsum.photos/750/400?random=banner6', '/pages/group-buying/index', 1, 6, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NULL);

-- 3. 验证插入结果
SELECT '========== 轮播图数据插入成功 ==========' AS info;

-- 查看所有轮播图
SELECT 
  id AS 'ID',
  title AS '标题',
  LEFT(image_url, 50) AS '图片URL',
  link_url AS '跳转链接',
  CASE link_type
    WHEN 1 THEN 'URL链接/小程序页面'
    WHEN 2 THEN '商品'
    WHEN 3 THEN '分类'
    ELSE '未知'
  END AS '跳转类型',
  sort_order AS '排序',
  CASE status
    WHEN 1 THEN '启用'
    ELSE '禁用'
  END AS '状态',
  DATE_FORMAT(start_time, '%Y-%m-%d') AS '开始时间',
  DATE_FORMAT(end_time, '%Y-%m-%d') AS '结束时间'
FROM banner
ORDER BY sort_order;

-- 统计信息
SELECT 
  COUNT(*) AS '总轮播图数',
  SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用数量',
  SUM(CASE 
    WHEN status = 1 
    AND (start_time IS NULL OR start_time <= NOW())
    AND (end_time IS NULL OR end_time >= NOW())
    THEN 1 ELSE 0 
  END) AS '当前可显示数量'
FROM banner;

-- 完成提示
SELECT '✅ 轮播图数据初始化完成！' AS status, 
       '已插入6条测试数据，全部启用并设置30天有效期' AS message;
