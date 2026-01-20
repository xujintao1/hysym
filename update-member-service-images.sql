-- ==========================================
-- 为会员服务添加封面图片
-- ==========================================

USE mall_member;

-- 更新会员服务的封面图片
-- 使用占位图服务生成测试图片

UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=VIP+Coupon&random=1' WHERE name = '专属优惠券';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Birthday+Gift&random=2' WHERE name = '生日礼遇';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Double+Points&random=3' WHERE name = '积分翻倍';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=New+Product&random=4' WHERE name = '新品优先购';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Free+Parking&random=5' WHERE name = '免费停车';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Shopping+Gift&random=6' WHERE name = '购物礼遇';

UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Laundry&random=7' WHERE name = '洗衣服务';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Shoe+Cleaning&random=8' WHERE name = '精致洗鞋';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Car+Wash&random=9' WHERE name = '洗车服务';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Luxury+Care&random=10' WHERE name = '奢侈品护理';

UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Hair+Style&random=11' WHERE name = '美发造型';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Nail+Art&random=12' WHERE name = '美甲服务';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=SPA&random=13' WHERE name = 'SPA护理';

UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Food+Discount&random=14' WHERE name = '餐饮折扣';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Afternoon+Tea&random=15' WHERE name = '下午茶套餐';

UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Kids+Park&random=16' WHERE name = '儿童乐园';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Photo+Studio&random=17' WHERE name = '儿童摄影';

UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Storage&random=18' WHERE name = '寄存服务';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Gift+Wrap&random=19' WHERE name = '礼品包装';
UPDATE member_service SET cover_image = 'https://picsum.photos/400/300?text=Delivery&random=20' WHERE name = '快递服务';

-- 查看更新结果
SELECT 
    id,
    name AS '服务名称',
    category AS '分类',
    CASE 
        WHEN cover_image IS NULL THEN '❌ 无图片'
        ELSE '✅ 有图片'
    END AS '封面图',
    LEFT(cover_image, 50) AS '图片URL预览'
FROM member_service
ORDER BY sort_order;

-- 完成提示
SELECT '✅ 封面图片更新完成！' AS 'Status';
