-- 更新轮播图时间，确保所有轮播图都可显示
USE mall_member;

-- 先查看当前轮播图的详细状态
SELECT 
  id,
  title AS '标题',
  link_type AS '跳转类型',
  CASE
    WHEN link_type = 1 THEN 'URL链接'
    WHEN link_type = 2 THEN '商品'
    WHEN link_type = 3 THEN '分类'
    ELSE '未知'
  END AS '类型说明',
  status AS '状态',
  start_time AS '开始时间',
  end_time AS '结束时间',
  CASE 
    WHEN status = 1 AND (start_time IS NULL OR start_time <= NOW()) 
         AND (end_time IS NULL OR end_time >= NOW()) THEN '✓ 可显示'
    WHEN status = 0 THEN '✗ 已禁用'
    WHEN start_time > NOW() THEN '⏰ 未开始'
    WHEN end_time < NOW() THEN '⏱ 已过期'
    ELSE '? 异常'
  END AS '当前状态'
FROM banner
ORDER BY sort_order;

-- 更新所有轮播图的时间为未来30天
UPDATE banner 
SET 
  start_time = NOW(),
  end_time = DATE_ADD(NOW(), INTERVAL 30 DAY),
  status = 1
WHERE deleted = 0;

-- 验证更新结果
SELECT 
  id,
  title AS '标题',
  DATE_FORMAT(start_time, '%Y-%m-%d %H:%i') AS '开始时间',
  DATE_FORMAT(end_time, '%Y-%m-%d %H:%i') AS '结束时间',
  CASE 
    WHEN status = 1 AND (start_time IS NULL OR start_time <= NOW()) 
         AND (end_time IS NULL OR end_time >= NOW()) THEN '✓ 正常显示'
    ELSE '✗ 不显示'
  END AS '状态'
FROM banner
WHERE deleted = 0
ORDER BY sort_order;

-- 最终统计
SELECT 
  '更新完成' AS '提示',
  COUNT(*) AS '总数',
  SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用数',
  SUM(CASE 
    WHEN status = 1 
    AND (start_time IS NULL OR start_time <= NOW())
    AND (end_time IS NULL OR end_time >= NOW())
    THEN 1 ELSE 0 
  END) AS '可显示数'
FROM banner
WHERE deleted = 0;
