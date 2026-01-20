-- 商户入驻申请表增加店铺Logo字段
ALTER TABLE `shop_apply` ADD COLUMN `shop_logo` VARCHAR(500) COMMENT '店铺Logo图片URL' AFTER `storefront_image`;
