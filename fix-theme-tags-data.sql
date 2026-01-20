-- ================================================
-- 修复主题标签数据（更新空的标签名称）
-- ================================================

-- 1. 更新潮玩二次元区域的标签名称
UPDATE theme_tag SET tag_name = '次元小站' WHERE id = 1;
UPDATE theme_tag SET tag_name = '美瞳次元站' WHERE id = 2;
UPDATE theme_tag SET tag_name = '厨门美妆站' WHERE id = 3;
UPDATE theme_tag SET tag_name = '幻门次元站' WHERE id = 4;
UPDATE theme_tag SET tag_name = '武汉次元站' WHERE id = 5;

-- 2. 更新生活服务区域的标签名称
UPDATE theme_tag SET tag_name = '生活服务' WHERE id = 6;
UPDATE theme_tag SET tag_name = '门店服务' WHERE id = 7;
UPDATE theme_tag SET tag_name = '本地生活' WHERE id = 8;

-- 3. 更新美食区域的标签名称
UPDATE theme_tag SET tag_name = '美食推荐' WHERE id = 9;
UPDATE theme_tag SET tag_name = '餐饮优惠' WHERE id = 10;
UPDATE theme_tag SET tag_name = '特色小吃' WHERE id = 11;

-- 验证更新结果
SELECT 
    id,
    tag_name AS '标签名称',
    tag_type AS '标签类型',
    section AS '所属区域',
    sort_order AS '排序',
    status AS '状态'
FROM theme_tag
ORDER BY section, sort_order DESC;

SELECT '=== 数据修复完成 ===' AS '';
