-- 检查导航表数据
SET NAMES utf8mb4;

SELECT '========== 导航表数据 ==========' AS '';
SELECT 
    id,
    name,
    type,
    target,
    badge,
    sort_order,
    status
FROM navigation_items
ORDER BY sort_order;

SELECT '========== 统计信息 ==========' AS '';
SELECT 
    COUNT(*) AS total_count,
    SUM(CASE WHEN name IS NULL OR name = '' THEN 1 ELSE 0 END) AS empty_name_count,
    SUM(CASE WHEN name IS NOT NULL AND name != '' THEN 1 ELSE 0 END) AS has_name_count
FROM navigation_items;
