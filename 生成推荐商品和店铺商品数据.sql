-- ================================================
-- 生成推荐商品和店铺商品测试数据
-- ================================================

USE mall_member;

-- ================================================
-- 第一部分：将推荐商品同步到 product 表
-- ================================================

SET @next_product_id = (SELECT COALESCE(MAX(id), 0) + 1 FROM product);

-- 从 product_recommendation 表中提取商品，插入到 product 表
INSERT INTO product (
    product_name, 
    product_code, 
    category_id, 
    brand_id, 
    shop_id, 
    main_image, 
    price, 
    original_price, 
    cost_price, 
    stock, 
    sales_count, 
    description, 
    status, 
    is_recommend, 
    is_hot,
    sort_order, 
    create_time, 
    update_time, 
    deleted
) VALUES
-- 1. 迪士尼联名大容量充电宝
(
    CHAR(36842 USING utf8mb4), -- 迪
    CHAR(22763 USING utf8mb4), -- 士
    CHAR(23612 USING utf8mb4), -- 尼
    CHAR(32852 USING utf8mb4), -- 联
    CHAR(21517 USING utf8mb4), -- 名
    CHAR(22823 USING utf8mb4), -- 大
    CHAR(23481 USING utf8mb4), -- 容
    CHAR(37327 USING utf8mb4), -- 量
    CHAR(20805 USING utf8mb4), -- 充
    CHAR(30005 USING utf8mb4), -- 电
    CHAR(23453 USING utf8mb4), -- 宝
    'PROD-001', 
    12, -- 数码配件分类
    NULL, 
    1, -- 店铺ID
    'https://picsum.photos/400/400?random=prod1', 
    99.00, 
    129.00, 
    60.00,
    500, 
    1200, 
    CONCAT(
        CHAR(36842 USING utf8mb4), CHAR(22763 USING utf8mb4), CHAR(23612 USING utf8mb4),
        CHAR(27491 USING utf8mb4), CHAR(21517 USING utf8mb4), '20000mAh',
        CHAR(22823 USING utf8mb4), CHAR(23481 USING utf8mb4), CHAR(37327 USING utf8mb4),
        CHAR(65292 USING utf8mb4),
        CHAR(21487 USING utf8mb4), CHAR(29233 USING utf8mb4),
        CHAR(22806 USING utf8mb4), CHAR(24335 USING utf8mb4)
    ),
    1, 
    1, 
    1,
    1, 
    NOW(), 
    NOW(), 
    0
),

-- 2. FILA斐乐童鞋BOA旋钮闪灯休闲运动鞋潮鞋
(
    'FILA' + CHAR(26000 USING utf8mb4) + CHAR(20048 USING utf8mb4) + CHAR(31461 USING utf8mb4) + CHAR(38795 USING utf8mb4) + 'BOA' + CHAR(26059 USING utf8mb4) + CHAR(38062 USING utf8mb4) + CHAR(38378 USING utf8mb4) + CHAR(28783 USING utf8mb4) + CHAR(20241 USING utf8mb4) + CHAR(38386 USING utf8mb4) + CHAR(36816 USING utf8mb4) + CHAR(21160 USING utf8mb4) + CHAR(38795 USING utf8mb4) + CHAR(28526 USING utf8mb4) + CHAR(38795 USING utf8mb4),
    'PROD-002', 
    4, -- 运动鞋分类
    2, -- FILA品牌
    1, 
    'https://picsum.photos/400/400?random=prod2', 
    224.00, 
    640.00, 
    120.00,
    300, 
    450, 
    CHAR(20799 USING utf8mb4) + CHAR(31461 USING utf8mb4) + CHAR(65292 USING utf8mb4) + CHAR(26102 USING utf8mb4) + CHAR(23578 USING utf8mb4) + CHAR(35774 USING utf8mb4) + CHAR(35745 USING utf8mb4),
    1, 
    1, 
    1,
    2, 
    NOW(), 
    NOW(), 
    0
),

