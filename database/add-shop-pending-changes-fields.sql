-- 为shop_pending_changes表添加缺失的字段
-- 执行前请先备份数据

-- 添加店铺分类字段
SET @exist := (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'shop_pending_changes' AND column_name = 'category');
SET @sql := IF(@exist = 0, 'ALTER TABLE shop_pending_changes ADD COLUMN category VARCHAR(50) COMMENT ''待审核-店铺分类''', 'SELECT ''category字段已存在''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加负责人姓名字段
SET @exist := (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'shop_pending_changes' AND column_name = 'contact_name');
SET @sql := IF(@exist = 0, 'ALTER TABLE shop_pending_changes ADD COLUMN contact_name VARCHAR(100) COMMENT ''待审核-负责人姓名''', 'SELECT ''contact_name字段已存在''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加身份证号字段
SET @exist := (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'shop_pending_changes' AND column_name = 'id_card');
SET @sql := IF(@exist = 0, 'ALTER TABLE shop_pending_changes ADD COLUMN id_card VARCHAR(20) COMMENT ''待审核-负责人身份证号''', 'SELECT ''id_card字段已存在''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加门头照片字段
SET @exist := (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'shop_pending_changes' AND column_name = 'storefront_image');
SET @sql := IF(@exist = 0, 'ALTER TABLE shop_pending_changes ADD COLUMN storefront_image VARCHAR(500) COMMENT ''待审核-门头照片URL''', 'SELECT ''storefront_image字段已存在''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加营业执照字段
SET @exist := (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'shop_pending_changes' AND column_name = 'business_license');
SET @sql := IF(@exist = 0, 'ALTER TABLE shop_pending_changes ADD COLUMN business_license VARCHAR(500) COMMENT ''待审核-营业执照图片URL''', 'SELECT ''business_license字段已存在''');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 验证字段添加成功
DESCRIBE shop_pending_changes;
