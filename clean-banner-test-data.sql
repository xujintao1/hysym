-- 清理轮播图测试数据
-- 保留前2条（用户创建的），删除其他测试数据

USE mall_member;

-- 查看当前所有轮播图
SELECT id, title, link_type, link_url, status, sort_order 
FROM banner 
ORDER BY id;

-- 删除测试数据（ID 3-6）
-- 如果您想保留某些数据，请先确认后再执行删除
DELETE FROM banner WHERE id IN (3, 4, 5, 6);

-- 验证删除结果
SELECT id, title, link_type, link_url, status, sort_order 
FROM banner 
ORDER BY id;

-- 重置自增ID（可选）
-- ALTER TABLE banner AUTO_INCREMENT = 3;
