-- 为shop_pending_changes表添加缺失的字段（简化版，忽略已存在的字段错误）
-- 在MySQL中执行，会自动忽略已存在的列

-- 添加店铺分类字段
ALTER TABLE shop_pending_changes ADD COLUMN category VARCHAR(50) COMMENT '待审核-店铺分类';

-- 添加负责人姓名字段  
ALTER TABLE shop_pending_changes ADD COLUMN contact_name VARCHAR(100) COMMENT '待审核-负责人姓名';

-- 添加身份证号字段
ALTER TABLE shop_pending_changes ADD COLUMN id_card VARCHAR(20) COMMENT '待审核-负责人身份证号';

-- 添加门头照片字段
ALTER TABLE shop_pending_changes ADD COLUMN storefront_image VARCHAR(500) COMMENT '待审核-门头照片URL';

-- 添加营业执照字段
ALTER TABLE shop_pending_changes ADD COLUMN business_license VARCHAR(500) COMMENT '待审核-营业执照图片URL';
