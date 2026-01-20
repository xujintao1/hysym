-- 插入优惠券测试数据

USE mall_member;

-- 清空现有测试数据（可选）
-- DELETE FROM `coupon` WHERE `coupon_code` IS NOT NULL;

-- 插入品类券测试数据
INSERT INTO `coupon` (
  `name`, `coupon_code`, `coupon_category`, `category_id`, `category_name`,
  `type`, `amount`, `min_amount`, `total_count`, `limit_per_user`,
  `validity_type`, `start_time`, `end_time`, `scope`, `rules`,
  `cover_image`, `description`, `priority`, `sort_order`, `status`, `is_shown`
) VALUES
(
  '男装指定专柜100元券', 'CAT_MEN_100', 'CATEGORY', 1, '男装',
  'CASH', 100.00, 800.00, 1000, 1,
  'FIXED', '2024-11-18 00:00:00', '2024-12-31 23:59:59', '适用于男装分类商品',
  '["本券限在指定男装专柜使用","单笔订单满800元可用","不可与其他优惠券叠加使用","有效期至2024年12月31日"]',
  'https://picsum.photos/200/200?random=1', '男装专柜专享优惠', 90, 1, 1, 1
),
(
  '【数码家电】50元券', 'CAT_DIGITAL_50', 'CATEGORY', 2, '数码家电',
  'CASH', 50.00, 500.00, 500, 1,
  'FIXED', '2024-11-18 00:00:00', '2025-11-30 23:59:59', '适用于数码家电分类商品',
  '["适用于数码家电分类所有商品","单笔订单满500元可用","不可与其他优惠券叠加使用","有效期至2025年11月30日"]',
  'https://picsum.photos/200/200?random=2', '数码家电限时优惠', 85, 2, 1, 1
);

-- 插入品牌券测试数据
INSERT INTO `coupon` (
  `name`, `coupon_code`, `coupon_category`, `brand_id`, `brand_name`, `brand_logo`,
  `type`, `amount`, `min_amount`, `total_count`, `limit_per_user`,
  `validity_type`, `valid_days`, `scope`, `rules`,
  `cover_image`, `description`, `priority`, `sort_order`, `status`, `is_shown`
) VALUES
(
  '【361°kids】10元券', 'BRAND_361_10', 'BRAND', 1, '361°kids', 'https://picsum.photos/200/200?random=361',
  'CASH', 10.00, 110.00, 200, 1,
  'RELATIVE', 30, '适用于361°kids品牌商品',
  '["限361°kids品牌商品使用","单笔订单满110元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=361', '361°kids品牌专享', 80, 10, 1, 1
),
(
  '【阿迪达斯儿童】50元券', 'BRAND_ADIDAS_50', 'BRAND', 2, '阿迪达斯儿童', 'https://picsum.photos/200/200?random=adidas',
  'CASH', 50.00, 500.00, 300, 1,
  'RELATIVE', 30, '适用于阿迪达斯儿童品牌商品',
  '["限阿迪达斯儿童品牌商品使用","每满500元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=adidas', '阿迪达斯儿童品牌', 75, 11, 1, 1
),
(
  '【安莉芳】20元券', 'BRAND_EMBRY_20', 'BRAND', 3, '安莉芳', 'https://picsum.photos/200/200?random=embry',
  'CASH', 20.00, 99.00, 150, 1,
  'RELATIVE', 30, '适用于安莉芳品牌商品',
  '["限安莉芳品牌商品使用","单笔订单满99元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=embry', '安莉芳品牌专享', 70, 12, 1, 1
),
(
  '【左西】20元券', 'BRAND_ZUOXI_20', 'BRAND', 4, '左西', 'https://picsum.photos/200/200?random=zuoxi',
  'CASH', 20.00, 200.00, 100, 1,
  'RELATIVE', 30, '适用于左西品牌商品',
  '["限左西品牌商品使用","单笔订单满200元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=zuoxi', '左西品牌专享', 65, 13, 1, 1
),
(
  '【哈吉斯】50元券', 'BRAND_HUGGIES_50', 'BRAND', 5, '哈吉斯', 'https://picsum.photos/200/200?random=huggies',
  'CASH', 50.00, 1000.00, 80, 1,
  'RELATIVE', 30, '适用于哈吉斯品牌商品',
  '["限哈吉斯品牌商品使用","单笔订单满1000元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=huggies', '哈吉斯品牌专享', 60, 14, 1, 1
),
(
  '【鄂尔多斯】50元券', 'BRAND_ERDOS_50', 'BRAND', 6, '鄂尔多斯', 'https://picsum.photos/200/200?random=erdos',
  'CASH', 50.00, 51.00, 120, 1,
  'RELATIVE', 30, '适用于鄂尔多斯品牌商品',
  '["限鄂尔多斯品牌商品使用","单笔订单满51元可用","不可与其他优惠券叠加使用","领取后30天内有效"]',
  'https://picsum.photos/200/200?random=erdos', '鄂尔多斯品牌专享', 55, 15, 1, 1
);

-- 查询插入的数据
SELECT 
  id, name, coupon_code, coupon_category, 
  COALESCE(category_name, brand_name) as related_name,
  amount, min_amount, total_count, priority
FROM `coupon` 
WHERE coupon_code IS NOT NULL
ORDER BY priority DESC;

-- 统计
SELECT 
  coupon_category,
  COUNT(*) as count,
  SUM(total_count) as total_quantity
FROM `coupon`
WHERE coupon_code IS NOT NULL
GROUP BY coupon_category;
