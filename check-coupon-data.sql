-- 检查优惠券数据
USE mall_member;

-- 查看所有优惠券的关键字段
SELECT 
    id,
    name,
    coupon_category,
    brand_id,
    brand_name,
    category_id,
    category_name,
    type,
    amount,
    validity_type,
    valid_days,
    start_time,
    end_time
FROM coupon
ORDER BY id
LIMIT 20;

-- 检查品牌券数据完整性
SELECT 
    COUNT(*) as total_brand_coupons,
    SUM(CASE WHEN brand_name IS NULL OR brand_name = '' THEN 1 ELSE 0 END) as missing_brand_name
FROM coupon
WHERE coupon_category = 'BRAND';

-- 检查品类券数据完整性
SELECT 
    COUNT(*) as total_category_coupons,
    SUM(CASE WHEN category_name IS NULL OR category_name = '' THEN 1 ELSE 0 END) as missing_category_name
FROM coupon
WHERE coupon_category = 'CATEGORY';

-- 查看所有券分类的分布
SELECT 
    coupon_category,
    COUNT(*) as count
FROM coupon
GROUP BY coupon_category;
