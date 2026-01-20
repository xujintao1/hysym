-- ============================================
-- 第一周核心功能数据库脚本
-- 功能: 微信登录 + 购物车 + 地址管理
-- ============================================

-- 选择数据库
USE `mall_member`;

-- 1. 用户认证表
CREATE TABLE IF NOT EXISTS user_auth (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    auth_type VARCHAR(20) NOT NULL COMMENT '认证类型: wechat/phone/email',
    identifier VARCHAR(100) NOT NULL COMMENT '认证标识: openid/手机号/邮箱',
    credential VARCHAR(200) COMMENT '凭证: session_key等',
    union_id VARCHAR(100) COMMENT '微信unionid',
    verified TINYINT DEFAULT 0 COMMENT '是否验证: 0未验证 1已验证',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_auth (auth_type, identifier),
    KEY idx_user_id (user_id),
    KEY idx_union_id (union_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户认证表';

-- 2. 登录日志表
CREATE TABLE IF NOT EXISTS login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    login_type VARCHAR(20) COMMENT '登录类型: wechat/phone/admin',
    login_ip VARCHAR(50) COMMENT '登录IP',
    login_device VARCHAR(100) COMMENT '登录设备信息',
    login_location VARCHAR(100) COMMENT '登录地点',
    login_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    KEY idx_user_id (user_id),
    KEY idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 3. 扩展User表 - 添加微信相关字段
ALTER TABLE user 
ADD COLUMN IF NOT EXISTS open_id VARCHAR(100) COMMENT '微信openid',
ADD COLUMN IF NOT EXISTS union_id VARCHAR(100) COMMENT '微信unionid',
ADD COLUMN IF NOT EXISTS session_key VARCHAR(100) COMMENT '微信session_key',
ADD COLUMN IF NOT EXISTS last_login_time DATETIME COMMENT '最后登录时间',
ADD COLUMN IF NOT EXISTS last_login_ip VARCHAR(50) COMMENT '最后登录IP';

-- 为openid创建唯一索引
CREATE UNIQUE INDEX IF NOT EXISTS uk_open_id ON user(open_id);

-- 4. 购物车表
CREATE TABLE IF NOT EXISTS shopping_cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    sku_id BIGINT COMMENT 'SKU ID(暂时可为空)',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    selected TINYINT DEFAULT 1 COMMENT '是否选中: 0未选中 1已选中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_product (user_id, product_id, sku_id),
    KEY idx_user_id (user_id),
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 5. 用户地址表
CREATE TABLE IF NOT EXISTS user_address (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver_name VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    receiver_phone VARCHAR(20) NOT NULL COMMENT '收货人手机号',
    province VARCHAR(50) NOT NULL COMMENT '省份',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    district VARCHAR(50) NOT NULL COMMENT '区县',
    detail_address VARCHAR(200) NOT NULL COMMENT '详细地址',
    postal_code VARCHAR(10) COMMENT '邮政编码',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认地址: 0否 1是',
    tag VARCHAR(20) COMMENT '地址标签: home家/company公司/school学校',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- 6. 订单详情表(订单商品明细)
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    product_image VARCHAR(200) COMMENT '商品图片',
    sku_id BIGINT COMMENT 'SKU ID',
    sku_name VARCHAR(100) COMMENT 'SKU名称',
    price DECIMAL(10,2) NOT NULL COMMENT '商品单价',
    quantity INT NOT NULL COMMENT '购买数量',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '小计金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_order_id (order_id),
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 7. 插入测试数据(可选)
-- 注意: 生产环境请删除此部分

-- 插入测试用户(如果不存在)
INSERT IGNORE INTO user (id, username, nickname, phone, status, create_time) 
VALUES (1, 'test_user', '测试用户', '13800138000', 1, NOW());

-- 插入测试商品到购物车
INSERT IGNORE INTO shopping_cart (user_id, product_id, quantity, selected) 
VALUES (1, 1, 2, 1);

-- 插入测试地址
INSERT IGNORE INTO user_address (
    user_id, receiver_name, receiver_phone, 
    province, city, district, detail_address, is_default
) VALUES (
    1, '张三', '13800138000',
    '广东省', '深圳市', '南山区', '科技园南区', 1
);

-- ============================================
-- 脚本执行完成
-- ============================================
