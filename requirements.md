# 需求文档 - 管理后台CRUD功能增强

## 简介

本文档定义了商贸城会员系统管理后台的功能增强需求，主要包括补充缺失的管理页面和完善各模块的增删改查（CRUD）操作，特别是涉及图片上传的功能模块。

## 术语表

- **AdminSystem**: 商贸城会员系统管理后台
- **CRUD**: 创建（Create）、读取（Read）、更新（Update）、删除（Delete）操作
- **ImageUpload**: 图片上传组件
- **ShopEntity**: 店铺实体，包含店铺基本信息和Logo图片
- **ProductEntity**: 商品实体，包含商品信息和商品图片
- **BrandEntity**: 品牌实体，包含品牌信息和Logo图片
- **CategoryEntity**: 商品分类实体，包含分类信息和图标/图片
- **BannerEntity**: 轮播图实体，包含广告图片和跳转链接
- **CouponEntity**: 优惠券实体
- **PromotionEntity**: 活动推广实体
- **GroupBuyingEntity**: 拼团活动实体
- **MemberLevelEntity**: 会员等级实体
- **NavigationEntity**: 导航模块实体

## 需求

### 需求 1: 店铺管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够完整管理店铺信息（包括店铺Logo图片），以便维护商贸城的店铺数据。

#### 验收标准

1. THE AdminSystem SHALL 提供店铺列表页面，显示所有店铺的名称、Logo、位置、电话和状态
2. WHEN 管理员点击"添加店铺"按钮，THE AdminSystem SHALL 显示店铺创建表单，包含名称、描述、Logo上传、位置、电话和状态字段
3. WHEN 管理员在店铺表单中上传Logo图片，THE AdminSystem SHALL 验证图片格式为JPG、PNG或GIF，且文件大小不超过2MB
4. WHEN 管理员提交店铺创建表单，THE AdminSystem SHALL 保存店铺信息到数据库并返回成功消息
5. WHEN 管理员点击店铺列表中的"编辑"按钮，THE AdminSystem SHALL 显示预填充当前店铺数据的编辑表单
6. WHEN 管理员点击店铺列表中的"删除"按钮，THE AdminSystem SHALL 显示确认对话框，确认后删除该店铺记录

### 需求 2: 商品管理图片上传功能

**用户故事:** 作为系统管理员，我希望在添加或编辑商品时能够上传商品图片，以便为商品提供视觉展示。

#### 验收标准

1. WHEN 管理员在商品表单中点击图片上传区域，THE AdminSystem SHALL 打开文件选择对话框
2. THE AdminSystem SHALL 支持上传JPG、PNG、GIF格式的图片文件
3. WHEN 管理员选择图片文件，THE AdminSystem SHALL 验证文件大小不超过5MB
4. WHEN 图片上传成功，THE AdminSystem SHALL 在表单中显示图片预览
5. THE AdminSystem SHALL 允许管理员删除已上传的图片并重新上传
6. WHEN 管理员保存商品信息，THE AdminSystem SHALL 将图片URL保存到ProductEntity的image字段

### 需求 3: 品牌管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够管理商品品牌信息（包括品牌Logo），以便组织和分类商品。

#### 验收标准

1. THE AdminSystem SHALL 提供品牌列表页面，显示品牌名称、Logo、排序权重和状态
2. WHEN 管理员点击"添加品牌"按钮，THE AdminSystem SHALL 显示品牌创建表单
3. THE AdminSystem SHALL 在品牌表单中提供Logo图片上传功能，支持JPG、PNG格式，文件大小限制为2MB
4. WHEN 管理员提交品牌表单，THE AdminSystem SHALL 验证品牌名称不为空且唯一
5. THE AdminSystem SHALL 支持编辑现有品牌信息，包括更新Logo图片
6. WHEN 管理员删除品牌，THE AdminSystem SHALL 检查是否有商品关联该品牌，如有则提示无法删除

### 需求 4: 商品分类管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够管理商品分类（包括分类图标和图片），以便建立商品分类体系。

#### 验收标准

1. THE AdminSystem SHALL 提供分类列表页面，以树形结构显示分类层级关系
2. THE AdminSystem SHALL 支持创建顶级分类和子分类
3. WHEN 管理员创建或编辑分类，THE AdminSystem SHALL 提供图标和图片上传功能
4. THE AdminSystem SHALL 验证分类名称在同一父级下唯一
5. THE AdminSystem SHALL 支持拖拽调整分类排序权重
6. WHEN 管理员删除分类，THE AdminSystem SHALL 检查是否有子分类或关联商品，如有则提示无法删除

### 需求 5: 轮播图管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够管理首页轮播图（包括广告图片），以便进行营销推广。

#### 验收标准

1. THE AdminSystem SHALL 提供轮播图列表页面，显示标题、图片预览、跳转链接、排序和状态
2. WHEN 管理员创建轮播图，THE AdminSystem SHALL 要求上传广告图片，推荐尺寸为750x400像素
3. THE AdminSystem SHALL 验证轮播图图片格式为JPG或PNG，文件大小不超过3MB
4. THE AdminSystem SHALL 提供跳转类型选择：URL链接、商品详情、商品分类
5. WHEN 跳转类型为商品或分类，THE AdminSystem SHALL 提供选择器选择目标商品或分类
6. THE AdminSystem SHALL 支持设置轮播图的开始时间和结束时间
7. THE AdminSystem SHALL 支持拖拽调整轮播图显示顺序

### 需求 6: 优惠券管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够创建和管理优惠券，以便开展促销活动。

#### 验收标准