-- 3. 施华洛世奇新款时尚耳环
(
    CHAR(26045 USING utf8mb4) + CHAR(21326 USING utf8mb4) + CHAR(27931 USING utf8mb4) + CHAR(19990 USING utf8mb4) + CHAR(22855 USING utf8mb4) + 'Swarovski' + CHAR(26032 USING utf8mb4) + CHAR(27454 USING utf8mb4) + CHAR(26102 USING utf8mb4) + CHAR(23578 USING utf8mb4) + CHAR(32819 USING utf8mb4) + CHAR(29615 USING utf8mb4),
    'PROD-003', 
    11, -- 珠宝配饰分类
    NULL, 
    1, 
    'https://picsum.photos/400/400?random=prod3', 
    359.00, 
    459.00, 
    180.00,
    200, 
    280, 
    CHAR(26045 USING utf8mb4) + CHAR(21326 USING utf8mb4) + CHAR(27931 USING utf8mb4) + CHAR(19990 USING utf8mb4) + CHAR(22855 USING utf8mb4) + CHAR(26032 USING utf8mb4) + CHAR(27454 USING utf8mb4) + CHAR(65292 USING utf8mb4) + CHAR(31934 USING utf8mb4) + CHAR(32654 USING utf8mb4) + CHAR(26102 USING utf8mb4) + CHAR(23578 USING utf8mb4),
    1, 
    1, 
    0,
    3, 
    NOW(), 
    NOW(), 
    0
),

-- 4. 小米手环6 NFC版
(
    CHAR(23567 USING utf8mb4) + CHAR(31859 USING utf8mb4) + CHAR(25163 USING utf8mb4) + CHAR(29615 USING utf8mb4) + '6 NFC' + CHAR(29256 USING utf8mb4),
    'PROD-004', 
    12, -- 数码配件
    NULL, 
    1, 
    'https://picsum.photos/400/400?random=prod4', 
    229.00, 
    249.00, 
    150.00,
    800, 
    3500, 
    CHAR(23567 USING utf8mb4) + CHAR(31859 USING utf8mb4) + CHAR(25163 USING utf8mb4) + CHAR(29615 USING utf8mb4) + '6 NFC' + CHAR(29256 USING utf8mb4) + CHAR(65292 USING utf8mb4) + CHAR(26234 USING utf8mb4) + CHAR(33021 USING utf8mb4) + CHAR(20581 USING utf8mb4) + CHAR(24247 USING utf8mb4) + CHAR(30417 USING utf8mb4) + CHAR(25511 USING utf8mb4),
    1, 
    1, 
    1,
    4, 
    NOW(), 
    NOW(), 
    0
),

-- 5. SK-II神仙水230ml经典限定版
(
    'SK-II' + CHAR(31070 USING utf8mb4) + CHAR(20185 USING utf8mb4) + CHAR(27700 USING utf8mb4) + '230ml' + CHAR(32463 USING utf8mb4) + CHAR(20856 USING utf8mb4) + CHAR(38480 USING utf8mb4) + CHAR(23450 USING utf8mb4) + CHAR(29256 USING utf8mb4),
    'PROD-005', 
    10, -- 美妆护肤
    NULL, 
    1, 
    'https://picsum.photos/400/400?random=prod5', 
    1299.00, 
    1690.00, 
    800.00,
    150, 
    520, 
    'SK-II' + CHAR(31070 USING utf8mb4) + CHAR(20185 USING utf8mb4) + CHAR(27700 USING utf8mb4) + CHAR(65292 USING utf8mb4) + CHAR(28145 USING utf8mb4) + CHAR(32932 USING utf8mb4) + CHAR(20462 USING utf8mb4) + CHAR(25252 USING utf8mb4),
    1, 
    1, 
    1,
    5, 
    NOW(), 
    NOW(), 
    0
),

