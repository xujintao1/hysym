-- 用户个人资料扩展（简化版SQL）
-- 适用于MySQL 8.0

-- 1. 添加member_user表字段（如果已存在会报错，可忽略）
ALTER TABLE member_user ADD COLUMN birthday DATE COMMENT '生日';
ALTER TABLE member_user ADD COLUMN province VARCHAR(50) COMMENT '省份';
ALTER TABLE member_user ADD COLUMN city VARCHAR(50) COMMENT '城市';
ALTER TABLE member_user ADD COLUMN district VARCHAR(50) COMMENT '区县';
ALTER TABLE member_user ADD COLUMN interests VARCHAR(500) COMMENT '兴趣标签JSON';
ALTER TABLE member_user ADD COLUMN latitude DECIMAL(10,6) COMMENT '纬度';
ALTER TABLE member_user ADD COLUMN longitude DECIMAL(10,6) COMMENT '经度';
ALTER TABLE member_user ADD COLUMN location_updated_at DATETIME COMMENT '位置更新时间';
ALTER TABLE member_user ADD COLUMN profile_complete INT DEFAULT 0 COMMENT '资料完善度';
ALTER TABLE member_user ADD COLUMN profile_rewarded INT DEFAULT 0 COMMENT '是否已领取奖励';

-- 2. 创建用户行为记录表
CREATE TABLE IF NOT EXISTS user_behavior (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  behavior_type VARCHAR(50) NOT NULL,
  target_id BIGINT,
  target_type VARCHAR(50),
  duration INT,
  extra_data JSON,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_behavior (user_id, behavior_type, created_at),
  INDEX idx_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 创建兴趣标签字典表
CREATE TABLE IF NOT EXISTS interest_tags (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  category VARCHAR(50),
  icon VARCHAR(200),
  sort_order INT DEFAULT 0,
  status INT DEFAULT 1,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 插入默认兴趣标签
INSERT IGNORE INTO interest_tags (name, category, sort_order) VALUES
('品牌服饰', 'shopping', 1),
('数码电子', 'shopping', 2),
('美妆护肤', 'shopping', 3),
('母婴用品', 'shopping', 4),
('家居生活', 'shopping', 5),
('中餐', 'food', 10),
('西餐', 'food', 11),
('日韩料理', 'food', 12),
('火锅烧烤', 'food', 13),
('甜品饮品', 'food', 14),
('电影', 'entertainment', 20),
('KTV', 'entertainment', 21),
('游戏电玩', 'entertainment', 22),
('书店', 'entertainment', 23),
('健身', 'sports', 30),
('游泳', 'sports', 31),
('球类运动', 'sports', 32),
('瑜伽舞蹈', 'sports', 33),
('美容美发', 'lifestyle', 40),
('亲子', 'lifestyle', 41),
('宠物', 'lifestyle', 42),
('摄影', 'lifestyle', 43);

-- 5. 创建资料奖励记录表
CREATE TABLE IF NOT EXISTS profile_rewards (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  reward_type VARCHAR(50) NOT NULL,
  points INT NOT NULL,
  description VARCHAR(200),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 添加资料完善积分规则
INSERT IGNORE INTO points_rule (rule_name, rule_type, points, valid_days, description, status, create_time, update_time)
VALUES 
('完善基础信息', 'PROFILE_BASIC', 50, 0, '完善昵称、头像、性别可获得积分奖励', 1, NOW(), NOW()),
('完善生日信息', 'PROFILE_BIRTHDAY', 20, 0, '填写生日信息可获得积分奖励', 1, NOW(), NOW()),
('完善地区信息', 'PROFILE_LOCATION', 20, 0, '填写省市区信息可获得积分奖励', 1, NOW(), NOW()),
('完善兴趣标签', 'PROFILE_INTERESTS', 30, 0, '选择兴趣标签可获得积分奖励', 1, NOW(), NOW()),
('授权位置信息', 'PROFILE_GPS', 30, 0, '授权GPS定位可获得积分奖励', 1, NOW(), NOW());
