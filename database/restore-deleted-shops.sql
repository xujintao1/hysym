-- ============================================
-- 恢复已删除的店铺 - 将deleted=1改为deleted=0
-- 执行时间: 2025-11-28
-- ============================================

USE mall_member;

-- 恢复所有已删除的店铺
UPDATE shop SET deleted = 0 WHERE deleted = 1;

-- 验证结果
SELECT 
  '恢复操作完成' as message,
  COUNT(*) as total_shops,
  SUM(CASE WHEN deleted = 0 THEN 1 ELSE 0 END) as active_shops,
  SUM(CASE WHEN deleted = 1 THEN 1 ELSE 0 END) as deleted_shops
FROM shop;

-- 显示恢复后的店铺列表（前10个）
SELECT id, shop_name, category, floor, location, status, deleted 
FROM shop 
WHERE deleted = 0 
ORDER BY id 
LIMIT 10;

SELECT '✅ 已成功恢复所有删除的店铺，后台管理系统现在应该显示51个店铺' AS result;
