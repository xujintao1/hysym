-- User Profile Enhancement SQL

-- 1. Add member_user columns
ALTER TABLE member_user ADD COLUMN birthday DATE;
ALTER TABLE member_user ADD COLUMN province VARCHAR(50);
ALTER TABLE member_user ADD COLUMN city VARCHAR(50);
ALTER TABLE member_user ADD COLUMN district VARCHAR(50);
ALTER TABLE member_user ADD COLUMN interests VARCHAR(500);
ALTER TABLE member_user ADD COLUMN latitude DECIMAL(10,6);
ALTER TABLE member_user ADD COLUMN longitude DECIMAL(10,6);
ALTER TABLE member_user ADD COLUMN location_updated_at DATETIME;
ALTER TABLE member_user ADD COLUMN profile_complete INT DEFAULT 0;
ALTER TABLE member_user ADD COLUMN profile_rewarded INT DEFAULT 0;

-- 2. Create user_behavior table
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

-- 3. Create interest_tags table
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

-- 4. Insert interest tags
INSERT IGNORE INTO interest_tags (name, category, sort_order) VALUES
('Fashion', 'shopping', 1),
('Electronics', 'shopping', 2),
('Beauty', 'shopping', 3),
('Baby', 'shopping', 4),
('Home', 'shopping', 5),
('Chinese Food', 'food', 10),
('Western Food', 'food', 11),
('Japanese Food', 'food', 12),
('BBQ', 'food', 13),
('Dessert', 'food', 14),
('Movie', 'entertainment', 20),
('KTV', 'entertainment', 21),
('Gaming', 'entertainment', 22),
('Books', 'entertainment', 23),
('Fitness', 'sports', 30),
('Swimming', 'sports', 31),
('Ball Sports', 'sports', 32),
('Yoga', 'sports', 33),
('Salon', 'lifestyle', 40),
('Kids', 'lifestyle', 41),
('Pets', 'lifestyle', 42),
('Photography', 'lifestyle', 43);

-- 5. Create profile_rewards table
CREATE TABLE IF NOT EXISTS profile_rewards (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  reward_type VARCHAR(50) NOT NULL,
  points INT NOT NULL,
  description VARCHAR(200),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Add points rules
INSERT IGNORE INTO points_rule (rule_name, rule_type, points, valid_days, description, status, create_time, update_time)
VALUES 
('Profile Basic Info', 'PROFILE_BASIC', 50, 0, 'Complete basic info reward', 1, NOW(), NOW()),
('Profile Birthday', 'PROFILE_BIRTHDAY', 20, 0, 'Complete birthday reward', 1, NOW(), NOW()),
('Profile Location', 'PROFILE_LOCATION', 20, 0, 'Complete location reward', 1, NOW(), NOW()),
('Profile Interests', 'PROFILE_INTERESTS', 30, 0, 'Complete interests reward', 1, NOW(), NOW()),
('Profile GPS', 'PROFILE_GPS', 30, 0, 'GPS authorization reward', 1, NOW(), NOW());
