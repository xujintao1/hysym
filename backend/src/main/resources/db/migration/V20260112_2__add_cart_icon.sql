-- 添加购物车图标到我的页面订单状态区域
SET NAMES utf8mb4;

-- 添加购物车图标配置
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
('mine_cart', '购物车', 'mine_order', '/images/cart.svg', 'svg', '/images/cart.svg', '/pages/cart/cart', 'page', 0, 1, '购物车入口', '我的页面-订单状态', NOW(), NOW())
ON DUPLICATE KEY UPDATE 
    icon_name = VALUES(icon_name),
    icon_group = VALUES(icon_group),
    update_time = NOW();
