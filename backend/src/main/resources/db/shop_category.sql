-- 店铺分类表
CREATE TABLE IF NOT EXISTS `shop_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID，0为顶级分类',
  `icon` VARCHAR(255) DEFAULT NULL COMMENT '图标（Emoji或URL）',
  `sort_order` INT DEFAULT 0 COMMENT '排序权重，数字越小越靠前',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺分类表';

-- 初始化一些默认数据
INSERT INTO `shop_category` (`name`, `parent_id`, `icon`, `sort_order`, `status`) VALUES
('餐饮美食', 0, '🍔', 1, 1),
('服装鞋包', 0, '👗', 2, 1),
('数码电器', 0, '📱', 3, 1),
('美妆护肤', 0, '💄', 4, 1),
('生活服务', 0, '🏠', 5, 1),
('休闲娱乐', 0, '🎮', 6, 1);

-- 添加子分类
INSERT INTO `shop_category` (`name`, `parent_id`, `icon`, `sort_order`, `status`) VALUES
('中餐', 1, '🍜', 1, 1),
('西餐', 1, '🍕', 2, 1),
('快餐小吃', 1, '🍟', 3, 1),
('咖啡饮品', 1, '☕', 4, 1),
('烘焙甜品', 1, '🍰', 5, 1),
('女装', 2, '👗', 1, 1),
('男装', 2, '👔', 2, 1),
('鞋靴', 2, '👟', 3, 1),
('箱包', 2, '👜', 4, 1),
('手机', 3, '📱', 1, 1),
('电脑', 3, '💻', 2, 1),
('家电', 3, '🔌', 3, 1);

-- 如果shop表还没有category_id字段，添加它
-- ALTER TABLE `shop` ADD COLUMN `category_id` BIGINT DEFAULT NULL COMMENT '店铺分类ID' AFTER `shop_type`;
