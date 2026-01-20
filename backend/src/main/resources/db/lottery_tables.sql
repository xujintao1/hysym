-- Lottery tables

CREATE TABLE IF NOT EXISTS `lottery_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `cost_points` int NOT NULL DEFAULT 10,
  `daily_limit` int NOT NULL DEFAULT 3,
  `total_limit` int DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1,
  `image` varchar(255) DEFAULT NULL,
  `rules` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `lottery_prize` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `lottery_id` bigint NOT NULL,
  `name` varchar(100) NOT NULL,
  `type` varchar(20) NOT NULL,
  `value` int DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `probability` decimal(5,2) NOT NULL DEFAULT 0.00,
  `stock` int DEFAULT NULL,
  `used_count` int NOT NULL DEFAULT 0,
  `sort_order` int NOT NULL DEFAULT 0,
  `status` tinyint NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_lottery_id` (`lottery_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `lottery_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `lottery_id` bigint NOT NULL,
  `prize_id` bigint DEFAULT NULL,
  `prize_name` varchar(100) DEFAULT NULL,
  `prize_type` varchar(20) DEFAULT NULL,
  `prize_value` int DEFAULT NULL,
  `cost_points` int NOT NULL DEFAULT 0,
  `status` tinyint NOT NULL DEFAULT 0,
  `receive_time` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_lottery_id` (`lottery_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
