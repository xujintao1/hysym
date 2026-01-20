-- ============================================
-- 修复运费模板表：添加remark字段
-- ============================================

USE mall_member;

-- 添加remark备注字段
ALTER TABLE freight_template 
ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT '备注说明' 
AFTER sort_order;

-- 验证表结构
DESCRIBE freight_template;

-- 显示成功信息
SELECT '✅ remark字段添加成功！' AS result;
