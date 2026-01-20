-- ================================================
-- 验证潮玩二次元标签数据
-- ================================================

SELECT '========================================' AS '';
SELECT '检查theme_tag表是否存在' AS '';
SELECT '========================================' AS '';

SHOW TABLES LIKE 'theme_tag';

SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '查看潮玩二次元区域的标签数据' AS '';
SELECT '========================================' AS '';

SELECT 
    id AS 'ID',
    tag_name AS '标签名称',
    tag_type AS '标签类型',
    icon_url AS '图标URL',
    link_url AS '跳转链接',
    sort_order AS '排序',
    status AS '状态',
    section AS '区域'
FROM theme_tag
WHERE section = 'anime'
ORDER BY sort_order DESC;

SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '统计各区域的标签数量' AS '';
SELECT '========================================' AS '';

SELECT 
    section AS '区域',
    COUNT(*) AS '总数',
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用数量',
    SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) AS '禁用数量'
FROM theme_tag
GROUP BY section;

SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '检查是否有空的标签名称' AS '';
SELECT '========================================' AS '';

SELECT 
    id,
    tag_name,
    tag_type,
    section
FROM theme_tag
WHERE tag_name IS NULL OR tag_name = ''
ORDER BY id;

SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '检查图标URL是否正确' AS '';
SELECT '========================================' AS '';

SELECT 
    id,
    tag_name AS '标签名称',
    icon_url AS '图标URL',
    CASE 
        WHEN icon_url IS NULL THEN '❌ 图标URL为空'
        WHEN icon_url = '' THEN '❌ 图标URL为空字符串'
        WHEN icon_url LIKE 'http%' THEN '✅ 完整URL'
        WHEN icon_url LIKE '/%' THEN '✅ 相对路径'
        ELSE '⚠️ 路径格式异常'
    END AS '状态'
FROM theme_tag
WHERE section = 'anime'
ORDER BY sort_order DESC;

SELECT '' AS '';
SELECT '========================================' AS '';
SELECT '验证完成！' AS '';
SELECT '========================================' AS '';
