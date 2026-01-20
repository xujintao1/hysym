# 商贸城会员管理系统

## 项目简介
这是与商贸城会员小程序配套的后台管理平台，提供完整的商城运营管理功能。系统采用前后端分离架构，支持Docker容器化部署，为小程序提供强大的数据支撑和管理能力。

## 系统特色
🎯 **功能完整** - 覆盖会员、商品、订单、店铺等核心业务模块  
🚀 **技术先进** - 采用Spring Boot 3 + Vue 3最新技术栈  
🐳 **容器化部署** - 支持Docker一键部署，环境统一  
📊 **数据可视化** - 丰富的图表和统计分析功能  
🎨 **界面美观** - 现代化管理界面，用户体验优秀  
🔒 **安全可靠** - 完善的权限控制和数据保护机制  

## 技术栈
- **后端**: Spring Boot 3.2 + MySQL 8.0 + Redis 7.0 + MyBatis Plus
- **前端**: Vue 3 + Element Plus + Vite + ECharts + Pinia
- **部署**: Docker + Docker Compose + Nginx
- **开发工具**: Maven + npm + Git

## 项目结构
```
商贸城会员系统/
├── backend/                   # Spring Boot 后端
│   ├── src/main/java/com/mallmember/
│   │   ├── config/           # 配置类
│   │   ├── controller/       # 控制器
│   │   ├── entity/          # 实体类
│   │   ├── mapper/          # 数据访问层
│   │   ├── service/         # 业务逻辑层
│   │   └── common/          # 通用组件
│   ├── src/main/resources/
│   │   ├── db/              # 数据库脚本
│   │   ├── application.yml   # 配置文件
│   │   └── application-prod.yml
│   ├── pom.xml              # Maven依赖
│   └── Dockerfile           # Docker构建文件
├── frontend/                  # Vue 3 前端
│   ├── src/
│   │   ├── components/      # 组件
│   │   ├── views/          # 页面
│   │   ├── router/         # 路由
│   │   └── main.js         # 入口文件
│   ├── public/             # 静态资源
│   ├── package.json        # npm依赖
│   ├── vite.config.js      # Vite配置
│   ├── nginx.conf          # Nginx配置
│   └── Dockerfile          # Docker构建文件
├── docker-compose.yml        # Docker编排配置
├── start.bat                 # Windows启动脚本
├── start.sh                  # Linux启动脚本
├── 部署说明.md               # 详细部署文档
├── API文档.md                # API接口文档
└── README.md                # 项目说明
```

## 功能模块

### 🏪 商城管理
- 商品管理（增删改查、库存管理、分类管理）
- 店铺管理（店铺信息、经营状态）
- 品牌管理（品牌信息、授权管理）

### 👥 用户管理
- 会员管理（会员信息、等级管理、积分余额）
- 管理员管理（权限分配、操作记录）

### 📦 订单管理
- 订单查询（支持多条件筛选）
- 订单状态管理（支付、发货、完成、取消）
- 订单统计分析

### 📊 数据统计
- 销售数据分析（趋势图表、同比环比）
- 用户增长统计
- 商品销售排行
- 地区销售分布
- 活动管理（抽奖、拼团、每日红包）
- 轮播广告管理

### 📊 数据分析
- 销售统计
- 用户行为分析
- 商品销量排行

## 快速开始

### 使用Docker部署
```bash
# 克隆项目
git clone [项目地址]

# 启动所有服务
docker-compose up -d

# 访问管理后台
http://localhost:8080
```

### 开发环境

#### 后端开发
```bash
cd backend
mvn spring-boot:run
```

#### 前端开发
```bash
cd frontend
npm install
npm run dev
```

## 接口文档
- Swagger UI: http://localhost:8080/swagger-ui.html
- API文档: http://localhost:8080/api-docs

## 默认账号
- 管理员: admin / 123456
- 普通用户: user / 123456

## 数据库初始化
系统启动时会自动创建数据库表并初始化基础数据。

## 更新日志

### v1.3.9 (2024-12-08)
**🐛 Bug修复 - 财务管理模块订单与店铺绑定、UI优化**

