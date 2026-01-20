-- 活动报名功能数据库表

-- 1. 创建营销活动表（扩展版）
CREATE TABLE IF NOT EXISTS `promotions` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL COMMENT '活动名称',
  `subtitle` VARCHAR(500) DEFAULT NULL COMMENT '活动副标题',
  `banner_title` VARCHAR(200) DEFAULT NULL COMMENT '横幅标题',
  `description` TEXT COMMENT '活动描述',
  `image` VARCHAR(500) DEFAULT NULL COMMENT '活动图片URL',
  `banner_image` VARCHAR(500) DEFAULT NULL COMMENT '横幅图片URL',
  `type` VARCHAR(50) NOT NULL COMMENT '活动类型：signup-活动报名，group_buy-拼团，flash_sale-秒杀，discount-折扣',
  `start_time` DATETIME NOT NULL COMMENT '活动开始时间',
  `end_time` DATETIME NOT NULL COMMENT '活动结束时间',
  `signup_start_time` DATETIME DEFAULT NULL COMMENT '报名开始时间',
  `signup_end_time` DATETIME DEFAULT NULL COMMENT '报名结束时间',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `shop_id` BIGINT(20) DEFAULT NULL COMMENT '店铺ID（可选，为空表示全局活动）',
  
  -- 报名相关字段
  `max_participants` INT DEFAULT NULL COMMENT '最大参与人数（报名活动专用）',
  `signup_points` INT DEFAULT 0 COMMENT '报名所需积分',
  `member_only` VARCHAR(200) DEFAULT NULL COMMENT '会员限制说明',
  `gender_limit` VARCHAR(50) DEFAULT NULL COMMENT '性别限制：male-男，female-女，null-不限',
  `reminder` TEXT COMMENT '温馨提醒',
  `usage_time` VARCHAR(200) DEFAULT NULL COMMENT '使用时间说明',
  `location` VARCHAR(500) DEFAULT NULL COMMENT '兑换/活动地点',
  `notes` TEXT COMMENT '注意事项（JSON数组格式）',
  `exchange_info` TEXT COMMENT '兑换信息（JSON格式）',
  `tags` TEXT COMMENT '活动标签（JSON数组格式）',
  
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_status` (`status`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_end_time` (`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营销活动表（支持报名活动）';

-- 2. 创建活动报名记录表
CREATE TABLE IF NOT EXISTS `activity_signup_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` BIGINT(20) NOT NULL COMMENT '活动ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `points_deducted` INT NOT NULL DEFAULT 0 COMMENT '扣减的积分数',
  `signup_status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '报名状态：pending-待审核，approved-已通过，rejected-已拒绝，completed-已完成，cancelled-已取消',
  `voucher_code` VARCHAR(50) DEFAULT NULL COMMENT '资格券码',
  `is_checked_in` TINYINT(1) DEFAULT 0 COMMENT '是否已核销：0-未核销，1-已核销',
  `check_in_time` DATETIME DEFAULT NULL COMMENT '核销时间',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_signup_status` (`signup_status`),
  KEY `idx_voucher_code` (`voucher_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名记录表';

-- 3. 插入测试数据
INSERT INTO `promotions` (
  `title`, `banner_title`, `subtitle`, `description`, 
  `type`, `start_time`, `end_time`, `signup_start_time`, `signup_end_time`,
  `status`, `max_participants`, `signup_points`,
  `member_only`, `gender_limit`, `reminder`,
  `usage_time`, `location`, 
  `notes`, `tags`, `exchange_info`
) VALUES (
  '1000个气球报名免费送',
  '1000个气球免费送',
  '16积分活动报名，31日前400名排队会员免费送',
  '16积分兑换年气球气球',
  'signup',
  '2025-12-31 09:50:00',
  '2025-12-31 22:00:00',
  '2025-12-19 14:48:00',
  '2025-12-31 22:00:00',
  1,
  600,
  16,
  '限悦卡、银卡、金卡、钻石卡会员参与',
  NULL,
  '活动期内，每人限报名一次。报名成功后，您将获得资格券，活动开始后至指定活动地点出示并核验成功后参加活动',
  '12月31日 9:30-22:00',
  '(1)至蚌埠吾悦2楼总服务台兑换"跨年气球券"\n(2)12月31日当晚19点起，大中庭点位兑换跨年气球',
  '["本次活动礼品数量有限，发完为止，逾期作废；","活动结束未核销领取【则积分不退回】；","气球随机发放，不退不换；","报名参与即为同意本活动设定；"]',
  '[{"icon":"①","text":"16积分活动报名"},{"icon":"②","text":"31日前400名排队会员免费送"}]',
  '{"points":"16积分","location":"当场至服务台兑换纸质券"}'
);

INSERT INTO `promotions` (
  `title`, `description`, 
  `type`, `start_time`, `end_time`, `signup_start_time`, `signup_end_time`,
  `status`, `max_participants`, `signup_points`,
  `member_only`, `reminder`
) VALUES (
  '急寻生日带6世权好礼',
  '生日尾数带6的会员专享活动',
  'signup',
  '2025-12-06 14:53:00',
  '2025-12-06 18:00:00',
  '2025-12-01 00:00:00',
  '2025-12-06 16:00:00',
  1,
  200,
  10,
  '限生日尾数带6的会员',
  '活动当天凭身份证和会员卡领取礼品'
);

-- 4. 查看创建的表
SELECT 'promotions表创建成功' AS message;
SELECT 'activity_signup_record表创建成功' AS message;
SELECT '测试数据插入成功' AS message;
