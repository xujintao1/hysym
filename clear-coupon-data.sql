USE mall_member;

-- 清空优惠券数据
DELETE FROM coupon;

-- 重置自增ID
ALTER TABLE coupon AUTO_INCREMENT = 1;

SELECT '优惠券数据已清空，可以重新生成！' AS message;
