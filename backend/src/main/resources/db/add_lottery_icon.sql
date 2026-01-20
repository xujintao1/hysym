-- 添加幸运抽奖图标配置
INSERT INTO `system_icon` (
  `icon_key`, 
  `icon_name`, 
  `icon_group`, 
  `icon_url`, 
  `icon_type`, 
  `link_url`, 
  `link_type`, 
  `default_icon`, 
  `sort_order`, 
  `is_active`, 
  `description`, 
  `page_location`,
  `create_time`,
  `update_time`
) VALUES (
  'nav_lottery',
  '幸运抽奖',
  'home_nav',
  '/images/lottery.svg',
  'svg',
  '/pages/lottery/index',
  'page',
  '/images/lottery.svg',
  3,
  1,
  '首页导航-幸运抽奖入口',
  '首页金刚区',
  NOW(),
  NOW()
);
