-- 用户个人资料扩展表结构
-- 功能：支持用户完善个人信息（生日、地区、兴趣标签、位置等）
-- 适用于：MySQL 5.7+

-- 1. 扩展 member_user 表字段（使用存储过程安全添加）
DELIMITER //
DROP PROCEDURE IF EXISTS add_profile_columns//
CREATE PROCEDURE add_profile_columns()
BEGIN
    -- 添加 birthday 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'birthday') THEN
        ALTER TABLE member_user ADD COLUMN birthday DATE COMMENT '生日';
    END IF;
    
    -- 添加 province 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'province') THEN
        ALTER TABLE member_user ADD COLUMN province VARCHAR(50) COMMENT '省份';
    END IF;
    
    -- 添加 city 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'city') THEN
        ALTER TABLE member_user ADD COLUMN city VARCHAR(50) COMMENT '城市';
    END IF;
    
    -- 添加 district 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'district') THEN
        ALTER TABLE member_user ADD COLUMN district VARCHAR(50) COMMENT '区县';
    END IF;
    
    -- 添加 interests 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'interests') THEN
        ALTER TABLE member_user ADD COLUMN interests VARCHAR(500) COMMENT '兴趣标签（JSON格式）';
    END IF;
    
    -- 添加 latitude 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'latitude') THEN
        ALTER TABLE member_user ADD COLUMN latitude DECIMAL(10,6) COMMENT '纬度';
    END IF;
    
    -- 添加 longitude 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'longitude') THEN
        ALTER TABLE member_user ADD COLUMN longitude DECIMAL(10,6) COMMENT '经度';
    END IF;
    
    -- 添加 location_updated_at 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'location_updated_at') THEN
        ALTER TABLE member_user ADD COLUMN location_updated_at DATETIME COMMENT '位置更新时间';
    END IF;
    
    -- 添加 profile_complete 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'profile_complete') THEN
        ALTER TABLE member_user ADD COLUMN profile_complete INT DEFAULT 0 COMMENT '资料完善度（0-100）';
    END IF;
    
    -- 添加 profile_rewarded 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_user' AND column_name = 'profile_rewarded') THEN
        ALTER TABLE member_user ADD COLUMN profile_rewarded INT DEFAULT 0 COMMENT '是否已领取奖励';
    END IF;
END//
DELIMITER ;

-- 执行存储过程
CALL add_profile_columns();

-- 清理存储过程
DROP PROCEDURE IF EXISTS add_profile_columns;

-- 2. 添加索引（忽略已存在错误）
-- 注意：如果索引已存在会报错，可以忽略

-- 3. 创建用户行为记录表（用于分析消费习惯）
CREATE TABLE IF NOT EXISTS user_behavior (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  behavior_type VARCHAR(50) NOT NULL COMMENT '行为类型：view_product, add_cart, purchase, search, favorite',
  target_id BIGINT COMMENT '目标ID（商品ID、店铺ID等）',
  target_type VARCHAR(50) COMMENT '目标类型：product, shop, category',
  duration INT COMMENT '停留时长（秒）',
  extra_data JSON COMMENT '额外数据（JSON格式）',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_user_behavior (user_id, behavior_type, created_at),
  INDEX idx_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为记录表';

-- 4. 创建兴趣标签字典表
CREATE TABLE IF NOT EXISTS interest_tags (
  id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
  name VARCHAR(50) NOT NULL COMMENT '标签名称',
  category VARCHAR(50) COMMENT '标签分类：shopping, food, entertainment, sports, lifestyle',
  icon VARCHAR(200) COMMENT '图标URL',
  sort_order INT DEFAULT 0 COMMENT '排序',
  status INT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='兴趣标签字典表';

-- 5. 插入默认兴趣标签
INSERT INTO interest_tags (name, category, sort_order) VALUES
-- 购物类
('品牌服饰', 'shopping', 1),
('数码电子', 'shopping', 2),
('美妆护肤', 'shopping', 3),
('母婴用品', 'shopping', 4),
('家居生活', 'shopping', 5),
-- 美食类
('中餐', 'food', 10),
('西餐', 'food', 11),
('日韩料理', 'food', 12),
('火锅烧烤', 'food', 13),
('甜品饮品', 'food', 14),
-- 娱乐类
('电影', 'entertainment', 20),
('KTV', 'entertainment', 21),
('游戏电玩', 'entertainment', 22),
('书店', 'entertainment', 23),
-- 运动类
('健身', 'sports', 30),
('游泳', 'sports', 31),
('球类运动', 'sports', 32),
('瑜伽舞蹈', 'sports', 33),
-- 生活类
('美容美发', 'lifestyle', 40),
('亲子', 'lifestyle', 41),
('宠物', 'lifestyle', 42),
('摄影', 'lifestyle', 43)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- 6. 创建资料完善度奖励记录表
CREATE TABLE IF NOT EXISTS profile_rewards (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  reward_type VARCHAR(50) NOT NULL COMMENT '奖励类型：basic_info, birthday, location, interests',
  points INT NOT NULL COMMENT '奖励积分',
  description VARCHAR(200) COMMENT '奖励描述',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资料完善奖励记录表';

-- 7. 添加资料完善积分规则（如果不存在）
INSERT INTO points_rule (rule_name, rule_type, points, valid_days, description, status, create_time, update_time)
SELECT '完善基础信息', 'PROFILE_BASIC', 50, 0, '完善昵称、头像、性别可获得积分奖励', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM points_rule WHERE rule_type = 'PROFILE_BASIC');

INSERT INTO points_rule (rule_name, rule_type, points, valid_days, description, status, create_time, update_time)
SELECT '完善生日信息', 'PROFILE_BIRTHDAY', 20, 0, '填写生日信息可获得积分奖励', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM points_rule WHERE rule_type = 'PROFILE_BIRTHDAY');

INSERT INTO points_rule (rule_name, rule_type, points, valid_days, description, status, create_time, update_time)
SELECT '完善地区信息', 'PROFILE_LOCATION', 20, 0, '填写省市区信息可获得积分奖励', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM points_rule WHERE rule_type = 'PROFILE_LOCATION');

INSERT INTO points_rule (rule_name, rule_type, points, valid_days, description, status, create_time, update_time)
SELECT '完善兴趣标签', 'PROFILE_INTERESTS', 30, 0, '选择兴趣标签可获得积分奖励', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM points_rule WHERE rule_type = 'PROFILE_INTERESTS');

INSERT INTO points_rule (rule_name, rule_type, points, valid_days, description, status, create_time, update_time)
SELECT '授权位置信息', 'PROFILE_GPS', 30, 0, '授权GPS定位可获得积分奖励', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM points_rule WHERE rule_type = 'PROFILE_GPS');
