-- 系统图标配置表
-- 用于管理小程序中各个位置的图标，支持可视化编辑

CREATE TABLE IF NOT EXISTS system_icon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    icon_key VARCHAR(50) NOT NULL COMMENT '图标唯一标识，如 nav_member, search_icon',
    icon_name VARCHAR(100) NOT NULL COMMENT '图标名称（显示用）',
    icon_group VARCHAR(50) NOT NULL COMMENT '分组：home_nav(首页导航), home_anime(二次元标签), home_service(门店服务), home_fixed(首页固定), mine_menu(我的菜单)',
    icon_url VARCHAR(500) COMMENT '图标URL（上传后的地址）',
    icon_type VARCHAR(20) DEFAULT 'svg' COMMENT '图标类型：svg, png',
    default_icon VARCHAR(500) COMMENT '默认图标（本地路径或默认URL）',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    is_active TINYINT(1) DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
    description VARCHAR(200) COMMENT '图标描述/用途说明',
    page_location VARCHAR(100) COMMENT '页面位置描述，如"首页-导航模块-第1个"',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_icon_key (icon_key),
    KEY idx_icon_group (icon_group),
    KEY idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统图标配置表';

-- 初始化首页导航模块图标数据
INSERT INTO system_icon (icon_key, icon_name, icon_group, default_icon, icon_type, sort_order, description, page_location) VALUES
-- 首页导航模块
('nav_member', '惠员', 'home_nav', '/images/member.svg', 'svg', 1, '惠员入口图标', '首页-导航模块-第1行第1个'),
('nav_redpacket', '每日红包', 'home_nav', '/images/gift.svg', 'svg', 2, '每日红包入口图标', '首页-导航模块-第1行第2个'),
('nav_parking', '停车缴费', 'home_nav', '/images/service.svg', 'svg', 3, '停车缴费入口图标', '首页-导航模块-第1行第3个'),
('nav_coupon', '领券', 'home_nav', '/images/coupon.svg', 'svg', 4, '领券入口图标', '首页-导航模块-第1行第4个'),
('nav_goodprice', '中恒好价', 'home_nav', '/images/price.svg', 'svg', 5, '中恒好价入口图标', '首页-导航模块-第1行第5个'),
('nav_announcement', '公告', 'home_nav', '/images/announcement.svg', 'svg', 6, '公告入口图标', '首页-导航模块-第2行第1个'),
('nav_recruitment', '店员招聘', 'home_nav', '/images/recruitment.svg', 'svg', 7, '店员招聘入口图标', '首页-导航模块-第2行第2个'),
('nav_rental', '招商合作', 'home_nav', '/images/rental.svg', 'svg', 8, '招商合作入口图标', '首页-导航模块-第2行第3个'),
('nav_points_mall', '积分商城', 'home_nav', '/images/payment.svg', 'svg', 9, '积分商城入口图标', '首页-导航模块-第2行第4个'),
('nav_brand_guide', '品牌导览', 'home_nav', '/images/shops.svg', 'svg', 10, '品牌导览入口图标', '首页-导航模块-第2行第5个'),

-- 首页固定图标
('fixed_search', '搜索图标', 'home_fixed', '/images/search.svg', 'svg', 1, '搜索框左侧图标', '首页-搜索框-左侧'),
('fixed_voucher', '卡券包图标', 'home_fixed', '/images/coupon.svg', 'svg', 2, '卡券包入口图标', '首页-搜索框-右侧'),
('fixed_activity', '活动图标', 'home_fixed', '/images/activity.svg', 'svg', 3, '活动入口图标', '首页-活动区域'),
('fixed_cart', '购物车图标', 'home_fixed', '/images/add-cart.svg', 'svg', 4, '添加购物车图标', '首页-商品卡片-购物车'),

-- 二次元标签图标
('anime_station', '次元小站', 'home_anime', '/images/star.svg', 'svg', 1, '次元小站图标', '首页-二次元区域-标签1'),
('anime_beauty_lens', '美瞳次元站', 'home_anime', '/images/gift.svg', 'svg', 2, '美瞳次元站图标', '首页-二次元区域-标签2'),
('anime_makeup', '厨门美妆站', 'home_anime', '/images/member.svg', 'svg', 3, '厨门美妆站图标', '首页-二次元区域-标签3'),
('anime_fantasy', '幻门次元站', 'home_anime', '/images/category.svg', 'svg', 4, '幻门次元站图标', '首页-二次元区域-标签4'),
('anime_wuhan', '武汉次元站', 'home_anime', '/images/service.svg', 'svg', 5, '武汉次元站图标', '首页-二次元区域-标签5'),

-- 门店服务图标
('service_goods', '好物种草', 'home_service', '/images/gift.svg', 'svg', 1, '好物种草服务图标', '首页-门店服务-第1个'),
('service_coupon', '独享券', 'home_service', '/images/coupon.svg', 'svg', 2, '独享券服务图标', '首页-门店服务-第2个'),
('service_beauty', '美丽邂逅', 'home_service', '/images/member.svg', 'svg', 3, '美丽邂逅服务图标', '首页-门店服务-第3个'),
('service_food', '美食咖啡厅', 'home_service', '/images/service.svg', 'svg', 4, '美食咖啡厅服务图标', '首页-门店服务-第4个'),
('service_recommend', '推荐之夜', 'home_service', '/images/star.svg', 'svg', 5, '推荐之夜服务图标', '首页-门店服务-第5个'),
('service_fragrance', '寻香城材', 'home_service', '/images/category.svg', 'svg', 6, '寻香城材服务图标', '首页-门店服务-第6个'),
('service_culture', '文化体验', 'home_service', '/images/activity.svg', 'svg', 7, '文化体验服务图标', '首页-门店服务-第7个'),
('service_enterprise', '企业美妆', 'home_service', '/images/member.svg', 'svg', 8, '企业美妆服务图标', '首页-门店服务-第8个'),
('service_makeup3', '美妆3元', 'home_service', '/images/price.svg', 'svg', 9, '美妆3元服务图标', '首页-门店服务-第9个'),
('service_skin3min', '美妆3分钟', 'home_service', '/images/sale.svg', 'svg', 10, '美妆3分钟服务图标', '首页-门店服务-第10个');
