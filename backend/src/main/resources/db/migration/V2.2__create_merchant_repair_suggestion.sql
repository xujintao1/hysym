-- 商户报修表
CREATE TABLE IF NOT EXISTS merchant_repair (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    merchant_id BIGINT NOT NULL COMMENT '商户ID',
    shop_id BIGINT NOT NULL COMMENT '店铺ID',
    shop_name VARCHAR(100) COMMENT '店铺名称',
    repair_type TINYINT NOT NULL DEFAULT 1 COMMENT '报修类型：1-设备故障 2-环境问题 3-安全隐患 4-其他',
    title VARCHAR(200) NOT NULL COMMENT '报修标题',
    content TEXT NOT NULL COMMENT '问题描述',
    images TEXT COMMENT '图片URL，多张用逗号分隔',
    contact_name VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态：0-待处理 1-处理中 2-已完成 3-已关闭',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    reply_content TEXT COMMENT '回复内容',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_merchant_id (merchant_id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户报修表';

-- 商户建议表
CREATE TABLE IF NOT EXISTS merchant_suggestion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    merchant_id BIGINT NOT NULL COMMENT '商户ID',
    shop_id BIGINT COMMENT '店铺ID（可选）',
    shop_name VARCHAR(100) COMMENT '店铺名称',
    suggestion_type TINYINT NOT NULL DEFAULT 1 COMMENT '建议类型：1-功能建议 2-服务改进 3-活动建议 4-其他',
    title VARCHAR(200) NOT NULL COMMENT '建议标题',
    content TEXT NOT NULL COMMENT '建议内容',
    images TEXT COMMENT '图片URL，多张用逗号分隔',
    contact_info VARCHAR(100) COMMENT '联系方式',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态：0-待处理 1-已查阅 2-已采纳 3-已关闭',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    reply_content TEXT COMMENT '回复内容',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_merchant_id (merchant_id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户建议表';
