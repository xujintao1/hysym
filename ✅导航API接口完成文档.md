# ✅ 导航API接口完成文档

## 📦 已完成的内容

### 1️⃣ 后端API接口

**文件位置**: `backend/src/main/java/com/mallmember/controller/NavigationItemController.java`

**API列表**：

| 方法 | 路径 | 功能 | 说明 |
|------|------|------|------|
| GET | `/api/navigation/items` | 获取导航列表（分页） | 支持按名称、类型、状态筛选 |
| GET | `/api/navigation/items/active` | 获取启用的导航项 | 不分页，最多15个，用于小程序 |
| GET | `/api/navigation/items/{id}` | 获取导航详情 | 根据ID查询单个导航 |
| POST | `/api/navigation/items` | 新增导航项 | 自动检查上限（15个） |
| PUT | `/api/navigation/items/{id}` | 更新导航项 | 更新指定ID的导航 |
| DELETE | `/api/navigation/items/{id}` | 删除导航项 | 删除指定ID的导航 |
| PUT | `/api/navigation/items/sort` | 批量更新排序 | 拖拽排序后保存 |
| PUT | `/api/navigation/items/{id}/status` | 切换状态 | 启用/禁用导航项 |
| GET | `/api/navigation/items/statistics` | 获取统计信息 | 总数、启用数、剩余配额 |

### 2️⃣ 前端API调用

**文件位置**: `frontend/src/api/navigationItem.js`

**方法列表**：

```javascript
// 导入
import {
  getNavigationItems,          // 获取导航列表（分页）
  getActiveNavigationItems,    // 获取启用的导航项
  getNavigationItem,           // 获取导航详情
  createNavigationItem,        // 新增导航项
  updateNavigationItem,        // 更新导航项
  deleteNavigationItem,        // 删除导航项
  batchUpdateSort,             // 批量更新排序
  toggleNavigationItemStatus,  // 切换状态
  getNavigationStatistics      // 获取统计信息
} from '@/api/navigationItem'

// 使用示例
const loadData = async () => {
  const result = await getNavigationItems({
    current: 1,
    size: 20,
    name: '美妆',  // 可选
    type: 'category',  // 可选
    status: 1  // 可选
  })
  console.log(result)
}
```

### 3️⃣ 默认数据SQL

**文件位置**: `导入15个默认导航数据.sql`

**包含15个默认导航项**：

#### 会员服务类（1-5）
1. **惠员** - 会员中心页面
2. **每日红包** - 红包领取页面（角标：新）
3. **抽奖** - 抽奖活动页面
4. **洗衣** - 洗衣服务页面
5. **停车缴费** - 停车缴费页面

#### 营销活动类（6-10）
6. **领券** - 优惠券列表页面
7. **拼团** - 拼团活动列表
8. **天天双十一** - 限时抢购页面（角标：HOT）
9. **喵街好价** - 特价商品列表
10. **品类日** - 品类活动页面

#### 商品分类馆（11-15）
11. **美妆馆** - 跳转到美妆护肤分类（ID: 61）
12. **运动馆** - 跳转到运动户外分类（ID: 84）
13. **女装馆** - 跳转到女装分类（ID: 65）
14. **童装馆** - 跳转到童装分类（ID: 67）
15. **家居馆** - 跳转到家居生活分类（ID: 63）

## 🚀 使用步骤

### 步骤1：导入默认数据

在PowerShell或CMD中执行：

```bash
cd d:\商贸城会员系统
.\导入15个默认导航数据.bat
```

**预期输出**：
```
========== 导入结果 ==========
+----+---------------+----------+--------+-------+------------+--------+
| id | name          | type     | target | badge | sort_order | status |
+----+---------------+----------+--------+-------+------------+--------+
|  1 | 惠员          | page     | /...   | NULL  |          1 |      1 |
|  2 | 每日红包      | page     | /...   | 新    |          2 |      1 |
...

========== 统计信息 ==========
+-------------+--------------+----------------+
| total_count | active_count | inactive_count |
+-------------+--------------+----------------+
|          15 |           15 |              0 |
+-------------+--------------+----------------+
```

### 步骤2：重启后端服务

```bash
docker restart mall-member-backend
```

或者在IDE中重新运行后端项目。

### 步骤3：测试API

#### 方法1：使用浏览器访问

```
http://localhost:8080/api/navigation/items/active
```

#### 方法2：使用Postman测试

