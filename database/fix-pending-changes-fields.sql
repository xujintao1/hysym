-- 修复shop_pending_changes表缺失字段
-- 直接执行，忽略已存在的字段错误

-- 添加缺失字段（如果已存在会忽略错误）
ALTER TABLE shop_pending_changes ADD COLUMN category VARCHAR(50) COMMENT '待审核-店铺分类';
ALTER TABLE shop_pending_changes ADD COLUMN contact_name VARCHAR(100) COMMENT '待审核-负责人姓名';
ALTER TABLE shop_pending_changes ADD COLUMN id_card VARCHAR(20) COMMENT '待审核-负责人身份证号';
ALTER TABLE shop_pending_changes ADD COLUMN storefront_image VARCHAR(500) COMMENT '待审核-门头照片URL';
ALTER TABLE shop_pending_changes ADD COLUMN business_license VARCHAR(500) COMMENT '待审核-营业执照图片URL';

-- 查看表结构
DESCRIBE shop_pending_changes;

-- 查看当前的待审核记录
SELECT * FROM shop_pending_changes;