1. THE AdminSystem SHALL 提供优惠券列表页面，显示名称、类型、优惠值、有效期和状态
2. WHEN 管理员创建优惠券，THE AdminSystem SHALL 提供类型选择：折扣券或代金券
3. WHEN 优惠券类型为折扣券，THE AdminSystem SHALL 验证折扣值在0.1到0.99之间
4. WHEN 优惠券类型为代金券，THE AdminSystem SHALL 验证代金额为正数
5. THE AdminSystem SHALL 要求设置最低消费金额、发行总数、开始时间和结束时间
6. THE AdminSystem SHALL 在列表中显示已使用数量和剩余数量
7. THE AdminSystem SHALL 支持启用或禁用优惠券

### 需求 7: 活动管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够创建和管理营销活动，以便吸引用户参与。

#### 验收标准

1. THE AdminSystem SHALL 提供活动列表页面，显示活动标题、类型、时间范围和状态
2. WHEN 管理员创建活动，THE AdminSystem SHALL 提供活动类型选择：拼团、秒杀、折扣
3. THE AdminSystem SHALL 支持上传活动图片，文件大小限制为3MB
4. THE AdminSystem SHALL 要求设置活动开始时间和结束时间
5. WHEN 活动结束时间早于开始时间，THE AdminSystem SHALL 显示验证错误
6. THE AdminSystem SHALL 支持编辑进行中的活动信息
7. THE AdminSystem SHALL 在活动结束后自动更新状态为已结束

### 需求 8: 拼团管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够创建和管理拼团活动，以便促进商品销售。

#### 验收标准

1. THE AdminSystem SHALL 提供拼团列表页面，显示商品名称、拼团价格、成团人数和状态
2. WHEN 管理员创建拼团，THE AdminSystem SHALL 提供商品选择器选择参与拼团的商品
3. THE AdminSystem SHALL 要求设置拼团价格、最少成团人数和最多成团人数
4. WHEN 拼团价格高于或等于商品原价，THE AdminSystem SHALL 显示警告提示
5. THE AdminSystem SHALL 验证最少成团人数至少为2人
6. THE AdminSystem SHALL 在列表中显示当前参团人数和成团次数
7. THE AdminSystem SHALL 支持手动结束拼团活动

### 需求 9: 会员等级管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够配置会员等级体系，以便实施会员激励策略。

#### 验收标准

1. THE AdminSystem SHALL 提供会员等级列表页面，显示等级名称、最低积分和折扣率
2. WHEN 管理员创建会员等级，THE AdminSystem SHALL 要求输入等级名称、最低积分和折扣率
3. THE AdminSystem SHALL 验证折扣率在0.01到1.00之间
4. THE AdminSystem SHALL 验证同一最低积分值不能重复
5. THE AdminSystem SHALL 按最低积分从低到高排序显示等级列表
6. THE AdminSystem SHALL 支持编辑等级信息但不允许修改已有用户的等级
7. WHEN 管理员删除等级，THE AdminSystem SHALL 检查是否有用户属于该等级，如有则禁止删除

### 需求 10: 导航管理CRUD功能

**用户故事:** 作为系统管理员，我希望能够配置首页导航模块，以便引导用户访问不同功能。

#### 验收标准

1. THE AdminSystem SHALL 提供导航列表页面，显示导航名称、图标、类型和排序
2. WHEN 管理员创建导航项，THE AdminSystem SHALL 提供类型选择：页面、分类、外部链接
3. THE AdminSystem SHALL 支持上传导航图标，推荐尺寸为64x64像素
4. WHEN 导航类型为页面，THE AdminSystem SHALL 提供页面路径输入框
5. WHEN 导航类型为分类，THE AdminSystem SHALL 提供分类选择器
6. WHEN 导航类型为外部链接，THE AdminSystem SHALL 验证URL格式正确
7. THE AdminSystem SHALL 支持设置导航角标文字
8. THE AdminSystem SHALL 支持拖拽调整导航显示顺序
9. THE AdminSystem SHALL 限制导航项数量不超过10个

### 需求 11: 统计分析页面

**用户故事:** 作为系统管理员，我希望能够查看系统的统计数据，以便了解业务运营情况。

#### 验收标准

1. THE AdminSystem SHALL 提供统计分析页面，显示关键业务指标
2. THE AdminSystem SHALL 显示今日订单数、今日销售额、今日新增用户数和商品总数
3. THE AdminSystem SHALL 提供日期范围选择器，支持查询指定时间段的数据
4. THE AdminSystem SHALL 以图表形式展示销售趋势、订单状态分布和热门商品排行
5. THE AdminSystem SHALL 支持导出统计数据为Excel文件
6. WHEN 管理员选择日期范围，THE AdminSystem SHALL 在3秒内返回统计结果

### 需求 12: 图片上传通用功能

**用户故事:** 作为系统管理员，我希望系统提供统一的图片上传体验，以便在各个模块中方便地上传图片。

#### 验收标准

1. THE AdminSystem SHALL 提供可复用的ImageUpload组件
2. THE ImageUpload组件 SHALL 支持点击上传和拖拽上传两种方式
3. WHEN 用户拖拽文件到上传区域，THE ImageUpload组件 SHALL 高亮显示上传区域边框
4. THE ImageUpload组件 SHALL 在上传过程中显示进度条
5. WHEN 图片上传失败，THE ImageUpload组件 SHALL 显示错误提示信息
6. THE ImageUpload组件 SHALL 支持配置允许的文件格式和大小限制
7. THE ImageUpload组件 SHALL 在上传成功后显示图片预览和删除按钮
8. THE AdminSystem SHALL 将上传的图片存储到服务器指定目录，并返回可访问的URL