```
GET http://localhost:8080/api/navigation/items
```

#### 方法3：在前端页面测试

访问后台管理系统：
```
http://localhost:80/#/marketing/navigation
```

### 步骤4：更新前端页面（如果需要）

如果现有的`Navigation.vue`页面需要更新，修改API调用：

```vue
<script setup>
import { ref, onMounted } from 'vue'
import {
  getNavigationItems,
  createNavigationItem,
  updateNavigationItem,
  deleteNavigationItem,
  toggleNavigationItemStatus,
  batchUpdateSort
} from '@/api/navigationItem'

const tableData = ref([])
const loading = ref(false)

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const result = await getNavigationItems({
      current: 1,
      size: 20
    })
    tableData.value = result.records || []
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>
```

## 📊 数据结构说明

### NavigationItem 实体字段

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | Long | 主键ID | 1 |
| name | String | 导航名称 | "惠员" |
| icon | String | 图标URL | "/uploads/icons/member.svg" |
| type | String | 导航类型 | "page", "category", "external", "activity" |
| target | String | 跳转目标 | "/pages/member/index" |
| badge | String | 角标文字 | "新", "HOT" |
| sortOrder | Integer | 排序值 | 1-15 |
| status | Integer | 状态 | 1=启用, 0=禁用 |
| createdAt | LocalDateTime | 创建时间 | 2024-11-17 16:00:00 |
| updatedAt | LocalDateTime | 更新时间 | 2024-11-17 16:00:00 |

### 导航类型说明

| type值 | 说明 | target示例 |
|--------|------|-----------|
| page | 小程序页面 | /pages/member/index |
| category | 商品分类 | 61（分类ID） |
| external | 外部链接 | https://example.com |
| activity | 营销活动 | 1（活动ID） |

## 🔌 API接口详细说明

### 1. 获取导航列表（分页）

**请求**：
```http
GET /api/navigation/items?current=1&size=20&name=美妆&type=category&status=1
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 11,
        "name": "美妆馆",
        "icon": "/uploads/icons/beauty.svg",
        "type": "category",
        "target": "61",
        "badge": null,
        "sortOrder": 11,
        "status": 1,
        "createdAt": "2024-11-17T16:00:00",
        "updatedAt": "2024-11-17T16:00:00"
      }
    ],
    "total": 1,
    "current": 1,
    "size": 20
  }
}
```

### 2. 获取启用的导航项（用于小程序）

**请求**：
```http
GET /api/navigation/items/active
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "惠员",
      "icon": "/uploads/icons/member.svg",
      "type": "page",
      "target": "/pages/member/index",
      "badge": null,
      "sortOrder": 1,
      "status": 1
    },
    // ... 其他14个导航项
  ]
}
```

### 3. 新增导航项

**请求**：
```http
POST /api/navigation/items
Content-Type: application/json

{
  "name": "积分商城",
  "icon": "/uploads/icons/points-mall.svg",
  "type": "page",
  "target": "/pages/points/mall",
  "badge": "新",
  "sortOrder": 16,
  "status": 1
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 16,
    "name": "积分商城",
    "icon": "/uploads/icons/points-mall.svg",
    "type": "page",
    "target": "/pages/points/mall",
    "badge": "新",
    "sortOrder": 16,
    "status": 1,
    "createdAt": "2024-11-17T16:30:00",
    "updatedAt": "2024-11-17T16:30:00"
  }
}
```

**如果超过15个限制**：
```json
{
  "code": 500,
  "message": "导航项已达上限（15个）",
  "data": null
}
```

### 4. 批量更新排序

**请求**：
```http
PUT /api/navigation/items/sort
Content-Type: application/json

[
  { "id": 1, "sortOrder": 2 },
  { "id": 2, "sortOrder": 1 },
  { "id": 3, "sortOrder": 3 }
]
```

**响应**：
```json
{
  "code": 200,
  "message": "排序更新成功",
  "data": null
}
```

### 5. 获取统计信息

**请求**：
```http
GET /api/navigation/items/statistics
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 15,
    "active": 15,
    "inactive": 0,
    "maxAllowed": 15,
    "remaining": 0
  }
}
```

## 🎨 图标管理

### 图标规范

- **格式**: SVG优先，PNG次之
- **尺寸**: 60x60px 或 120x120px（2倍图）
- **颜色**: 支持单色或渐变
- **命名**: 英文小写，连字符分隔（如`member.svg`）

