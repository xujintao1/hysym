-- 修复运费模板名称显示问题
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 1. 修改表字符集
ALTER TABLE freight_template 
CONVERT TO CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 2. 检查现有数据
SELECT '========== 修复前的数据 ==========' AS '';
SELECT id, template_name, template_type, status FROM freight_template;

-- 3. 更新运费模板名称（假设有这些记录，根据实际ID调整）
-- 如果你知道具体的ID和名称，请手动更新
-- 示例：
UPDATE freight_template SET template_name = '江浙沪包邮' WHERE id = 1;
UPDATE freight_template SET template_name = '全国包邮' WHERE id = 2;
UPDATE freight_template SET template_name = '偏远地区运费' WHERE id = 3;
UPDATE freight_template SET template_name = '默认运费模板' WHERE id = 4;
UPDATE freight_template SET template_name = '重货运费' WHERE id = 5;

-- 或者，如果数据库中没有名称，批量设置默认名称
UPDATE freight_template 
SET template_name = CONCAT('运费模板', id)
WHERE template_name IS NULL OR template_name = '';

-- 4. 验证修复结果
SELECT '========== 修复后的数据 ==========' AS '';
SELECT 
    id,
    template_name AS '模板名称',
    template_type AS '计费方式',
    CASE template_type
        WHEN 1 THEN '按件数'
        WHEN 2 THEN '按重量'
        WHEN 3 THEN '按体积'
        ELSE '未知'
    END AS '计费方式说明',
    default_first_unit AS '首件/重',
    default_first_fee AS '首费',
    default_continue_unit AS '续件/重',
    default_continue_fee AS '续费',
    free_shipping_amount AS '包邮门槛',
    CASE status
        WHEN 1 THEN '启用'
        ELSE '禁用'
    END AS '状态'
FROM freight_template
ORDER BY id;

SELECT '========== 字符集验证 ==========' AS '';
SHOW CREATE TABLE freight_template;
