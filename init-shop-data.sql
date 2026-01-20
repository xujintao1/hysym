-- ========================================
-- 商铺测试数据初始化
-- ========================================

USE mall_member;
SET NAMES utf8mb4;

-- 清空旧数据（可选）
-- TRUNCATE TABLE shop;

-- 插入商铺测试数据（对应"大牌精选"区域）
INSERT INTO shop (shop_name, shop_logo, shop_desc, contact_phone, address, business_hours, status, create_time, update_time) VALUES
('ELLASSAY歌力思', 'https://picsum.photos/100/100?text=ELLASSAY', '精选款2折起', '400-888-8888', '一楼中庭A区', '10:00-22:00', 1, NOW(), NOW()),
('NIKE耐克旗舰店', 'https://picsum.photos/100/100?text=NIKE', '运动新品', '400-666-6666', '二楼运动区', '10:00-22:00', 1, NOW(), NOW()),
('Apple苹果专卖店', 'https://picsum.photos/100/100?text=Apple', '科技先锋', '400-777-7777', '三楼数码区', '10:00-22:00', 1, NOW(), NOW()),
('雅诗兰黛', 'https://picsum.photos/100/100?text=Estee', '国际大牌', '400-555-5555', '一楼美妆区', '10:00-22:00', 1, NOW(), NOW()),
('Zara时尚', 'https://picsum.photos/100/100?text=ZARA', '快时尚', '400-444-4444', '二楼服饰区', '10:00-22:00', 1, NOW(), NOW()),
('优衣库', 'https://picsum.photos/100/100?text=UNIQLO', '简约生活', '400-333-3333', '二楼服饰区', '10:00-22:00', 1, NOW(), NOW()),
('SK-II', 'https://picsum.photos/100/100?text=SK-II', '护肤专家', '400-222-2222', '一楼美妆区', '10:00-22:00', 1, NOW(), NOW()),
('阿迪达斯', 'https://picsum.photos/100/100?text=adidas', '运动品牌', '400-111-1111', '二楼运动区', '10:00-22:00', 1, NOW(), NOW()),
('兰蔻', 'https://picsum.photos/100/100?text=Lancome', '法国美妆', '400-999-9999', '一楼美妆区', '10:00-22:00', 1, NOW(), NOW()),
('华为体验店', 'https://picsum.photos/100/100?text=HUAWEI', '国货之光', '400-1234-5678', '三楼数码区', '10:00-22:00', 1, NOW(), NOW()),
('迪奥', 'https://picsum.photos/100/100?text=Dior', '奢华品牌', '400-2345-6789', '一楼精品区', '10:00-22:00', 1, NOW(), NOW()),
('李宁', 'https://picsum.photos/100/100?text=LI-NING', '中国运动', '400-3456-7890', '二楼运动区', '10:00-22:00', 1, NOW(), NOW()),
('海蓝之谜', 'https://picsum.photos/100/100?text=LaMer', '奢华护肤', '400-4567-8901', '一楼美妆区', '10:00-22:00', 1, NOW(), NOW()),
('小米之家', 'https://picsum.photos/100/100?text=MI', '智能生活', '400-5678-9012', '三楼数码区', '10:00-22:00', 1, NOW(), NOW()),
('新百伦', 'https://picsum.photos/100/100?text=NB', '美国运动', '400-6789-0123', '二楼运动区', '10:00-22:00', 1, NOW(), NOW());

-- 验证数据
SELECT '========== 商铺数据 ==========' AS info;

SELECT 
  id AS 'ID',
  shop_name AS '商铺名称',
  shop_desc AS '描述',
  address AS '位置',
  business_hours AS '营业时间',
  CASE status WHEN 1 THEN '营业中' ELSE '停业' END AS '状态'
FROM shop
ORDER BY id;

SELECT '✅ 商铺数据初始化完成！' AS 状态;