-- 6. 阿迪达斯经典三叶草运动鞋
(
    CHAR(38463 USING utf8mb4) + CHAR(36842 USING utf8mb4) + CHAR(36798 USING utf8mb4) + CHAR(26031 USING utf8mb4) + CHAR(32463 USING utf8mb4) + CHAR(20856 USING utf8mb4) + CHAR(19977 USING utf8mb4) + CHAR(21494 USING utf8mb4) + CHAR(33609 USING utf8mb4) + CHAR(36816 USING utf8mb4) + CHAR(21160 USING utf8mb4) + CHAR(38795 USING utf8mb4),
    'PROD-006', 
    4, -- 运动鞋
    3, -- Adidas品牌
    1, 
    'https://picsum.photos/400/400?random=prod6', 
    569.00, 
    899.00, 
    300.00,
    400, 
    890, 
    CHAR(38463 USING utf8mb4) + CHAR(36842 USING utf8mb4) + CHAR(36798 USING utf8mb4) + CHAR(26031 USING utf8mb4) + CHAR(32463 USING utf8mb4) + CHAR(20856 USING utf8mb4) + CHAR(27454 USING utf8mb4) + CHAR(65292 USING utf8mb4) + CHAR(33298 USING utf8mb4) + CHAR(36866 USING utf8mb4) + CHAR(40718 USING utf8mb4) + CHAR(27454 USING utf8mb4),
    1, 
    1, 
    1,
    6, 
    NOW(), 
    NOW(), 
    0
),

-- 7. 戴森吹风机HD08专业护发
(
    CHAR(25140 USING utf8mb4) + CHAR(26862 USING utf8mb4) + CHAR(21561 USING utf8mb4) + CHAR(39118 USING utf8mb4) + CHAR(26426 USING utf8mb4) + 'HD08' + CHAR(19987 USING utf8mb4) + CHAR(19994 USING utf8mb4) + CHAR(25252 USING utf8mb4) + CHAR(21457 USING utf8mb4),
    'PROD-007', 
    13, -- 家电
    NULL, 
    1, 
    'https://picsum.photos/400/400?random=prod7', 
    2990.00, 
    3390.00, 
    2000.00,
    100, 
    180, 
    CHAR(25140 USING utf8mb4) + CHAR(26862 USING utf8mb4) + CHAR(21561 USING utf8mb4) + CHAR(39118 USING utf8mb4) + CHAR(26426 USING utf8mb4) + 'HD08' + CHAR(65292 USING utf8mb4) + CHAR(39640 USING utf8mb4) + CHAR(31471 USING utf8mb4) + CHAR(25252 USING utf8mb4) + CHAR(21457 USING utf8mb4) + CHAR(40657 USING utf8mb4) + CHAR(25216 USING utf8mb4),
    1, 
    1, 
    0,
    7, 
    NOW(), 
    NOW(), 
    0
),

-- 8. MAC魅可口红套装礼盒
(
    'MAC' + CHAR(39749 USING utf8mb4) + CHAR(21487 USING utf8mb4) + CHAR(21475 USING utf8mb4) + CHAR(32418 USING utf8mb4) + CHAR(22871 USING utf8mb4) + CHAR(35013 USING utf8mb4) + CHAR(31036 USING utf8mb4) + CHAR(30418 USING utf8mb4),
    'PROD-008', 
    9, -- 口红分类
    NULL, 
    1, 
    'https://picsum.photos/400/400?random=prod8', 
    399.00, 
    560.00, 
    220.00,
    300, 
    650, 
    'MAC' + CHAR(39749 USING utf8mb4) + CHAR(21487 USING utf8mb4) + CHAR(21475 USING utf8mb4) + CHAR(32418 USING utf8mb4) + CHAR(22871 USING utf8mb4) + CHAR(35013 USING utf8mb4) + CHAR(31036 USING utf8mb4) + CHAR(30418 USING utf8mb4) + CHAR(65292 USING utf8mb4) + CHAR(22810 USING utf8mb4) + CHAR(33394 USING utf8mb4) + CHAR(21487 USING utf8mb4) + CHAR(36873 USING utf8mb4),
    1, 
    1, 
    1,
    8, 
    NOW(), 
    NOW(), 
    0
);

SELECT '=== 推荐商品已同步到 product 表 ===' AS '';

-- ================================================
-- 第二部分：为所有店铺生成测试商品数据
-- ================================================

-- 查询所有店铺
SELECT '=== 开始为所有店铺生成测试商品 ===' AS '';

