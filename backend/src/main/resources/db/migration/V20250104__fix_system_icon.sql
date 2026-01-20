-- 修复系统图标配置
-- 1. 将nav_redpacket改为nav_activity（活动报名）
-- 2. 删除不需要的图标分组

-- 1. 更新nav_redpacket为活动报名
UPDATE system_icon 
SET icon_key = 'nav_activity', 
    icon_name = '活动报名', 
    default_icon = '/images/activity.svg',
    description = '活动报名入口图标',
    link_url = '/pages/activity/list'
WHERE icon_key = 'nav_redpacket';

-- 2. 删除首页固定图标分组
DELETE FROM system_icon WHERE icon_group = 'home_fixed';

-- 3. 删除二次元标签分组
DELETE FROM system_icon WHERE icon_group = 'home_anime';

-- 4. 删除门店服务分组
DELETE FROM system_icon WHERE icon_group = 'home_service';

-- 5. 删除我的菜单分组
DELETE FROM system_icon WHERE icon_group = 'mine_menu';
