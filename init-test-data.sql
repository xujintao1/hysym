-- 插入测试品牌数据
INSERT INTO brands (name, logo, description, sort_order, status) VALUES
('苹果', '/images/brands/apple.png', '苹果公司', 1, 1),
('华为', '/images/brands/huawei.png', '华为技术有限公司', 2, 1),
('小米', '/images/brands/xiaomi.png', '小米科技', 3, 1);

-- 插入测试店铺数据
INSERT INTO shops (name, description, logo, location, phone, status) VALUES
('旗舰店', '官方旗舰店', '/images/shops/flagship.png', '北京市朝阳区', '010-12345678', 1),
('体验店', '线下体验店', '/images/shops/experience.png', '上海市浦东新区', '021-87654321', 1);