**线上订单收入页面**
- 修复表格没有延伸到页面右边界：添加`style="width: 100%"`
- 新增店铺筛选功能：添加店铺下拉选择器
- 新增店铺名称列：显示订单所属店铺
- 后端接口增强：`/api/order/merchant/list`支持`shopId`参数，返回`shopName`字段

**线下收银流水页面**
- 修复表格宽度问题：添加`style="width: 100%"`
- 修复统计卡片逻辑错误：
  - "会员卡支付"改为"今日充值"
  - "微信支付"改为"累计消费"
  - 统计数据来源修正：今日消费、今日笔数、今日充值、累计消费

**说明**
- 线上订单与店铺绑定：Order表有shopId字段，现可按店铺筛选和查看
- 线下收银流水是会员卡交易（充值/消费/退款），不涉及店铺

### v1.3.8 (2024-12-08)
**✨ 新功能 + 🐛 Bug修复 - 店铺营业额报表、积分和财务模块完善**

**新增功能**
- 新增店铺营业额报表页面：`/finance/shop-revenue`
- 新增后端接口：`GET /api/finance/shop-revenue` - 店铺营业额统计
- 新增后端接口：`GET /api/finance/shop-revenue/{shopId}` - 单店铺详情

**积分管理模块修复**
- 修复API路径不匹配：后端`/api/points/add`改为`/api/points/adjust`
- 修复规则状态切换：后端`@RequestParam`改为`@RequestBody`
- 修复时间格式带T的问题：使用`DateTimeFormatter`格式化为`yyyy-MM-dd HH:mm:ss`
- 修复导出字段不匹配：`getReason()`→`getRemark()`，`getBalance()`→`getSource()`
- 新增积分记录导出接口：`/api/points/records/export`
- 新增手动调整积分功能：Records.vue添加调整对话框

**财务管理模块修复**
- 修复线上订单查询接口：添加`paymentType`、`orderStatus`、`startDate`、`endDate`参数
- 修复线下收银统计负数问题：交易金额改为取绝对值统计
- 后端`/api/order/merchant/list`接口现支持完整条件查询

**说明**
- 积分记录中"当前余额"显示的是用户当前总积分，而非该笔交易后的余额（设计如此）
- 积分统计卡片中"当前总额"是全系统所有用户积分之和，不是重复统计

**已验证的功能**
| 模块 | 页面 | 增 | 删 | 改 | 查 | 条件查询 | 导出 |
|------|------|---|---|---|---|---------|------|
| 积分规则 | Rules.vue | ✅ | ✅ | ✅ | ✅ | ✅ | - |
| 积分记录 | Records.vue | ✅(调整) | - | - | ✅ | ✅ | ✅ |
| 积分统计 | Statistics.vue | - | - | - | ✅ | ✅ | - |
| 财务报表 | FinancialReport.vue | - | - | - | ✅ | ✅ | ✅ |
| 线上收入 | OnlineIncome.vue | - | - | - | ✅ | ✅ | ✅ |
| 线下流水 | OfflineCashier.vue | - | - | - | ✅ | ✅ | ✅ |
| 店铺营业额 | ShopRevenue.vue | - | - | - | ✅ | ✅ | 🚧 |

**后端接口验证**
- PointsManagementController：规则CRUD、统计、调整积分、导出 ✅
- FinanceController：日报/月报/对账/导出/店铺营业额 ✅
- OrderManagementController：商家订单列表（已增强条件查询） ✅
- MemberCardController：交易记录CRUD/统计/导出 ✅

### v1.3.6 (2024-12-08)
**🐛 Bug修复 - 热销好价字段映射、店铺管理图片预览**

**营销管理Dashboard**
- 修复热销好价商品TOP5中好价和销量显示0的问题
  - 字段名修复：前端`price`改为`currentPrice`（匹配后端实体）
  - 数据库验证：good_price表有真实数据（总销量1232，最高351）

**店铺管理模块修复**
- Shop.vue：修复el-radio重复的value属性
- Shop.vue：为查看详情对话框的3处图片添加防闪屏属性

