-- ================================================
-- 主题标签表（用于首页潮玩二次元等专题区域）
-- ================================================

-- 1. 创建主题标签表
DROP TABLE IF EXISTS `theme_tag`;
CREATE TABLE `theme_tag` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主题标签ID',
  `tag_name` VARCHAR(100) NOT NULL COMMENT '标签名称',
  `tag_type` VARCHAR(50) NOT NULL COMMENT '标签类型',
  `icon_url` VARCHAR(500) DEFAULT NULL COMMENT '标签图标URL',
  `category_id` BIGINT(20) DEFAULT NULL COMMENT '关联品类ID',
  `keywords` VARCHAR(500) DEFAULT NULL COMMENT '关键词（用于商品匹配，多个用逗号分隔）',
  `link_type` VARCHAR(20) DEFAULT 'page' COMMENT '跳转链接类型（page-小程序页面, url-外部链接, category-品类页）',
  `link_url` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
  `sort_order` INT(11) DEFAULT 0 COMMENT '排序权重（数字越大越靠前）',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（0-禁用, 1-启用）',
  `section` VARCHAR(50) NOT NULL COMMENT '所属区域（anime-潮玩二次元, lifestyle-生活服务, food-美食）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_section_status` (`section`, `status`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='主题标签表';

-- ================================================
-- 测试数据
-- ================================================

-- 2. 潮玩二次元区域标签（5个）
INSERT INTO `theme_tag` (`tag_name`, `tag_type`, `icon_url`, `category_id`, `keywords`, `link_type`, `link_url`, `sort_order`, `status`, `section`) VALUES
('次元小站', 'anime_station', '/uploads/icons/anime-tag1.svg', 100, '动漫,二次元,手办,模型', 'category', '/pages/category/detail?type=anime', 5, 1, 'anime'),
('美瞳次元站', 'beauty_lens', '/uploads/icons/anime-tag2.svg', 61, '美瞳,隐形眼镜,彩瞳', 'category', '/pages/category/detail?type=beauty', 4, 1, 'anime'),
('厨门美妆站', 'makeup_station', '/uploads/icons/anime-tag3.svg', 61, '美妆,化妆品,彩妆', 'category', '/pages/category/detail?type=beauty', 3, 1, 'anime'),
('幻门次元站', 'fantasy_station', '/uploads/icons/anime-tag4.svg', 100, 'JK,制服,Cosplay,汉服', 'category', '/pages/category/detail?type=fashion', 2, 1, 'anime'),
('武汉次元站', 'wuhan_station', '/uploads/icons/anime-tag5.svg', NULL, '本地,活动,展会', 'page', '/pages/local/wuhan', 1, 1, 'anime');

-- 3. 生活服务区域标签（3个）
INSERT INTO `theme_tag` (`tag_name`, `tag_type`, `icon_url`, `category_id`, `keywords`, `link_type`, `link_url`, `sort_order`, `status`, `section`) VALUES
('生活服务', 'lifestyle', '/uploads/icons/lifestyle-1.svg', 72, '家居,日用,生活', 'category', '/pages/category/detail?type=home', 3, 1, 'lifestyle'),
('门店服务', 'store_service', '/uploads/icons/lifestyle-2.svg', NULL, '洗衣,停车,缴费', 'page', '/pages/service/index', 2, 1, 'lifestyle'),
('本地生活', 'local_life', '/uploads/icons/lifestyle-3.svg', NULL, '本地,周边,优惠', 'page', '/pages/local/index', 1, 1, 'lifestyle');

-- 4. 美食区域标签（3个）
INSERT INTO `theme_tag` (`tag_name`, `tag_type`, `icon_url`, `category_id`, `keywords`, `link_type`, `link_url`, `sort_order`, `status`, `section`) VALUES
('美食推荐', 'food_recommend', '/uploads/icons/food-1.svg', 78, '食品,零食,饮料', 'category', '/pages/category/detail?type=food', 3, 1, 'food'),
('餐饮优惠', 'food_coupon', '/uploads/icons/food-2.svg', NULL, '餐饮,优惠券,折扣', 'page', '/pages/food/coupon', 2, 1, 'food'),
('特色小吃', 'food_snack', '/uploads/icons/food-3.svg', 78, '小吃,特产,地方', 'category', '/pages/category/detail?type=snack', 1, 1, 'food');

-- ================================================
-- 数据验证查询
-- ================================================

-- 查看潮玩二次元区域的标签
SELECT 
    id,
    tag_name AS '标签名称',
    tag_type AS '标签类型',
    keywords AS '关键词',
    link_url AS '跳转链接',
    sort_order AS '排序',
    status AS '状态'
FROM theme_tag
WHERE section = 'anime'
ORDER BY sort_order DESC;

-- 统计各区域的标签数量
SELECT 
    section AS '区域',
    COUNT(*) AS '标签数量',
    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS '启用数量'
FROM theme_tag
GROUP BY section;

SELECT '=== 主题标签数据初始化完成 ===' AS '';
