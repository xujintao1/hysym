-- 商户导航功能数据库脚本

-- 修改shop表，添加商户导航所需字段
ALTER TABLE `shop` 
ADD COLUMN `category` VARCHAR(50) DEFAULT '全部' COMMENT '分类（全部、儿童、娱乐、生活、购物、餐饮等）' AFTER `business_hours`,
ADD COLUMN `floor` VARCHAR(10) DEFAULT '1F' COMMENT '楼层（如：1F、2F、3F、4F等）' AFTER `category`,
ADD COLUMN `location` VARCHAR(50) DEFAULT NULL COMMENT '具体位置（如：1F-1065）' AFTER `floor`,
ADD COLUMN `longitude` VARCHAR(20) DEFAULT NULL COMMENT '经度' AFTER `location`,
ADD COLUMN `latitude` VARCHAR(20) DEFAULT NULL COMMENT '纬度' AFTER `longitude`,
ADD COLUMN `sort_order` INT DEFAULT 0 COMMENT '排序' AFTER `latitude`;

-- 插入测试数据
INSERT INTO `shop` 
(`shop_name`, `shop_logo`, `shop_desc`, `contact_phone`, `address`, `business_hours`, `category`, `floor`, `location`, `longitude`, `latitude`, `sort_order`, `status`, `deleted`) 
VALUES
('361°', 'https://example.com/logos/361.png', '时尚运动', '0571-12345678', '杭州市滨江区商贸城', '周一~周四 09:30-21:30，周五~周六 09:30-22:00', '购物', '1F', '1F-1065', '120.1234', '30.1234', 1, 1, 0),
('8号站台', 'https://example.com/logos/8platform.png', '少淑女', '0571-12345679', '杭州市滨江区商贸城', '10:00-22:00', '购物', '2F', '2F-2028', '120.1235', '30.1235', 2, 1, 0),
('Ace潮饰', 'https://example.com/logos/ace.png', '其他配饰店', '0571-12345680', '杭州市滨江区商贸城', '10:00-22:00', '购物', '1F', '1F-1073', '120.1236', '30.1236', 3, 1, 0),
('adidas', 'https://example.com/logos/adidas.png', '专业运动', '0571-12345681', '杭州市滨江区商贸城', '09:00-22:00', '购物', '1F', '1F-1020,1F-1021', '120.1237', '30.1237', 4, 1, 0),
('ANTA', 'https://example.com/logos/anta.png', '时尚运动', '0571-12345682', '杭州市滨江区商贸城', '09:00-22:00', '购物', '1F', '1F-1060,1F-1062', '120.1238', '30.1238', 5, 1, 0),
('Apple', 'https://example.com/logos/apple.png', '数码单品', '0571-12345683', '杭州市滨江区商贸城', '10:00-21:00', '购物', '1F', '1F-1013', '120.1239', '30.1239', 6, 1, 0),
('爱装', 'https://example.com/logos/aizhuang.png', '淑女', '0571-12345684', '杭州市滨江区商贸城', '10:00-22:00', '购物', '2F', '2F-2027', '120.1240', '30.1240', 7, 1, 0),
('海底捞火锅', 'https://example.com/logos/haidilao.png', '火锅', '0571-12345685', '杭州市滨江区商贸城', '11:00-23:00', '餐饮', '3F', '3F-3001', '120.1241', '30.1241', 8, 1, 0),
('星巴克', 'https://example.com/logos/starbucks.png', '咖啡', '0571-12345686', '杭州市滨江区商贸城', '07:00-22:00', '餐饮', '1F', '1F-1001', '120.1242', '30.1242', 9, 1, 0),
('儿童乐园', 'https://example.com/logos/kids.png', '儿童游乐', '0571-12345687', '杭州市滨江区商贸城', '10:00-21:00', '儿童', '4F', '4F-4001', '120.1243', '30.1243', 10, 1, 0),
('影院IMAX', 'https://example.com/logos/cinema.png', '电影院', '0571-12345688', '杭州市滨江区商贸城', '09:00-24:00', '娱乐', '4F', '4F-4010', '120.1244', '30.1244', 11, 1, 0),
('生活超市', 'https://example.com/logos/market.png', '超市', '0571-12345689', '杭州市滨江区商贸城', '08:00-22:00', '生活', '1F', '1F-1050', '120.1245', '30.1245', 12, 1, 0);