**📊 数据真实性再次验证**
```sql
-- good_price表有真实销量数据
id=20: GAP T, current_price=132.00, total_sold=351
id=22: ZARA, current_price=14.00, total_sold=302
id=21: GAP, current_price=46.00, total_sold=255
```

**⚠️ 重要提示**
- 购物车分析页面使用真实后端数据，不是假数据
- 优惠券领取趋势已改为从后端/api/coupon/trend获取
- 需要重启后端服务使修改生效

### v1.3.5 (2024-12-08)
**🐛 Bug修复 - 退款统计、营销趋势图、图片预览全面修复**

**退款管理模块**
- 修复退款统计卡片逻辑：已同意 = 审核通过(status=2) + 已退款(status=4)
- 修复退款总额只统计已同意/已退款的金额
- 新增退款记录导出功能（后端/api/refund/export接口）
- 为退款凭证图片添加预览防闪屏属性

**营销管理模块**
- 修复喵街好价统计数据显示0的问题（字段名映射：total/online/totalSold）
- 修复优惠券领取趋势图使用假数据问题（新增/api/coupon/trend接口获取真实数据）
- 新增后端ICouponService.getCouponReceiveTrend方法

**图片预览全面优化**
- ShopAudit.vue：店铺资料审核页面所有图片添加预览功能
- ShopApplyAudit.vue：商户入驻审核页面图片添加防闪屏属性

**📊 数据验证结果**
- 购物车数据：数据库有22条真实记录 ✅
- 喵街好价数据：数据库有15条记录（14条上架，总销量272） ✅
- 退款数据：数据库有13条记录（全部status=4已退款，共¥2840） ✅
- 优惠券领取数据：数据库有真实领取记录 ✅

### v1.3.4 (2024-12-08)
**🐛 Bug修复 - 多模块综合修复**
- 修复商品列表轮播图字段无数据问题（后端SQL查询添加p.images字段）
- 修复商品详情弹框图片放大闪屏问题（添加preview-teleported和hide-on-click-modal属性）
- 修复退款管理页面统计卡片数据不正确（字段映射: agreedCount→approvedCount）
- 修复商品列表主图预览闪屏问题
- 为店铺管理列表Logo添加图片预览功能

**📝 数据说明**
- 购物车分析页面使用真实数据（后端CartServiceImpl从数据库获取）
- 营销管理Dashboard使用真实数据（后端各Controller均有stats接口）
- 商品名称显示"未知商品"表示该商品已被删除

**🏪 店铺管理模块检查结果**
- Shop.vue：店铺列表管理 ✅
- ShopAudit.vue：店铺资料审核 ✅
- ShopApplyAudit.vue：商户入驻审核 ✅
- ShopCategory.vue：店铺分类管理 ✅

### v1.3.3 (2024-12-08)
**🐛 Bug修复 - 商品管理与营销模块全面审查**
- 修复Product.vue商品详情弹框缺少轮播图展示（新增轮播图缩略图区域）
- 添加parseCarouselImages和getPreviewImages工具函数
- 修复Activity.vue导入路径错误（@/api/request → @/utils/request）
- 修复ThemeTag.vue表单标签乱码问题
- 修复Dashboard.vue API响应判断逻辑（适配request拦截器）
- 修复Promotion.vue API响应判断逻辑

**📝 营销管理模块检查结果**
- Dashboard.vue：营销数据统计面板 ✅
- GoodPrice.vue：喵街好价管理 ✅
- GroupBuying.vue：拼团管理 ✅  
- FlashSale.vue：限时秒杀 ✅
- NewbiePackage.vue：新人礼包 ✅
- Activity.vue：营销活动 ✅
- SignIn.vue：签到活动 ✅
- StoreService.vue：店铺服务 ✅
- ThemeTag.vue：主题标签 ✅
- Promotion.vue：促销管理 ✅
- CategoryDay.vue：品类日管理 ✅

