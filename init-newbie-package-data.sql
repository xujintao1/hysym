-- ========================================
-- 新人福利礼包数据初始化
-- ========================================

USE mall_member;

-- 删除旧数据
TRUNCATE TABLE newbie_package;

-- 插入测试数据（参照银泰新人福利）
INSERT INTO newbie_package 
(name, description, cover_image, coupon_ids, valid_days, receive_condition, total_limit, user_limit, receive_count, use_count, status, sort_order, create_time, update_time) 
VALUES
-- 礼包1：银泰新人限时礼遇
('银泰新人限时礼遇', 
 '好货保真直降 专享福利不停 3张专属优惠券', 
 'https://picsum.photos/750/400?random=newbie1', 
 '1,2,3',  -- 对应3张优惠券ID
 7,  -- 7天有效期
 'new_user',  -- 新用户注册
 10000,  -- 总限制10000份
 1,  -- 每人限领1次
 1234,  -- 已领取1234次
 856,  -- 已使用856次
 1,  -- 启用
 1,  -- 排序
 NOW(), 
 NOW()),

-- 礼包2：品类专享福利包
('品类专享福利包', 
 '美妆护肤专享 大牌直降优惠 4张品类券', 
 'https://picsum.photos/750/400?random=newbie2', 
 '4,5,6,7', 
 15,
 'new_user',
 5000,
 1,
 678,
 423,
 1,
 2,
 NOW(), 
 NOW()),

-- 礼包3：会员升级福利
('会员升级福利', 
 '升级会员专享 更多权益解锁 5张超值券', 
 'https://picsum.photos/750/400?random=newbie3', 
 '8,9,10,11,12', 
 30,
 'vip_user',
 3000,
 1,
 234,
 156,
 1,
 3,
 NOW(), 
 NOW()),

-- 礼包4：首次登录礼包
('首次登录礼包', 
 '欢迎回来 开启购物之旅 2张通用券', 
 'https://picsum.photos/750/400?random=newbie4', 
 '13,14', 
 7,
 'first_login',
 0,  -- 不限制
 1,
 5678,
 3421,
 1,
 4,
 NOW(), 
 NOW());

-- 验证数据
SELECT '========== 新人福利礼包数据插入成功 ==========' AS info;

SELECT 
  id AS 'ID',
  name AS '礼包名称',
  description AS '描述',
  LENGTH(coupon_ids) - LENGTH(REPLACE(coupon_ids, ',', '')) + 1 AS '优惠券数量',
  valid_days AS '有效天数',
  CASE receive_condition
    WHEN 'new_user' THEN '新用户注册'
    WHEN 'first_login' THEN '首次登录'
    WHEN 'vip_user' THEN '会员升级'
    ELSE '其他'
  END AS '领取条件',
  receive_count AS '已领取',
  use_count AS '已使用',
  CASE status
    WHEN 1 THEN '启用'
    ELSE '禁用'
  END AS '状态'
FROM newbie_package
ORDER BY sort_order;

-- 统计信息
SELECT 
  COUNT(*) AS '礼包总数',
  SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用数量',
  SUM(receive_count) AS '累计领取次数',
  SUM(use_count) AS '累计使用次数'
FROM newbie_package;

SELECT '✅ 新人福利礼包数据初始化完成！' AS status;
