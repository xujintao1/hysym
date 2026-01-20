# 设计文档 - 管理后台CRUD功能增强

## 概述

本文档描述商贸城会员系统管理后台CRUD功能增强的技术设计方案。系统采用前后端分离架构，后端使用Spring Boot + MyBatis Plus，前端使用Vue 3 + Element Plus。

## 架构设计

### 技术栈

**后端:**
- Spring Boot 2.7+
- MyBatis Plus 3.5+
- MySQL 8.0
- Swagger 3.0 (API文档)

**前端:**
- Vue 3 (Composition API)
- Element Plus (UI组件库)
- Vue Router (路由管理)
- Axios (HTTP客户端)

### 分层架构

```
前端层 (Frontend)
├── Views (页面组件)
├── Components (通用组件)
├── API (接口调用)
└── Router (路由配置)

后端层 (Backend)
├── Controller (控制器层)
├── Service (业务逻辑层)
├── Mapper (数据访问层)
└── Entity (实体类)
```

## 组件设计

### 1. 图片上传组件 (ImageUpload.vue)

**功能特性:**
- 支持点击上传和拖拽上传
- 图片预览和删除
- 文件格式和大小验证
- 上传进度显示
- 错误处理

**Props:**
- modelValue: String (图片URL)
- disabled: Boolean (是否禁用)
- placeholder: String (占位文本)
- tip: String (提示信息)
- maxSize: Number (最大文件大小，MB)

**Events:**
- update:modelValue (更新图片URL)

### 2. 文件上传服务 (UploadController)

**API端点:**
- POST /api/upload/image - 单图片上传
- POST /api/upload/images - 批量图片上传
- DELETE /api/upload/image - 删除图片

**文件存储策略:**
- 存储路径: /app/uploads/yyyy/MM/dd/
- 文件命名: UUID + 原扩展名
- URL前缀: /uploads/

## 数据模型

### 店铺实体 (Shop)

