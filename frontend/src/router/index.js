import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/components/Layout.vue'

const routes = [
  // 登录页面（无需Layout）
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  // 注册页面（无需Layout）
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据概览', icon: 'dashboard' }
      }
    ]
  },
  // 用户管理
  {
    path: '/user',
    component: Layout,
    meta: { title: '用户管理', icon: 'user' },
    children: [
      {
        path: 'member',
        name: 'MemberManage',
        component: () => import('@/views/Member.vue'),
        meta: { title: '小程序用户' }
      },
      {
        path: 'detail/:id',
        name: 'UserDetail',
        component: () => import('@/views/user/UserDetail.vue'),
        meta: { title: '用户详情', hidden: true }
      },
      {
        path: 'merchant-user',
        name: 'MerchantUserManage',
        component: () => import('@/views/user/MerchantUser.vue'),
        meta: { title: '商户用户' }
      },
      {
        path: 'user-analytics',
        name: 'UserAnalytics',
        component: () => import('@/views/user/UserAnalytics.vue'),
        meta: { title: '用户分析' }
      },
      {
        path: 'member-card',
        name: 'MemberCardManage',
        component: () => import('@/views/MemberCard.vue'),
        meta: { title: '会员卡管理' }
      },
      {
        path: 'member-level',
        name: 'MemberLevelManage',
        component: () => import('@/views/user/MemberLevel.vue'),
        meta: { title: '会员等级' }
      },
      {
        path: 'verifier',
        name: 'VerifierManage',
        component: () => import('@/views/user/VerifierManage.vue'),
        meta: { title: '核销员管理' }
      },
      {
        path: 'member-service',
        name: 'MemberService',
        component: () => import('@/views/member/MemberService.vue'),
        meta: { title: '会员服务' }
      },
      // 充值记录已合并到交易记录页面（Tab分类：全部/充值/消费/退款）
      // {
      //   path: 'recharge-records',
      //   name: 'RechargeRecords',
      //   component: () => import('@/views/member/RechargeRecords.vue'),
      //   meta: { title: '充值记录' }
      // },
      {
        path: 'transactions',
        name: 'Transactions',
        component: () => import('@/views/member/Transactions.vue'),
        meta: { title: '交易记录' }
      },
      {
        path: 'transactions/:id',
        name: 'TransactionDetail',
        component: () => import('@/views/member/TransactionDetail.vue'),
        meta: { title: '交易详情', hidden: true }
      },
      {
        path: 'refund-applications',
        name: 'RefundApplications',
        component: () => import('@/views/member/RefundApplications.vue'),
        meta: { title: '退款申请' }
      },
      {
        path: 'refund-applications/:id',
        name: 'RefundApplicationDetail',
        component: () => import('@/views/member/RefundApplicationDetail.vue'),
        meta: { title: '退款详情', hidden: true }
      }
      // 地址管理功能已隐藏（系统不支持快递服务）2024-11-24
      // {
      //   path: 'address',
      //   name: 'AddressManage',
      //   component: () => import('@/views/user/Address.vue'),
      //   meta: { title: '地址管理' }
      // }
    ]
  },
  // 店铺管理
  {
    path: '/shop',
    component: Layout,
    redirect: '/shop/info',
    meta: { title: '店铺管理', icon: 'shop' },
    children: [
      {
        path: 'info',
        name: 'ShopInfo',
        component: () => import('@/views/Shop.vue'),
        meta: { title: '店铺信息' }
      },
      {
        path: 'info/detail/:id',
        name: 'ShopDetail',
        component: () => import('@/views/shop/ShopDetail.vue'),
        meta: { title: '店铺详情' }
      },
      {
        path: 'info/edit/:id',
        name: 'ShopEdit',
        component: () => import('@/views/shop/ShopDetail.vue'),
        meta: { title: '编辑店铺' }
      },
      {
        path: 'info/add',
        name: 'ShopAdd',
        component: () => import('@/views/shop/ShopDetail.vue'),
        meta: { title: '新增店铺' }
      },
      {
        path: 'category',
        name: 'ShopCategory',
        component: () => import('@/views/shop/ShopCategory.vue'),
        meta: { title: '店铺分类' }
      },
      {
        path: 'category/add',
        name: 'ShopCategoryAdd',
        component: () => import('@/views/shop/ShopCategoryDetail.vue'),
        meta: { title: '新增分类' }
      },
      {
        path: 'category/edit/:id',
        name: 'ShopCategoryEdit',
        component: () => import('@/views/shop/ShopCategoryDetail.vue'),
        meta: { title: '编辑分类' }
      },
      {
        path: 'audit',
        name: 'ShopAudit',
        component: () => import('@/views/shop/ShopAudit.vue'),
        meta: { title: '店铺审核' }
      },
      {
        path: 'apply-audit',
        name: 'ShopApplyAudit',
        component: () => import('@/views/shop/ShopApplyAudit.vue'),
        meta: { title: '入驻审核' }
      },
      {
        path: 'apply-audit/detail/:id',
        name: 'ShopApplyDetail',
        component: () => import('@/views/shop/ShopApplyDetail.vue'),
        meta: { title: '入驻申请详情' }
      }
    ]
  },
  // 商品管理
  {
    path: '/product',
    component: Layout,
    meta: { title: '商品管理', icon: 'goods' },
    children: [
      {
        path: 'list',
        name: 'ProductList',
        component: () => import('@/views/Product.vue'),
        meta: { title: '商品列表' }
      },
      {
        path: 'detail/:id',
        name: 'ProductDetail',
        component: () => import('@/views/product/ProductDetail.vue'),
        meta: { title: '商品详情', hidden: true }
      },
      {
        path: 'edit/:id',
        name: 'ProductEdit',
        component: () => import('@/views/product/ProductEdit.vue'),
        meta: { title: '编辑商品', hidden: true }
      },
      {
        path: 'add',
        name: 'ProductAdd',
        component: () => import('@/views/product/ProductEdit.vue'),
        meta: { title: '新增商品', hidden: true }
      },
      // 商品审核已合并到商品列表的"待审核"Tab中
      // {
      //   path: 'audit',
      //   name: 'ProductAudit',
      //   component: () => import('@/views/product/ProductAudit.vue'),
      //   meta: { title: '商品审核' }
      // },
      {
        path: 'category',
        name: 'CategoryManage',
        component: () => import('@/views/product/category.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'category/edit/:id?',
        name: 'CategoryEdit',
        component: () => import('@/views/product/CategoryEdit.vue'),
        meta: { title: '分类编辑' }
      },
      {
        path: 'brand',
        name: 'BrandManage',
        component: () => import('@/views/product/brand.vue'),
        meta: { title: '品牌管理' }
      },
      {
        path: 'brand/detail/:id',
        name: 'BrandDetail',
        component: () => import('@/views/product/BrandDetail.vue'),
        meta: { title: '品牌详情' }
      },
      {
        path: 'brand/edit/:id?',
        name: 'BrandEdit',
        component: () => import('@/views/product/BrandEdit.vue'),
        meta: { title: '品牌编辑' }
      }
    ]
  },
  // 订单管理
  {
    path: '/order',
    component: Layout,
    meta: { title: '订单管理', icon: 'document' },
    children: [
      {
        path: 'list',
        name: 'OrderList',
        component: () => import('@/views/Order.vue'),
        meta: { title: '订单列表' }
      },
      {
        path: 'detail/:id',
        name: 'OrderDetail',
        component: () => import('@/views/order/OrderDetail.vue'),
        meta: { title: '订单详情' }
      },
      {
        path: 'refund',
        name: 'RefundManage',
        component: () => import('@/views/order/Refund.vue'),
        meta: { title: '退款管理' }
      },
      {
        path: 'refund/detail/:id',
        name: 'OrderRefundDetail',
        component: () => import('@/views/order/RefundDetail.vue'),
        meta: { title: '退款详情' }
      },
      {
        path: 'cart',
        name: 'CartManage',
        component: () => import('@/views/order/Cart.vue'),
        meta: { title: '购物车分析', hidden: true }
      }
    ]
  },
  // 营销管理
  {
    path: '/marketing',
    component: Layout,
    meta: { title: '营销管理', icon: 'star' },
    children: [
      {
        path: 'dashboard',
        name: 'MarketingDashboard',
        component: () => import('@/views/marketing/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'banner',
        name: 'BannerManage',
        component: () => import('@/views/Banner.vue'),
        meta: { title: '轮播图管理' }
      },
      {
        path: 'banner/add',
        name: 'BannerAdd',
        component: () => import('@/views/BannerDetail.vue'),
        meta: { title: '新建轮播图' }
      },
      {
        path: 'banner/view/:id',
        name: 'BannerView',
        component: () => import('@/views/BannerDetail.vue'),
        meta: { title: '轮播图详情' }
      },
      {
        path: 'banner/edit/:id',
        name: 'BannerEdit',
        component: () => import('@/views/BannerDetail.vue'),
        meta: { title: '编辑轮播图' }
      },
      {
        path: 'coupon',
        name: 'CouponManage',
        component: () => import('@/views/Coupon.vue'),
        meta: { title: '优惠券管理' }
      },
      {
        path: 'coupon/detail/:id',
        name: 'CouponDetail',
        component: () => import('@/views/marketing/CouponDetail.vue'),
        meta: { title: '优惠券详情' }
      },
      {
        path: 'coupon/edit/:id?',
        name: 'CouponEdit',
        component: () => import('@/views/marketing/CouponDetail.vue'),
        meta: { title: '优惠券编辑' }
      },
      {
        path: 'good-price',
        name: 'GoodPriceManage',
        component: () => import('@/views/marketing/GoodPrice.vue'),
        meta: { title: '中恒好价管理' }
      },
      {
        path: 'good-price/add',
        name: 'GoodPriceAdd',
        component: () => import('@/views/marketing/GoodPriceDetail.vue'),
        meta: { title: '添加好价商品' }
      },
      {
        path: 'good-price/view/:id',
        name: 'GoodPriceView',
        component: () => import('@/views/marketing/GoodPriceDetail.vue'),
        meta: { title: '好价商品详情' }
      },
      {
        path: 'good-price/edit/:id',
        name: 'GoodPriceEdit',
        component: () => import('@/views/marketing/GoodPriceDetail.vue'),
        meta: { title: '编辑好价商品' }
      },
      // 以下路由已隐藏 - 2026-01-05
      // {
      //   path: 'newbie-package',
      //   name: 'NewbiePackageManage',
      //   component: () => import('@/views/marketing/NewbiePackage.vue'),
      //   meta: { title: '新人福利' }
      // },
      {
        path: 'activity',
        name: 'ActivityManage',
        component: () => import('@/views/marketing/Activity.vue'),
        meta: { title: '活动管理' }
      },
      {
        path: 'activity/add',
        name: 'ActivityAdd',
        component: () => import('@/views/marketing/ActivityDetail.vue'),
        meta: { title: '新建活动', hidden: true }
      },
      {
        path: 'activity/:id',
        name: 'ActivityDetail',
        component: () => import('@/views/marketing/ActivityDetail.vue'),
        meta: { title: '活动详情', hidden: true }
      },
      {
        path: 'activity-signup',
        name: 'ActivitySignup',
        component: () => import('@/views/marketing/ActivitySignup.vue'),
        meta: { title: '活动报名' }
      },
      {
        path: 'verify-records',
        name: 'VerifyRecords',
        component: () => import('@/views/marketing/VerifyRecords.vue'),
        meta: { title: '核销记录' }
      },
      {
        path: 'activity-verify',
        name: 'ActivityVerify',
        redirect: '/marketing/verify-records',
        meta: { title: '活动核销', hidden: true }
      },
      {
        path: 'lottery',
        name: 'LotteryManage',
        component: () => import('@/views/marketing/Lottery.vue'),
        meta: { title: '抽奖管理' }
      },
      {
        path: 'lottery/config',
        name: 'LotteryConfig',
        component: () => import('@/views/marketing/LotteryConfig.vue'),
        meta: { title: '活动配置', hidden: true }
      },
      {
        path: 'lottery/prize/add',
        name: 'LotteryPrizeAdd',
        component: () => import('@/views/marketing/LotteryPrize.vue'),
        meta: { title: '添加奖品', hidden: true }
      },
      {
        path: 'lottery/prize/:id',
        name: 'LotteryPrizeEdit',
        component: () => import('@/views/marketing/LotteryPrize.vue'),
        meta: { title: '编辑奖品', hidden: true }
      },
      {
        path: 'lottery/prizes',
        name: 'LotteryPrizes',
        component: () => import('@/views/marketing/LotteryPrizes.vue'),
        meta: { title: '奖品管理', hidden: true }
      },
      // 以下路由已隐藏 - 2024-12-08
      // {
      //   path: 'group-buying',
      //   name: 'GroupBuyingManage',
      //   component: () => import('@/views/marketing/GroupBuying.vue'),
      //   meta: { title: '拼团管理' }
      // },
      // {
      //   path: 'promotion',
      //   name: 'PromotionManage',
      //   component: () => import('@/views/marketing/Promotion.vue'),
      //   meta: { title: '促销管理' }
      // },
      // {
      //   path: 'sign-in',
      //   name: 'SignInManage',
      //   component: () => import('@/views/marketing/SignIn.vue'),
      //   meta: { title: '签到管理' }
      // },
      // {
      //   path: 'navigation',
      //   name: 'NavigationManage',
      //   component: () => import('@/views/system/Navigation.vue'),
      //   meta: { title: '小程序导航' }
      // },
      // {
      //   path: 'flash-sale',
      //   name: 'FlashSaleManage',
      //   component: () => import('@/views/marketing/FlashSale.vue'),
      //   meta: { title: '限时特价' }
      // },
      // {
      //   path: 'store-service',
      //   name: 'StoreServiceManage',
      //   component: () => import('@/views/marketing/StoreService.vue'),
      //   meta: { title: '门店服务' }
      // },
      // {
      //   path: 'category-day',
      //   name: 'CategoryDayManage',
      //   component: () => import('@/views/marketing/CategoryDay.vue'),
      //   meta: { title: '品类日管理' }
      // },
      // {
      //   path: 'theme-tag',
      //   name: 'ThemeTagManage',
      //   component: () => import('@/views/marketing/ThemeTag.vue'),
      //   meta: { title: '主题标签管理' }
      // }
    ]
  },
  // 积分管理
  {
    path: '/points',
    component: Layout,
    meta: { title: '积分管理', icon: 'coin' },
    children: [
      {
        path: 'rules',
        name: 'PointsRules',
        component: () => import('@/views/points/Rules.vue'),
        meta: { title: '积分规则' }
      },
      {
        path: 'rules/detail/:id',
        name: 'PointsRuleDetail',
        component: () => import('@/views/points/RuleDetail.vue'),
        meta: { title: '积分规则详情' }
      },
      {
        path: 'rules/edit/:id?',
        name: 'PointsRuleEdit',
        component: () => import('@/views/points/RuleDetail.vue'),
        meta: { title: '积分规则编辑' }
      },
      {
        path: 'records',
        name: 'PointsRecords',
        component: () => import('@/views/points/Records.vue'),
        meta: { title: '积分明细' }
      },
      // 积分统计路由已隐藏 2024-12-18
      // {
      //   path: 'statistics',
      //   name: 'PointsStatistics',
      //   component: () => import('@/views/points/Statistics.vue'),
      //   meta: { title: '积分统计' }
      // },
      {
        path: 'mall',
        name: 'PointsMallManage',
        component: () => import('@/views/points/PointsMall.vue'),
        meta: { title: '积分商城' }
      },
      {
        path: 'mall/add',
        name: 'PointsMallAdd',
        component: () => import('@/views/points/PointsMallDetail.vue'),
        meta: { title: '新增积分商品', hidden: true }
      },
      {
        path: 'mall/edit/:id',
        name: 'PointsMallEdit',
        component: () => import('@/views/points/PointsMallDetail.vue'),
        meta: { title: '编辑积分商品', hidden: true }
      },
      {
        path: 'mall/detail/:id',
        name: 'PointsMallDetail',
        component: () => import('@/views/points/PointsMallDetail.vue'),
        meta: { title: '积分商品详情', hidden: true }
      },
      {
        path: 'exchange',
        name: 'PointsExchangeManage',
        component: () => import('@/views/points/PointsExchange.vue'),
        meta: { title: '兑换记录' }
      },
      {
        path: 'exchange/detail/:id',
        name: 'PointsExchangeDetail',
        component: () => import('@/views/points/PointsExchangeDetail.vue'),
        meta: { title: '兑换记录详情', hidden: true }
      },
      {
        path: 'verify',
        name: 'PointsVerify',
        component: () => import('@/views/points/PointsVerify.vue'),
        meta: { title: '礼品核销' }
      }
    ]
  },
  // 系统管理
  {
    path: '/system',
    component: Layout,
    meta: { title: '系统管理', icon: 'setting' },
    children: [
      {
        path: 'admin',
        name: 'AdminManage',
        component: () => import('@/views/system/AdminManage.vue'),
        meta: { title: '管理员管理' }
      },
      {
        path: 'admin/detail/:id',
        name: 'AdminDetail',
        component: () => import('@/views/system/AdminDetail.vue'),
        meta: { title: '管理员详情', hidden: true }
      },
      {
        path: 'admin/edit/:id',
        name: 'AdminEdit',
        component: () => import('@/views/system/AdminDetail.vue'),
        meta: { title: '编辑管理员', hidden: true }
      },
      {
        path: 'admin/add',
        name: 'AdminAdd',
        component: () => import('@/views/system/AdminDetail.vue'),
        meta: { title: '新增管理员', hidden: true }
      },
      {
        path: 'settings',
        name: 'SystemSettings',
        component: () => import('@/views/Settings.vue'),
        meta: { title: '系统设置' }
      },
      {
        path: 'icons',
        name: 'IconManagement',
        component: () => import('@/views/system/IconManagement.vue'),
        meta: { title: '图标管理' }
      },
      {
        path: 'feedback',
        name: 'FeedbackManage',
        component: () => import('@/views/system/Feedback.vue'),
        meta: { title: '用户反馈' }
      },
      {
        path: 'feedback/detail/:id',
        name: 'FeedbackDetail',
        component: () => import('@/views/system/FeedbackDetail.vue'),
        meta: { title: '反馈详情', hidden: true }
      },
      {
        path: 'merchant-repair',
        name: 'MerchantRepairManage',
        component: () => import('@/views/system/MerchantRepair.vue'),
        meta: { title: '商户报修' }
      },
      {
        path: 'merchant-repair/detail/:id',
        name: 'MerchantRepairDetail',
        component: () => import('@/views/system/MerchantRepairDetail.vue'),
        meta: { title: '报修详情', hidden: true }
      },
      {
        path: 'merchant-suggestion',
        name: 'MerchantSuggestionManage',
        component: () => import('@/views/system/MerchantSuggestion.vue'),
        meta: { title: '商户建议' }
      },
      {
        path: 'merchant-suggestion/detail/:id',
        name: 'MerchantSuggestionDetail',
        component: () => import('@/views/system/MerchantSuggestionDetail.vue'),
        meta: { title: '建议详情', hidden: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/system/Profile.vue'),
        meta: { title: '个人中心', hidden: true }
      },
      {
        path: 'announcement',
        name: 'AnnouncementManage',
        component: () => import('@/views/system/Announcement.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'announcement/detail/:id',
        name: 'AnnouncementDetail',
        component: () => import('@/views/system/AnnouncementDetail.vue'),
        meta: { title: '公告详情', hidden: true }
      },
      {
        path: 'announcement/edit/:id',
        name: 'AnnouncementEdit',
        component: () => import('@/views/system/AnnouncementDetail.vue'),
        meta: { title: '编辑公告', hidden: true }
      },
      {
        path: 'announcement/add',
        name: 'AnnouncementAdd',
        component: () => import('@/views/system/AnnouncementDetail.vue'),
        meta: { title: '新增公告', hidden: true }
      }
    ]
  },
  // 物流管理 - 已隐藏（系统不支持快递服务）2024-11-24
  // {
  //   path: '/logistics',
  //   component: Layout,
  //   meta: { title: '物流管理', icon: 'van' },
  //   children: [
  //     {
  //       path: 'company',
  //       name: 'LogisticsCompany',
  //       component: () => import('@/views/logistics/Logistics.vue'),
  //       meta: { title: '物流公司' }
  //     },
  //     {
  //       path: 'template',
  //       name: 'LogisticsTemplate',
  //       component: () => import('@/views/logistics/Template.vue'),
  //       meta: { title: '运费模板' }
  //     }
  //   ]
  // },
  // 财务管理
  {
    path: '/finance',
    component: Layout,
    meta: { title: '财务管理', icon: 'money' },
    children: [
      {
        path: 'online-income',
        name: 'OnlineIncome',
        component: () => import('@/views/finance/OnlineIncome.vue'),
        meta: { title: '线上订单收入' }
      },
      {
        path: 'online-income/detail/:id',
        name: 'OnlineIncomeDetail',
        component: () => import('@/views/finance/OnlineIncomeDetail.vue'),
        meta: { title: '订单收入详情', hidden: true }
      },
      {
        path: 'offline-cashier',
        name: 'OfflineCashier',
        component: () => import('@/views/finance/OfflineCashier.vue'),
        meta: { title: '线下收银流水' }
      },
      {
        path: 'offline-cashier/detail/:id',
        name: 'OfflineCashierDetail',
        component: () => import('@/views/finance/OfflineCashierDetail.vue'),
        meta: { title: '交易详情', hidden: true }
      },
      {
        path: 'financial-report',
        name: 'FinancialReport',
        component: () => import('@/views/finance/FinancialReport.vue'),
        meta: { title: '财务对账报表' }
      },
      {
        path: 'shop-revenue',
        name: 'ShopRevenue',
        component: () => import('@/views/finance/ShopRevenue.vue'),
        meta: { title: '店铺营业额' }
      },
      {
        path: 'shop-revenue/detail/:id',
        name: 'ShopRevenueDetail',
        component: () => import('@/views/finance/ShopRevenueDetail.vue'),
        meta: { title: '店铺营业详情', hidden: true }
      }
    ]
  },
  // 收银台
  {
    path: '/cashier',
    component: Layout,
    children: [
      {
        path: '',
        name: 'Cashier',
        component: () => import('@/views/cashier/Index.vue'),
        meta: { title: '收银台', icon: 'money' }
      }
    ]
  },
  // 数据统计
  {
    path: '/data',
    component: Layout,
    meta: { title: '数据分析', icon: 'data-analysis' },
    children: [
      {
        path: 'statistics',
        name: 'DataStatistics',
        component: () => import('@/views/data/Statistics.vue'),
        meta: { title: '数据统计' }
      }
    ]
  },
  // 停车管理
  {
    path: '/parking',
    component: Layout,
    meta: { title: '停车管理', icon: 'parking' },
    children: [
      {
        path: 'lot',
        name: 'ParkingLotManage',
        component: () => import('@/views/parking/ParkingLot.vue'),
        meta: { title: '停车场管理' }
      },
      {
        path: 'record',
        name: 'ParkingRecordManage',
        component: () => import('@/views/parking/ParkingRecord.vue'),
        meta: { title: '停车记录' }
      }
      // 以下页面暂未开发，先注释
      // {
      //   path: 'coupon',
      //   name: 'ParkingCouponManage',
      //   component: () => import('@/views/parking/ParkingCoupon.vue'),
      //   meta: { title: '停车优惠券' }
      // },
      // {
      //   path: 'invoice',
      //   name: 'ParkingInvoiceManage',
      //   component: () => import('@/views/parking/ParkingInvoice.vue'),
      //   meta: { title: '发票管理' }
      // }
    ]
  },
  // 信息管理
  {
    path: '/info',
    component: Layout,
    meta: { title: '信息管理', icon: 'document' },
    children: [
      {
        path: 'recruitment',
        name: 'RecruitmentManage',
        component: () => import('@/views/info/Recruitment.vue'),
        meta: { title: '招聘审核' }
      },
      {
        path: 'recruitment/detail/:id',
        name: 'RecruitmentDetail',
        component: () => import('@/views/info/RecruitmentDetail.vue'),
        meta: { title: '招聘详情', hidden: true }
      },
      {
        path: 'rental',
        name: 'RentalManage',
        component: () => import('@/views/info/Rental.vue'),
        meta: { title: '招租管理' }
      },
      {
        path: 'rental/detail/:id',
        name: 'RentalDetail',
        component: () => import('@/views/info/RentalDetail.vue'),
        meta: { title: '招租详情', hidden: true }
      },
      {
        path: 'rental/edit/:id?',
        name: 'RentalEdit',
        component: () => import('@/views/info/RentalEdit.vue'),
        meta: { title: '编辑招租', hidden: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 检查用户登录状态
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  // 如果访问的是登录或注册页面，直接放行
  if (to.path === '/login' || to.path === '/register') {
    // 如果已经登录，跳转到首页
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }
  
  // 访问其他页面需要验证登录状态
  if (!token) {
    // 未登录，跳转到登录页
    next('/login')
  } else {
    // 已登录，放行
    next()
  }
})

export default router
