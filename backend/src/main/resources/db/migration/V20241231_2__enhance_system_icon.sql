-- 增强系统图标配置表
-- 新增：属性配置(JSON)、版本号、跳转链接

-- 1. 添加新字段
ALTER TABLE system_icon 
ADD COLUMN attributes JSON COMMENT '图标属性配置（颜色、大小、圆角等）' AFTER icon_type,
ADD COLUMN link_url VARCHAR(500) COMMENT '跳转链接URL' AFTER attributes,
ADD COLUMN link_type VARCHAR(20) DEFAULT 'page' COMMENT '跳转类型：page-小程序页面,webview-H5,miniprogram-其他小程序' AFTER link_url,
ADD COLUMN version VARCHAR(20) DEFAULT 'v1.0.0' COMMENT '图标版本号' AFTER link_type;

-- 2. 创建图标配置版本表（记录全局版本，用于小程序端检查更新）
CREATE TABLE IF NOT EXISTS system_icon_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    version VARCHAR(20) NOT NULL COMMENT '版本号，如v1.0.1',
    update_content VARCHAR(500) COMMENT '更新内容描述',
    operator VARCHAR(50) COMMENT '操作人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图标配置版本记录表';

-- 3. 插入初始版本
INSERT INTO system_icon_version (version, update_content, operator) VALUES ('v1.0.0', '初始版本', 'system');

-- 4. 更新现有图标数据，设置默认属性和跳转链接
UPDATE system_icon SET 
    attributes = JSON_OBJECT('size', 48, 'color', '#333333', 'radius', 8),
    version = 'v1.0.0'
WHERE attributes IS NULL;

-- 5. 设置首页导航图标的跳转链接
UPDATE system_icon SET link_url = '/pages/member/index', link_type = 'page' WHERE icon_key = 'nav_member';
UPDATE system_icon SET link_url = '/pages/activity/redpacket', link_type = 'page' WHERE icon_key = 'nav_redpacket';
UPDATE system_icon SET link_url = '/pages/parking/index', link_type = 'page' WHERE icon_key = 'nav_parking';
UPDATE system_icon SET link_url = '/pages/coupon/list', link_type = 'page' WHERE icon_key = 'nav_coupon';
UPDATE system_icon SET link_url = '/pages/good-price/index', link_type = 'page' WHERE icon_key = 'nav_goodprice';
UPDATE system_icon SET link_url = '/pages/announcement/list', link_type = 'page' WHERE icon_key = 'nav_announcement';
UPDATE system_icon SET link_url = '/pages/recruitment/index', link_type = 'page' WHERE icon_key = 'nav_recruitment';
UPDATE system_icon SET link_url = '/pages/rental/index', link_type = 'page' WHERE icon_key = 'nav_rental';
UPDATE system_icon SET link_url = '/pages/points-mall/index', link_type = 'page' WHERE icon_key = 'nav_points_mall';
UPDATE system_icon SET link_url = '/pages/shops/list', link_type = 'page' WHERE icon_key = 'nav_brand_guide';