-- 为每个店铺生成10个测试商品
-- 首先获取所有店铺ID
SET @shop_count = (SELECT COUNT(*) FROM shop WHERE deleted = 0);
SELECT CONCAT('找到 ', @shop_count, ' 个店铺') AS '';

-- 店铺1的商品（如果存在）
INSERT INTO product (
    product_name, product_code, category_id, brand_id, shop_id, 
    main_image, price, original_price, cost_price, 
    stock, sales_count, description, status, is_recommend, 
    sort_order, create_time, update_time, deleted
)
SELECT 
    CONCAT(shop_name, '-', prod.name) as product_name,
    CONCAT('SHOP', s.id, '-P', prod.seq) as product_code,
    prod.category_id,
    prod.brand_id,
    s.id as shop_id,
    prod.main_image,
    prod.price,
    prod.original_price,
    prod.cost_price,
    prod.stock,
    prod.sales_count,
    CONCAT(shop_name, prod.description) as description,
    1 as status,
    prod.is_recommend,
    prod.seq as sort_order,
    NOW() as create_time,
    NOW() as update_time,
    0 as deleted
FROM shop s
CROSS JOIN (
    -- 生成10个不同的商品模板
    SELECT 1 as seq, CHAR(32431 USING utf8mb4)+CHAR(32654 USING utf8mb4)+CHAR(38795 USING utf8mb4) as name, 4 as category_id, 2 as brand_id, 
           'https://picsum.photos/300/300?random=1' as main_image, 399.00 as price, 599.00 as original_price, 200.00 as cost_price,
           CHAR(65292 USING utf8mb4)+CHAR(33298 USING utf8mb4)+CHAR(36866 USING utf8mb4)+CHAR(26102 USING utf8mb4)+CHAR(23578 USING utf8mb4) as description,
           500 as stock, FLOOR(100 + RAND() * 500) as sales_count, 1 as is_recommend
    UNION ALL
    SELECT 2, CHAR(20紫 USING utf8mb4)+CHAR(32433 USING utf8mb4)+CHAR(29275 USING utf8mb4), 10, NULL,
           'https://picsum.photos/300/300?random=2', 299.00, 450.00, 150.00,
           CHAR(65292 USING utf8mb4)+CHAR(28070 USING utf8mb4)+CHAR(28369 USING utf8mb4)+CHAR(20445 USING utf8mb4)+CHAR(27700 USING utf8mb4),
           300, FLOOR(100 + RAND() * 500), 0
    UNION ALL
    SELECT 3, CHAR(29275 USING utf8mb4)+CHAR(26381 USING utf8mb4)+CHAR(36830 USING utf8mb4)+CHAR(34966 USING utf8mb4), 6, 3,
           'https://picsum.photos/300/300?random=3', 199.00, 299.00, 80.00,
           CHAR(65292 USING utf8mb4)+CHAR(32431 USING utf8mb4)+CHAR(26825 USING utf8mb4)+CHAR(33298 USING utf8mb4)+CHAR(36866 USING utf8mb4),
           800, FLOOR(200 + RAND() * 1000), 1
    UNION ALL
    SELECT 4, CHAR(21475 USING utf8mb4)+CHAR(32418 USING utf8mb4)+CHAR(22871 USING utf8mb4)+CHAR(35013 USING utf8mb4), 9, NULL,
           'https://picsum.photos/300/300?random=4', 159.00, 260.00, 80.00,
           CHAR(65292 USING utf8mb4)+CHAR(28369 USING utf8mb4)+CHAR(20037 USING utf8mb4)+CHAR(26174 USING utf8mb4)+CHAR(33394 USING utf8mb4),
           400, FLOOR(150 + RAND() * 600), 1
    UNION ALL
    SELECT 5, CHAR(26234 USING utf8mb4)+CHAR(33021 USING utf8mb4)+CHAR(25163 USING utf8mb4)+CHAR(29615 USING utf8mb4), 12, NULL,
           'https://picsum.photos/300/300?random=5', 189.00, 249.00, 100.00,
           CHAR(65292 USING utf8mb4)+CHAR(20581 USING utf8mb4)+CHAR(24247 USING utf8mb4)+CHAR(30417 USING utf8mb4)+CHAR(25511 USING utf8mb4),
           600, FLOOR(300 + RAND() * 800), 1
    UNION ALL
    SELECT 6, CHAR(31354 USING utf8mb4)+CHAR(32908 USING utf8mb4)+CHAR(33590 USING utf8mb4), 13, NULL,
           'https://picsum.photos/300/300?random=6', 89.00, 129.00, 45.00,
           CHAR(65292 USING utf8mb4)+CHAR(20581 USING utf8mb4)+CHAR(33021 USING utf8mb4)+CHAR(33829 USING utf8mb4),
           1000, FLOOR(500 + RAND() * 1500), 0
    UNION ALL
    SELECT 7, CHAR(29275 USING utf8mb4)+CHAR(26381 USING utf8mb4)+CHAR(22806 USING utf8mb4)+CHAR(20811 USING utf8mb4), 6, 3,
           'https://picsum.photos/300/300?random=7', 259.00, 399.00, 130.00,
           CHAR(65292 USING utf8mb4)+CHAR(20248 USING utf8mb4)+CHAR(20908 USING utf8mb4)+CHAR(26102 USING utf8mb4)+CHAR(23578 USING utf8mb4),
           450, FLOOR(200 + RAND() * 700), 1
    UNION ALL
    SELECT 8, CHAR(29275 USING utf8mb4)+CHAR(26426 USING utf8mb4)+CHAR(26381 USING utf8mb4), 7, NULL,
           'https://picsum.photos/300/300?random=8', 149.00, 229.00, 70.00,
           CHAR(65292 USING utf8mb4)+CHAR(22810 USING utf8mb4)+CHAR(27454 USING utf8mb4)+CHAR(21487 USING utf8mb4)+CHAR(36873 USING utf8mb4),
           700, FLOOR(300 + RAND() * 900), 0
    UNION ALL
    SELECT 9, CHAR(38795 USING utf8mb4)+CHAR(23376 USING utf8mb4), 8, NULL,
           'https://picsum.photos/300/300?random=9', 499.00, 699.00, 250.00,
           CHAR(65292 USING utf8mb4)+CHAR(30495 USING utf8mb4)+CHAR(26448 USING utf8mb4)+CHAR(38795 USING utf8mb4),
           250, FLOOR(100 + RAND() * 400), 1
    UNION ALL
    SELECT 10, CHAR(20581 USING utf8mb4)+CHAR(30005 USING utf8mb4)+CHAR(23453 USING utf8mb4)+CHAR(29579 USING utf8mb4)+CHAR(35013 USING utf8mb4), 12, NULL,
           'https://picsum.photos/300/300?random=10', 119.00, 168.00, 60.00,
           CHAR(65292 USING utf8mb4)+CHAR(22823 USING utf8mb4)+CHAR(23481 USING utf8mb4)+CHAR(37327 USING utf8mb4)+CHAR(24555 USING utf8mb4)+CHAR(20415 USING utf8mb4),
           550, FLOOR(200 + RAND() * 600), 0
) as prod
WHERE s.deleted = 0
  AND s.id > 0; -- 确保店铺ID有效

SELECT CONCAT('=== 成功为所有店铺生成测试商品 ===') AS '';

-- 统计结果
SELECT 
    s.shop_name as '店铺名称',
    COUNT(p.id) as '商品数量'
FROM shop s
LEFT JOIN product p ON s.id = p.shop_id
WHERE s.deleted = 0
GROUP BY s.id, s.shop_name
ORDER BY s.id;

SELECT '=== 数据生成完成 ===' AS '';

-- 查看总体统计
SELECT 
    '总商品数' as '统计项',
    COUNT(*) as '数量'
FROM product
WHERE deleted = 0
UNION ALL
SELECT 
    '推荐商品数',
    COUNT(*)
FROM product
WHERE is_recommend = 1 AND deleted = 0
UNION ALL
SELECT 
    '热销商品数',
    COUNT(*)
FROM product
WHERE is_hot = 1 AND deleted = 0;