### v1.3.2 (2024-12-08)
**🐛 Bug修复 - 订单管理模块全面审查**
- 修复Order.vue店铺筛选下拉框无数据问题（onMounted添加loadShops调用）
- 修复Product.vue商品列表缺少轮播图列展示（新增轮播图数量列）
- 修复Cart.vue购物车分析页面API响应判断逻辑（适配request拦截器）
- 修复LogisticsManagement.vue物流公司状态切换无效问题（添加API调用）

**📝 代码质量改进**
- 添加getCarouselCount工具函数解析轮播图JSON
- 统一API响应处理方式，移除res.code===200的错误判断
- 补充错误日志输出，便于调试

**✅ 关于商品默认下架状态说明**
- 商户新增商品默认状态为"下架"是**合理设计**
- 原因：新增商品需要先通过管理员审核，审核通过后才能上架销售
- 审核流程：待审核(0) → 审核通过(1) → 管理员上架

### v1.3.1 (2024-12-08)
**🐛 Bug修复 - 商品管理与订单管理模块审查**
- 修复商品管理统计卡片数据错误（从当前页计算改为后端API统计）
- 添加 `/api/product/statistics` 后端API接口
- 修复订单管理重置搜索时遗漏店铺筛选条件
- 退款管理页面添加导出功能
- 优化操作后统计数据实时刷新（审核、删除、上下架等操作）
- 精简营销中心路由（隐藏暂未使用的功能模块）

**📝 代码质量改进**
- 商品管理：审核/删除/上下架操作后自动刷新统计数据
- 订单管理：完成/取消订单后自动刷新统计数据
- 退款管理：新增导出按钮和处理函数

### v1.3.0 (2024-12-05)
**🔧 会员等级简化**
- 简化会员体系为两种：**非会员** 和 **会员**
- 删除原有4级等级体系（普通、银卡、金卡、钻石）
- 用户开通会员卡即自动升级为"会员"
- 更新数据库 `member_levels` 表，只保留2条记录
- 清空 `member_upgrade_rule` 表（不再需要自动升级）
- 前端会员等级页面更新为简化说明

**📊 商户统计优化**
- 商户首页区分显示"线上订单"和"店内收银"
- 数据统计页面顾客分析包含收银台交易数据
- 收银记录列表样式优化，防止内容被截断
- 修复收银页面API响应数据判断逻辑

### v1.2.1 (2024-12-01)
**🐛 Bug修复**
- 修复店铺资料管理页面数据解包不一致问题
- 修复店铺审核历史加载失败问题
- 修复默认Logo图片路径不存在导致的500错误
- 优化小程序request工具类的数据处理逻辑

**📝 详细说明**
- 统一所有商户端页面的数据解包方式
- 添加Logo占位符避免图片加载错误
- 详见：`✅店铺资料管理数据解包问题修复.md`

### v1.3.0 (2026-01-06)
**🐛 重要Bug修复**
- 修复会员卡累计消费显示负数问题（消费/退款方法添加null检查）
- 修复员工解除后shop_id未清空问题（使用UpdateWrapper显式设置null值）
- 修复员工添加时"已是员工"误判问题（checkUserInShop添加status=1条件）
- 修复员工添加时"数据已存在"错误（支持重新激活已禁用的员工记录）
- 修复用户删除为软删除问题（新增physicalDeleteById物理删除方法）
- 修复前端删除后fetchMembers未定义错误（改为loadData）

**🎨 页面优化**
- "商户用户"页面改为"店铺管理"
- 统计卡片改为按店铺维度统计（店铺总数、营业中、已关闭、店主数量）
- 新增 `/api/shops/stats` 店铺统计API

### v1.2.0 (2024-11-30)
**🎉 新功能**
- 实施"一后台两小程序"方案A（悬浮切换按钮 + 首页快捷入口）
- 完成店铺审核系统开发
- 商户端优惠券管理功能完善

### v1.1.0 (2024-11-29)
**🎉 新功能**
- 多商户平台集成优化
- 商户端4个核心页面开发完成
- 店铺资料管理系统

### v1.0.0 (2024-11-28)
**🎉 初始版本**
- 基础会员管理功能
- 订单管理系统
- 商品管理系统
- 积分管理模块