```java
@TableName("shops")
public class Shop {
    private Long id;
    private String name;
    private String description;
    private String logo;
    private String location;
    private String phone;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 品牌实体 (Brand)

```java
@TableName("brands")
public class Brand {
    private Long id;
    private String name;
    private String logo;
    private String description;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 商品分类实体 (Category)

```java
@TableName("categories")
public class Category {
    private Long id;
    private String name;
    private Long parentId;
    private String icon;
    private String image;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 轮播图实体 (Banner)

```java
@TableName("banners")
public class Banner {
    private Long id;
    private String title;
    private String imageUrl;
    private String linkUrl;
    private String linkType;
    private Long targetId;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 优惠券实体 (Coupon)

```java
@TableName("coupons")
public class Coupon {
    private Long id;
    private String name;
    private String type;
    private BigDecimal value;
    private BigDecimal minAmount;
    private Integer totalCount;
    private Integer usedCount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createdAt;
}
```

### 活动实体 (Promotion)

```java
@TableName("promotions")
public class Promotion {
    private Long id;
    private String title;
    private String subtitle;
    private String description;
    private String image;
    private String type;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 拼团实体 (GroupBuying)

```java
@TableName("group_buying")
public class GroupBuying {
    private Long id;
    private Long productId;
    private Long promotionId;
    private BigDecimal groupPrice;
    private Integer minPeople;
    private Integer maxPeople;
    private Integer currentPeople;
    private Integer successCount;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 会员等级实体 (MemberLevel)

```java
@TableName("member_levels")
public class MemberLevel {
    private Long id;
    private String name;
    private Integer minPoints;
    private BigDecimal discount;
    private String description;
    private LocalDateTime createdAt;
}
```

### 导航实体 (NavigationItem)

```java
@TableName("navigation_items")
public class NavigationItem {
    private Long id;
    private String name;
    private String icon;
    private String type;
    private String target;
    private String badge;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

## 接口设计

### RESTful API规范

所有API遵循统一的响应格式:

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 通用CRUD接口模式

每个管理模块提供以下标准接口:

1. **分页查询列表**
   - GET /api/{module}/list
   - 参数: current, size, 搜索条件
   - 返回: Page对象

2. **获取详情**
   - GET /api/{module}/{id}
   - 返回: 实体对象

3. **新增**
   - POST /api/{module}
   - 请求体: 实体对象
   - 返回: Boolean

4. **更新**
   - PUT /api/{module}
   - 请求体: 实体对象
   - 返回: Boolean

5. **删除**
   - DELETE /api/{module}/{id}
   - 返回: Boolean

### 具体模块接口

#### 品牌管理 API

- GET /api/brand/list - 分页查询品牌列表
- GET /api/brand/{id} - 获取品牌详情
- POST /api/brand - 新增品牌
- PUT /api/brand - 更新品牌
- DELETE /api/brand/{id} - 删除品牌

#### 分类管理 API

- GET /api/category/list - 分页查询分类列表
- GET /api/category/tree - 获取分类树
- GET /api/category/{id} - 获取分类详情
- POST /api/category - 新增分类
- PUT /api/category - 更新分类
- DELETE /api/category/{id} - 删除分类
- PUT /api/category/sort - 更新分类排序

#### 轮播图管理 API

- GET /api/banner/list - 分页查询轮播图列表
- GET /api/banner/{id} - 获取轮播图详情
- POST /api/banner - 新增轮播图
- PUT /api/banner - 更新轮播图
- DELETE /api/banner/{id} - 删除轮播图
- PUT /api/banner/sort - 更新轮播图排序

#### 优惠券管理 API

- GET /api/coupon/list - 分页查询优惠券列表
- GET /api/coupon/{id} - 获取优惠券详情
- POST /api/coupon - 新增优惠券
- PUT /api/coupon - 更新优惠券
- DELETE /api/coupon/{id} - 删除优惠券
- POST /api/coupon/{id}/enable - 启用优惠券
- POST /api/coupon/{id}/disable - 禁用优惠券

#### 活动管理 API

- GET /api/promotion/list - 分页查询活动列表
- GET /api/promotion/{id} - 获取活动详情
- POST /api/promotion - 新增活动
- PUT /api/promotion - 更新活动
- DELETE /api/promotion/{id} - 删除活动

#### 拼团管理 API

- GET /api/group-buying/list - 分页查询拼团列表
- GET /api/group-buying/{id} - 获取拼团详情
- POST /api/group-buying - 新增拼团
- PUT /api/group-buying - 更新拼团
- DELETE /api/group-buying/{id} - 删除拼团
- POST /api/group-buying/{id}/end - 结束拼团

#### 会员等级管理 API

- GET /api/member-level/list - 查询会员等级列表
- GET /api/member-level/{id} - 获取会员等级详情
- POST /api/member-level - 新增会员等级
- PUT /api/member-level - 更新会员等级
- DELETE /api/member-level/{id} - 删除会员等级

#### 导航管理 API

- GET /api/navigation/list - 查询导航列表
- GET /api/navigation/{id} - 获取导航详情
- POST /api/navigation - 新增导航
- PUT /api/navigation - 更新导航
- DELETE /api/navigation/{id} - 删除导航
- PUT /api/navigation/sort - 更新导航排序

## 前端页面设计

### 页面结构

所有管理页面遵循统一的布局结构:

```
┌─────────────────────────────────────┐
│ 操作栏 (新增按钮等)                    │
├─────────────────────────────────────┤
│ 搜索区域 (搜索条件 + 搜索/重置按钮)      │
├─────────────────────────────────────┤
│ 数据表格 (列表数据 + 操作列)            │
├─────────────────────────────────────┤
│ 分页组件                              │
└─────────────────────────────────────┘

编辑对话框 (弹窗)
┌─────────────────────────────────────┐
│ 标题 (新增/编辑)                       │
├─────────────────────────────────────┤
│ 表单内容                              │
│ - 基本信息字段                         │
│ - 图片上传组件                         │
│ - 其他配置项                          │
├─────────────────────────────────────┤
│ 底部按钮 (取消 / 确定)                 │
└─────────────────────────────────────┘
```

### 路由配置

需要添加的新路由:

```javascript
// 品牌管理路由 (已存在于product模块下)
{
  path: '/product/brand',
  component: () => import('@/views/product/brand.vue'),
  meta: { title: '品牌管理' }
}

// 分类管理路由 (已存在于product模块下)
{
  path: '/product/category',
  component: () => import('@/views/product/category.vue'),
  meta: { title: '分类管理' }
}

// 轮播图管理路由 (已存在于marketing模块下)
{
  path: '/marketing/banner',
  component: () => import('@/views/marketing/banner.vue'),
  meta: { title: '轮播图管理' }
}

// 优惠券管理路由 (已存在于marketing模块下)
{
  path: '/marketing/coupon',
  component: () => import('@/views/marketing/coupon.vue'),
  meta: { title: '优惠券管理' }
}

// 活动管理路由 (已存在于marketing模块下)
{
  path: '/marketing/activity',
  component: () => import('@/views/marketing/activity.vue'),
  meta: { title: '活动管理' }
}

// 拼团管理路由 (已存在于marketing模块下)
{
  path: '/marketing/group-buying',
  component: () => import('@/views/marketing/group-buying.vue'),
  meta: { title: '拼团管理' }
}

// 会员等级管理 (需要新增)
{
  path: '/user/member-level',
  component: () => import('@/views/user/member-level.vue'),
  meta: { title: '会员等级' }
}

// 导航管理路由 (已存在于system模块下)
{
  path: '/system/navigation',
  component: () => import('@/views/system/navigation.vue'),
  meta: { title: '导航管理' }
}
```

## 错误处理

### 前端错误处理

- 使用Element Plus的Message组件显示错误信息
- 网络错误统一拦截处理
- 表单验证错误实时提示

### 后端错误处理

- 使用全局异常处理器
- 业务异常返回明确的错误码和消息
- 系统异常记录日志并返回通用错误信息

## 测试策略

### 功能测试重点

1. **图片上传测试**
   - 测试各种图片格式
   - 测试文件大小限制
   - 测试上传失败场景

2. **CRUD操作测试**
   - 测试新增、编辑、删除功能
   - 测试表单验证
   - 测试搜索和分页

3. **业务逻辑测试**
   - 测试删除前的关联检查
   - 测试状态切换
   - 测试排序功能

## 性能优化

### 图片上传优化

- 前端压缩大图片
- 后端异步处理图片
- 使用CDN加速图片访问

### 列表查询优化

- 数据库索引优化
- 分页查询减少数据量
- 前端虚拟滚动(大数据量时)

### 缓存策略

- 静态数据(分类、品牌)使用Redis缓存
- 图片URL使用浏览器缓存
- API响应使用HTTP缓存头

## 安全考虑

### 文件上传安全

- 验证文件类型和大小
- 文件名使用UUID避免冲突
- 限制上传频率防止滥用

### API安全

- 所有接口需要认证
- 使用JWT Token验证身份
- 敏感操作需要权限验证

### 数据验证

- 前端表单验证
- 后端参数验证
- 数据库约束验证