### 图标上传路径

```
backend/uploads/icons/
├── member.svg         # 惠员
├── daily.svg          # 每日红包
├── lottery.svg        # 抽奖
├── laundry.svg        # 洗衣
├── parking.svg        # 停车缴费
├── coupon.svg         # 领券
├── group.svg          # 拼团
├── sale.svg           # 天天双十一
├── price.svg          # 喵街好价
├── category-day.svg   # 品类日
├── beauty.svg         # 美妆馆
├── sports.svg         # 运动馆
├── women.svg          # 女装馆
├── kids.svg           # 童装馆
└── home.svg           # 家居馆
```

### 图标上传方式

#### 方法1：后台管理系统上传

在`营销管理 → 小程序导航`页面：
1. 点击"编辑"某个导航项
2. 在"导航图标"字段上传图片
3. 系统自动保存到`/uploads/icons/`目录

#### 方法2：直接复制文件

```bash
# 将图标文件复制到Docker容器
docker cp member.svg mall-member-backend:/app/uploads/icons/

# 或者复制到宿主机挂载目录
cp member.svg d:/商贸城会员系统/backend/uploads/icons/
```

## 🔄 小程序对接

### 小程序API调用示例

```javascript
// pages/index/index.js
Page({
  data: {
    navItems: []
  },
  
  onLoad() {
    this.loadNavigationItems()
  },
  
  // 从后台加载导航配置
  async loadNavigationItems() {
    try {
      const res = await wx.request({
        url: 'http://yourapi.com/api/navigation/items/active',
        method: 'GET'
      })
      
      if (res.data.code === 200) {
        this.setData({
          navItems: res.data.data || []
        })
      }
    } catch (error) {
      console.error('加载导航失败:', error)
      // 使用本地默认数据作为降级
      this.setData({
        navItems: this.getDefaultNavItems()
      })
    }
  },
  
  // 本地默认数据（降级方案）
  getDefaultNavItems() {
    return [
      { id: 1, name: '惠员', icon: '../../images/member.svg', type: 'page', target: '/pages/member/index' },
      { id: 2, name: '每日红包', icon: '../../images/daily.svg', type: 'page', target: '/pages/red-packet/index', badge: '新' },
      // ... 其他13个
    ]
  },
  
  // 导航点击事件
  onNavTap(e) {
    const item = e.currentTarget.dataset.item
    
    switch (item.type) {
      case 'page':
        wx.navigateTo({ url: item.target })
        break
      case 'category':
        wx.navigateTo({ url: `/pages/product/list?categoryId=${item.target}` })
        break
      case 'external':
        wx.navigateTo({ url: `/pages/webview/index?url=${encodeURIComponent(item.target)}` })
        break
      case 'activity':
        wx.navigateTo({ url: `/pages/activity/detail?id=${item.target}` })
        break
    }
  }
})
```

### 小程序WXML模板

```html
<!-- pages/index/index.wxml -->
<view class="nav-section">
  <view class="nav-grid">
    <view 
      class="nav-item" 
      wx:for="{{navItems}}" 
      wx:key="id" 
      bindtap="onNavTap" 
      data-item="{{item}}">
      <image class="nav-icon" src="{{item.icon}}" mode="aspectFit"></image>
      <text class="nav-text">{{item.name}}</text>
      <view class="nav-badge" wx:if="{{item.badge}}">{{item.badge}}</view>
    </view>
  </view>
</view>
```

## 📝 总结

### ✅ 已完成

- [x] NavigationItemController API接口（9个接口）
- [x] 前端API调用方法（navigationItem.js）
- [x] 15个默认导航数据SQL
- [x] 数据导入批处理脚本
- [x] 完整使用文档

### 🎯 下一步

1. **执行数据导入**：运行`.\导入15个默认导航数据.bat`
2. **重启后端服务**：`docker restart mall-member-backend`
3. **测试API接口**：访问`http://localhost:8080/api/navigation/items/active`
4. **上传图标文件**：准备15个导航图标并上传
5. **前端页面对接**：更新`Navigation.vue`使用新API
6. **小程序对接**：修改小程序代码从API获取配置

### 📞 API基础URL

- **开发环境**: `http://localhost:8080`
- **生产环境**: `https://yourapi.com`

---

**创建时间**: 2024-11-17  
**作者**: Cascade AI  
**状态**: ✅ 完成
