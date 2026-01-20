-- =============================================
-- 商户结算系统数据库表
-- 创建时间: 2026-01-19
-- =============================================

-- 1. 商户结算账户表
CREATE TABLE IF NOT EXISTS merchant_settlement_account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    user_id BIGINT NOT NULL COMMENT '商户用户ID（用于获取openid转账）',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '可提现余额',
    frozen_balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '冻结金额（提现处理中）',
    total_income DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计收入',
    total_withdrawn DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计已提现',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_shop_id (shop_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户结算账户表';

-- 2. 商户结算明细表（每笔收入/支出的流水记录）
CREATE TABLE IF NOT EXISTS merchant_settlement_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    record_type ENUM('INCOME', 'WITHDRAW', 'REFUND', 'ADJUST') NOT NULL COMMENT '记录类型：收入/提现/退款/调整',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    balance_before DECIMAL(10,2) COMMENT '变动前余额',
    balance_after DECIMAL(10,2) COMMENT '变动后余额',
    order_id BIGINT COMMENT '关联订单ID',
    cashier_record_id BIGINT COMMENT '关联收银记录ID',
    customer_user_id BIGINT COMMENT '顾客用户ID',
    customer_nickname VARCHAR(64) COMMENT '顾客昵称',
    payment_method VARCHAR(32) COMMENT '支付方式：CARD-会员卡',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_shop_id (shop_id),
    KEY idx_record_type (record_type),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户结算明细表';

-- 3. 商户提现记录表
CREATE TABLE IF NOT EXISTS merchant_withdraw_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    withdraw_no VARCHAR(32) NOT NULL COMMENT '提现单号',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    user_id BIGINT NOT NULL COMMENT '商户用户ID',
    openid VARCHAR(64) COMMENT '收款人微信openid',
    amount DECIMAL(10,2) NOT NULL COMMENT '提现金额',
    fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '手续费',
    actual_amount DECIMAL(10,2) NOT NULL COMMENT '实际到账金额',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-成功，3-失败',
    wx_transfer_no VARCHAR(64) COMMENT '微信转账单号',
    wx_batch_no VARCHAR(64) COMMENT '微信批次号',
    fail_reason VARCHAR(255) COMMENT '失败原因',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    process_time DATETIME COMMENT '处理时间',
    complete_time DATETIME COMMENT '完成时间',
    operator_id BIGINT COMMENT '操作人ID（后台审核人员）',
    remark VARCHAR(255) COMMENT '备注',
    UNIQUE KEY uk_withdraw_no (withdraw_no),
    KEY idx_shop_id (shop_id),
    KEY idx_status (status),
    KEY idx_apply_time (apply_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户提现记录表';

-- =============================================
-- 初始化数据：为现有商户创建结算账户
-- =============================================
INSERT INTO merchant_settlement_account (shop_id, user_id, balance, total_income, total_withdrawn)
SELECT s.id, mu.id, 0, 0, 0
FROM shop s
JOIN member_user mu ON mu.shop_id = s.id
WHERE s.deleted = 0 AND s.status = 1
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 查看结果
SELECT '商户结算账户表' as table_name, COUNT(*) as count FROM merchant_settlement_account
UNION ALL
SELECT '商户结算明细表', COUNT(*) FROM merchant_settlement_record
UNION ALL
SELECT '商户提现记录表', COUNT(*) FROM merchant_withdraw_record;
