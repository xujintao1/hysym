-- 修复 good_price 表的 discount_rate 字段范围问题
-- 问题：discount_rate 字段可能定义为 DECIMAL(3,2)，但前端传入的值可能超出范围

USE mall_member;

-- 查看当前表结构
DESCRIBE good_price;

-- 修改 discount_rate 字段，扩大范围以支持更大的折扣率值
-- 从 DECIMAL(3,2) 改为 DECIMAL(5,3)，支持 0.000 到 99.999 的范围
ALTER TABLE good_price 
MODIFY COLUMN discount_rate DECIMAL(5,3) DEFAULT 1.000 COMMENT '折扣率（如0.900表示9折）';

-- 验证修改后的表结构
DESCRIBE good_price;

-- 更新现有数据，确保折扣率在合理范围内
UPDATE good_price 
SET discount_rate = CASE 
    WHEN original_price > 0 AND current_price > 0 
    THEN ROUND(current_price / original_price, 3)
    ELSE 1.000 
END
WHERE discount_rate IS NULL OR discount_rate = 0;

-- 查看修复后的数据
SELECT id, product_name, original_price, current_price, discount_rate,
       CONCAT(ROUND(discount_rate * 10, 1), '折') as discount_display
FROM good_price 
LIMIT 10;
