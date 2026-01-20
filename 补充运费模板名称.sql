-- 补充运费模板的正确名称
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 先修改表字符集为utf8mb4_unicode_ci（与其他表统一）
ALTER TABLE freight_template 
CONVERT TO CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 根据ID和计费类型补充有意义的名称
-- 按件数计费的模板
UPDATE freight_template SET template_name = '江浙沪包邮模板' WHERE id = 1;
UPDATE freight_template SET template_name = '全国标准快递' WHERE id = 2;
UPDATE freight_template SET template_name = '偏远地区运费' WHERE id = 3;
UPDATE freight_template SET template_name = '同城配送' WHERE id = 4;
UPDATE freight_template SET template_name = '经济快递' WHERE id = 5;
UPDATE freight_template SET template_name = '次日达快递' WHERE id = 6;

-- 按重量计费的模板
UPDATE freight_template SET template_name = '重货物流' WHERE id = 7;
UPDATE freight_template SET template_name = '生鲜冷链配送' WHERE id = 8;
UPDATE freight_template SET template_name = '大件家具配送' WHERE id = 9;

-- 按体积计费的模板
UPDATE freight_template SET template_name = '超大件专线' WHERE id = 10;

-- 剩余的补充默认名称
UPDATE freight_template SET template_name = '标准运费模板A' WHERE id = 11;
UPDATE freight_template SET template_name = '标准运费模板B' WHERE id = 12;
UPDATE freight_template SET template_name = '标准运费模板C' WHERE id = 13;
UPDATE freight_template SET template_name = '标准运费模板D' WHERE id = 14;
UPDATE freight_template SET template_name = '标准运费模板E' WHERE id = 15;

-- 验证结果
SELECT '========== 更新后的运费模板列表 ==========' AS result;
SELECT 
    id,
    template_name AS '模板名称',
    CASE template_type
        WHEN 1 THEN '按件数'
        WHEN 2 THEN '按重量'
        WHEN 3 THEN '按体积'
        ELSE '未知'
    END AS '计费方式',
    default_first_unit AS '首件/重',
    default_first_fee AS '首费(元)',
    default_continue_unit AS '续件/重',
    default_continue_fee AS '续费(元)',
    free_shipping_amount AS '包邮门槛',
    CASE status
        WHEN 1 THEN '启用'
        ELSE '禁用'
    END AS '状态'
FROM freight_template
ORDER BY id;

-- 检查是否还有空名称
SELECT '========== 检查空名称 ==========' AS result;
SELECT 
    COUNT(*) AS total,
    SUM(CASE WHEN template_name IS NULL OR template_name = '' THEN 1 ELSE 0 END) AS empty_count
FROM freight_template;

-- 验证字符集
SELECT '========== 字符集验证 ==========' AS result;
SHOW FULL COLUMNS FROM freight_template WHERE Field = 'template_name';
