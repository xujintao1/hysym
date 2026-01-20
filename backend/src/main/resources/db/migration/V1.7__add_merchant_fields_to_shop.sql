-- 店铺表增加商户资质信息字段
ALTER TABLE `shop` ADD COLUMN `business_license` VARCHAR(500) COMMENT '营业执照图片URL' AFTER `shop_logo`;
ALTER TABLE `shop` ADD COLUMN `storefront_image` VARCHAR(500) COMMENT '门头照片URL' AFTER `business_license`;
ALTER TABLE `shop` ADD COLUMN `contact_name` VARCHAR(50) COMMENT '负责人姓名' AFTER `storefront_image`;
ALTER TABLE `shop` ADD COLUMN `id_card` VARCHAR(20) COMMENT '负责人身份证号' AFTER `contact_name`;
ALTER TABLE `shop` ADD COLUMN `owner_user_id` BIGINT COMMENT '店铺所有者用户ID' AFTER `id_card`;

-- 添加索引
ALTER TABLE `shop` ADD INDEX `idx_owner_user_id` (`owner_user_id`);
