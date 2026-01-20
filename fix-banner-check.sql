-- 修正后的轮播图数据检查SQL
USE mall_member;

-- 查看所有轮播图数据（使用正确的字段名）
SELECT 
  id,
  title AS '标题',
  image_url AS '图片URL',
  link_url AS '跳转链接',
  link_type AS '跳转类型',
  sort_order AS '排序',
  status AS '状态',
  DATE_FORMAT(start_time, '%Y-%m-%d %H:%i') AS '开始时间',
  DATE_FORMAT(end_time, '%Y-%m-%d %H:%i') AS '结束时间'
FROM banner
ORDER BY sort_order;

-- 查看每条轮播图的显示状态
SELECT 
  id,
  title AS '标题',
  status AS '状态',
  CASE 
    WHEN status = 1 AND (start_time IS NULL OR start_time <= NOW()) 
         AND (end_time IS NULL OR end_time >= NOW()) THEN '✓ 正常显示'
    WHEN status = 0 THEN '✗ 已禁用'
    WHEN start_time > NOW() THEN '⏰ 未开始'
    WHEN end_time < NOW() THEN '⏱ 已过期'
    ELSE '? 异常'
  END AS '显示状态',
  CASE
    WHEN start_time IS NULL THEN '无限制'
    WHEN start_time > NOW() THEN CONCAT('还有', TIMESTAMPDIFF(HOUR, NOW(), start_time), '小时开始')
    ELSE '已开始'
  END AS '开始状态',
  CASE
    WHEN end_time IS NULL THEN '无限制'
    WHEN end_time < NOW() THEN CONCAT('已过期', TIMESTAMPDIFF(DAY, end_time, NOW()), '天')
    ELSE CONCAT('还剩', TIMESTAMPDIFF(DAY, NOW(), end_time), '天')
  END AS '结束状态'
FROM banner
ORDER BY sort_order;

-- 统计信息
SELECT 
  COUNT(*) AS '总轮播图数',
  SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用数量',
  SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) AS '禁用数量',
  SUM(CASE 
    WHEN status = 1 
    AND (start_time IS NULL OR start_time <= NOW())
    AND (end_time IS NULL OR end_time >= NOW())
    THEN 1 ELSE 0 
  END) AS '当前可显示数量'
FROM banner;
