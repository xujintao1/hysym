-- =====================================================
-- 商户资料编辑和审核系统 - 数据库升级脚本
-- 创建时间：2024-12-01
-- 说明：添加商户审核功能所需的字段和表
-- =====================================================

USE mall_member;

-- =====================================================
-- 第一部分：扩展shop表，添加审核相关字段
-- =====================================================

ALTER TABLE `shop`
ADD COLUMN `audit_status` INT DEFAULT 1 COMMENT '审核状态：0-待审核，1-审核通过，2-审核拒绝' AFTER `status`,
ADD COLUMN `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注（拒绝原因等）' AFTER `audit_status`,
ADD COLUMN `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间' AFTER `audit_remark`,
ADD COLUMN `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID' AFTER `audit_time`,
ADD COLUMN `has_pending_changes` TINYINT DEFAULT 0 COMMENT '是否有待审核的资料变更：0-无，1-有' AFTER `auditor_id`;

-- 为现有商户设置默认审核状态为"已审核通过"
UPDATE `shop` SET `audit_status` = 1 WHERE `audit_status` IS NULL OR `deleted` = 0;

-- 添加索引以提升查询性能
ALTER TABLE `shop` ADD INDEX `idx_audit_status` (`audit_status`);
ALTER TABLE `shop` ADD INDEX `idx_has_pending_changes` (`has_pending_changes`);

-- =====================================================
-- 第二部分：创建商户资料审核日志表
-- =====================================================

CREATE TABLE IF NOT EXISTS `shop_audit_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `shop_id` BIGINT NOT NULL COMMENT '店铺ID',
  `audit_type` VARCHAR(20) NOT NULL COMMENT '审核类型：CREATE-新建，UPDATE-修改',
  
  -- 变更前的数据（JSON格式）
  `old_data` TEXT DEFAULT NULL COMMENT '变更前数据（JSON格式）',
  
  -- 变更后的数据（JSON格式）
  `new_data` TEXT NOT NULL COMMENT '变更后数据（JSON格式）',
  
  -- 变更的字段列表
  `changed_fields` VARCHAR(500) DEFAULT NULL COMMENT '变更字段列表（逗号分隔）',
  
  -- 审核状态：0-待审核，1-审核通过，2-审核拒绝
  `audit_status` INT NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-审核通过，2-审核拒绝',
  
  -- 审核备注
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  
  -- 提交审核时间
  `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  
  -- 审核时间
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  
  -- 提交人ID（商户用户ID）
  `submitter_id` BIGINT NOT NULL COMMENT '提交人ID',
  
  -- 审核人ID
  `auditor_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_audit_status` (`audit_status`),
  KEY `idx_submit_time` (`submit_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户资料审核日志表';

-- =====================================================
-- 第三部分：创建商户待审核资料变更表
-- =====================================================

CREATE TABLE IF NOT EXISTS `shop_pending_changes` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `shop_id` BIGINT NOT NULL COMMENT '店铺ID',
  `audit_log_id` BIGINT DEFAULT NULL COMMENT '关联的审核日志ID',
  
  -- 待审核的新数据
  `shop_name` VARCHAR(100) DEFAULT NULL COMMENT '待审核-店铺名称',
  `shop_logo` VARCHAR(255) DEFAULT NULL COMMENT '待审核-店铺Logo',
  `shop_desc` TEXT DEFAULT NULL COMMENT '待审核-店铺描述',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '待审核-联系电话',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '待审核-店铺地址',
  `business_hours` VARCHAR(100) DEFAULT NULL COMMENT '待审核-营业时间',
  
  -- 审核状态：0-待审核，1-已通过，2-已拒绝
  `status` INT NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-已通过，2-已拒绝',
  
  -- 创建时间
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  -- 更新时间
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_shop_id_status` (`shop_id`, `status`),
  KEY `idx_status` (`status`),
  KEY `idx_audit_log_id` (`audit_log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户待审核资料变更表';

-- =====================================================
-- 第四部分：插入测试数据（可选）
-- =====================================================

-- 插入一条审核日志示例（已通过）
INSERT INTO `shop_audit_log` 
(`shop_id`, `audit_type`, `old_data`, `new_data`, `changed_fields`, `audit_status`, `audit_remark`, `submit_time`, `audit_time`, `submitter_id`, `auditor_id`)
VALUES
(1, 'CREATE', NULL, '{"shop_name":"测试店铺","shop_logo":"/uploads/test.png"}', NULL, 1, '审核通过', NOW(), NOW(), 14, 1);

-- =====================================================
-- 验证脚本执行结果
-- =====================================================

-- 查看shop表新增的字段
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_COMMENT 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'mall_member' 
  AND TABLE_NAME = 'shop' 
  AND COLUMN_NAME IN ('audit_status', 'audit_remark', 'audit_time', 'auditor_id', 'has_pending_changes');

-- 查看新创建的表
SHOW TABLES LIKE 'shop_%';

-- 查看shop_audit_log表结构
DESC shop_audit_log;

-- 查看shop_pending_changes表结构
DESC shop_pending_changes;

-- =====================================================
-- 说明
-- =====================================================

-- 1. audit_status字段默认为1，表示现有商户都是已审核通过状态
-- 2. shop_pending_changes表使用UNIQUE KEY (shop_id, status)，确保同一商户同一状态只有一条记录
-- 3. shop_audit_log记录所有审核历史，便于追溯
-- 4. 后续可根据需要扩展字段，如添加商户类型、信用等级等

-- =====================================================
-- 执行完毕
-- =====================================================
