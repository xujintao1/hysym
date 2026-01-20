# 营销数据统计页面设计方案

## 1. 概览卡片设计

### 1.1 轮播图统计卡片
```javascript
{
  title: '轮播图',
  icon: 'Picture',
  color: '#667eea',
  metrics: [
    { label: '总数', value: bannerStats.total },
    { label: '启用', value: bannerStats.enabled },
    { label: '全局', value: bannerStats.global }
  ]
}
```

### 1.2 优惠券统计卡片
```javascript
{
  title: '优惠券',
  icon: 'Ticket',
  color: '#f093fb',
  metrics: [
    { label: '总数', value: couponStats.totalCount },
    { label: '已领取', value: couponStats.totalReceived },
    { label: '已使用', value: couponStats.totalUsed },
    { label: '使用率', value: `${(couponStats.totalUsed / couponStats.totalReceived * 100).toFixed(1)}%` }
  ]
}
```

### 1.3 喵街好价统计卡片
```javascript
{
  title: '喵街好价',
  icon: 'ShoppingCart',
  color: '#4facfe',
  metrics: [
    { label: '商品数', value: goodPriceStats.total },
    { label: '上架中', value: goodPriceStats.online },
    { label: '总销量', value: goodPriceStats.totalSold }
  ]
}
```

### 1.4 新人福利统计卡片
```javascript
{
  title: '新人福利',
  icon: 'Present',
  color: '#43e97b',
  metrics: [
    { label: '礼包数', value: newbieStats.total },
    { label: '进行中', value: newbieStats.active },
    { label: '已领取', value: newbieStats.received }
  ]
}
```

## 2. 图表设计

### 2.1 优惠券领取趋势图
- 类型: 折线图
- X轴: 日期 (近7天)
- Y轴: 领取数量
- 数据来源: 需要后端提供按日期聚合的领取数据

### 2.2 好价商品销量排行
- 类型: 横向柱状图
- 展示: TOP5商品名称和销量
- 数据来源: `/api/good-price/list` 按销量排序取前5

## 3. 数据列表设计

### 3.1 热门优惠券TOP5
| 排名 | 优惠券名称 | 类型 | 已领取 | 已使用 |
|------|-----------|------|--------|--------|
| 1    | xxx       | 现金 | 100    | 80     |

### 3.2 最新领取记录
| 时间 | 用户 | 类型 | 内容 |
|------|------|------|------|
| 10:30| 用户A| 优惠券| 满100减20 |

## 4. API设计

### 4.1 综合统计接口 (推荐)
```
GET /api/marketing/dashboard/stats

Response:
{
  banner: { total, enabled, global },
  coupon: { totalCount, enabledCount, totalReceived, totalUsed },
  goodPrice: { total, online, totalSold, totalStock },
  newbie: { total, active, received, used }
}
```

### 4.2 分别调用现有接口
- `/api/banner/list` - 计算统计
- `/api/coupon/stats` - 已有统计
- `/api/good-price/list` - 计算统计
- `/api/newbie-package/list` - 计算统计

## 5. 实现步骤

### 步骤1: 修改Dashboard.vue
1. 删除假数据
2. 添加API调用方法
3. 修改概览卡片为4个模块统计

### 步骤2: 简化图表区域
1. 保留优惠券趋势图（使用模拟数据或简化）
2. 添加好价销量排行
3. 移除不相关的渠道分析、用户参与度、转化漏斗

### 步骤3: 修改数据列表
1. 热门优惠券TOP5
2. 热销好价商品TOP5
3. 移除实时数据流（或改为最新领取记录）

## 6. 代码修改清单

### 前端文件
- `frontend/src/views/marketing/Dashboard.vue` - 重写

### 后端文件 (可选优化)
- 新增 `MarketingDashboardController.java` - 综合统计接口
- 或在各Controller中添加stats接口
