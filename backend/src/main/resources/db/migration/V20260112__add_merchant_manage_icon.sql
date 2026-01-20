-- 添加商户管理图标到我的页面快捷服务
SET NAMES utf8mb4;

-- 添加商户管理图标配置
INSERT INTO system_icon (
    icon_key, 
    icon_name, 
    icon_group, 
    icon_url, 
    icon_type, 
    default_icon, 
    link_url,
    link_type,
    sort_order, 
    is_active, 
    description, 
    page_location, 
    create_time, 
    update_time
) VALUES 
('mine_merchant_manage', '商户管理', 'mine_menu', '/images/merchant.svg', 'svg', '/images/merchant.svg', '/pages/merchant/apply/apply', 'page', 10, 1, '商户管理入口，已是商户进入商户中心，非商户进入入驻申请', '我的页面-快捷服务', NOW(), NOW());

-- 可选：添加其他快捷服务图标
-- INSERT INTO system_icon (icon_key, icon_name, icon_group, icon_url, icon_type, default_icon, link_url, link_type, sort_order, is_active, description, page_location, create_time, update_time) VALUES 
-- ('mine_customer_service', '客服帮助', 'mine_menu', '/images/service.svg', 'svg', '/images/service.svg', '/pages/customer-service/customer-service', 'page', 1, 1, '客服帮助入口', '我的页面-快捷服务', NOW(), NOW()),
-- ('mine_announcement', '公告', 'mine_menu', '/images/announcement.svg', 'svg', '/images/announcement.svg', '/pages/announcement/announcement', 'page', 2, 1, '公告入口', '我的页面-快捷服务', NOW(), NOW()),
-- ('mine_settings', '账号设置', 'mine_menu', '/images/settings.svg', 'svg', '/images/settings.svg', '/pages/settings/settings', 'page', 3, 1, '账号设置入口', '我的页面-快捷服务', NOW(), NOW()),
-- ('mine_payment', '支付即积分', 'mine_menu', '/images/payment.svg', 'svg', '/images/payment.svg', '/pages/points-rule/points-rule', 'page', 4, 1, '积分规则入口', '我的页面-快捷服务', NOW(), NOW()),
-- ('mine_about', '关于我们', 'mine_menu', '/images/about.svg', 'svg', '/images/about.svg', '/pages/about/about', 'page', 20, 1, '关于我们入口', '我的页面-快捷服务', NOW(), NOW());
