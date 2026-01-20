-- 检查轮播图数据
USE mall_member;

-- 查看表结构
DESC banner;

-- 查看所有轮播图数据
SELECT 
  id,
  title AS '标题',
  image_url AS '图片URL',
  link AS '跳转链接',
  link_type AS '跳转类型',
  sort_order AS '排序',
  status AS '状态(1启用0禁用)',
  start_time AS '开始时间',
  end_time AS '结束时间'
FROM banner
ORDER BY sort_order;

-- 查看启用中的轮播图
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
  END AS '显示状态'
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
