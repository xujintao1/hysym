# Day 6-7: 积分管理模块 - 实施方案

## 📅 开发计划：2024-11-16 - 11-17

---

## 📊 功能架构

```
积分管理模块
├── 积分规则管理 (Rules.vue)
│   ├── 规则列表
│   ├── 新增/编辑规则
│   ├── 启用/禁用
│   └── 删除规则
├── 积分明细 (Records.vue)
│   ├── 明细列表
│   ├── 筛选查询
│   ├── 手动调整
│   └── 导出Excel
└── 积分统计 (Statistics.vue)
    ├── 统计卡片
    ├── 趋势图表
    ├── 来源分析
    └── TOP用户
```

---

## ✅ 已完成

### 1. API接口层设计 ✅

**文件**: `frontend/src/api/points.js`

#### API清单（18个）
```javascript
// 积分规则管理 (6个)
✅ getPointsRules()          // 规则列表
✅ getPointsRuleDetail()     // 规则详情
✅ createPointsRule()        // 创建规则
✅ updatePointsRule()        // 更新规则
✅ deletePointsRule()        // 删除规则
✅ togglePointsRuleStatus()  // 启用/禁用

// 积分明细 (4个)
✅ getPointsRecords()        // 明细列表
✅ getUserPointsRecords()    // 用户明细
✅ adjustPoints()            // 手动调整
✅ exportPointsRecords()     // 导出Excel

// 积分统计 (4个)
✅ getPointsStatistics()     // 统计数据
✅ getPointsTrend()          // 趋势图表
✅ getPointsSourceAnalysis() // 来源分析
✅ getPointsTopUsers()       // TOP用户

// 积分兑换 (2个)
✅ getPointsExchangeRecords() // 兑换记录
✅ exchangePoints()           // 积分兑换
```

**代码统计**: 172行

---

## 🔄 待开发

### 2. 积分规则管理页面

**文件**: `frontend/src/views/points/Rules.vue`

#### 功能设计

##### 2.1 规则列表表格
```vue
<el-table>
  列：
  - 规则名称
  - 规则类型（签到/消费/分享/评价/邀请）
  - 获得积分
  - 有效期（天数）
  - 状态（启用/禁用）
  - 创建时间
  - 操作（编辑/删除/启用禁用）
</el-table>
```

##### 2.2 规则类型
```javascript
规则类型枚举：
- SIGN_IN: 签到积分（每日签到）
- CONSUME: 消费积分（每消费1元=X积分）
- SHARE: 分享积分（分享商品）
- REVIEW: 评价积分（商品评价）
- INVITE: 邀请积分（邀请好友注册）
- BIRTHDAY: 生日积分（生日当天）
- REGISTER: 注册积分（新用户注册）
```

##### 2.3 规则编辑对话框
```vue
<el-dialog title="编辑积分规则">
  <el-form>
    <el-form-item label="规则名称">
      <el-input placeholder="如：每日签到" />
    </el-form-item>
    
    <el-form-item label="规则类型">
      <el-select>
        <el-option label="签到积分" value="SIGN_IN" />
        <el-option label="消费积分" value="CONSUME" />
        ...
      </el-select>
    </el-form-item>
    
    <el-form-item label="积分数量">
      <el-input-number :min="1" :max="10000" />
    </el-form-item>
    
    <el-form-item label="有效期">
      <el-input-number :min="0" /> 天
      <span class="tip">0表示永久有效</span>
    </el-form-item>
    
    <el-form-item label="规则说明">
      <el-input type="textarea" />
    </el-form-item>
    
    <el-form-item label="启用状态">
      <el-switch />
    </el-form-item>
  </el-form>
</el-dialog>
```

##### 2.4 特殊规则配置

**消费积分规则**：
```vue
<el-form-item label="消费比例">
  每消费 <el-input-number :min="1" /> 元
  获得 <el-input-number :min="1" /> 积分
</el-form-item>
```

**连续签到奖励**：
```vue
<el-form-item label="连续签到">
  连续签到 <el-input-number /> 天
  额外奖励 <el-input-number /> 积分
</el-form-item>
```

##### 2.5 代码结构
```javascript
// Rules.vue 结构
<template>
  - 搜索筛选区
  - 新增按钮
  - 规则列表表格
  - 分页组件
  - 规则编辑对话框
</template>

<script setup>
// 响应式数据
const tableData = ref([])
const ruleDialogVisible = ref(false)
const ruleForm = reactive({...})

// 方法
const loadRules = async () => {...}
const handleCreate = () => {...}
const handleEdit = (row) => {...}
const handleDelete = (row) => {...}
const handleToggleStatus = (row) => {...}
const handleSubmit = async () => {...}
</script>
```

**预估代码量**: 约450行

---

### 3. 积分明细页面

**文件**: `frontend/src/views/points/Records.vue`

#### 功能设计

##### 3.1 统计卡片
```vue
<el-row :gutter="20">
  <el-col :span="6">
    <el-card>
      <div>今日发放积分</div>
      <div class="number">+1,234</div>
    </el-card>
  </el-col>
  <el-col :span="6">
    <el-card>
      <div>今日消耗积分</div>
      <div class="number red">-567</div>
    </el-card>
  </el-col>
  <el-col :span="6">
    <el-card>
      <div>当前总积分</div>
      <div class="number">123,456</div>
    </el-card>
  </el-col>
  <el-col :span="6">
    <el-card>
      <div>积分用户数</div>
      <div class="number">8,234</div>
    </el-card>
  </el-col>
</el-row>
```

##### 3.2 筛选区域
```vue
<el-row :gutter="20">
  <el-col :span="5">
    <el-input placeholder="用户ID/手机号" />
  </el-col>
  <el-col :span="4">
    <el-select placeholder="积分类型">
      <el-option label="签到" value="SIGN_IN" />
      <el-option label="消费" value="CONSUME" />
      ...
    </el-select>
  </el-col>
  <el-col :span="4">
    <el-select placeholder="变动类型">
      <el-option label="增加" :value="1" />
      <el-option label="减少" :value="2" />
    </el-select>
  </el-col>
  <el-col :span="6">
    <el-date-picker type="daterange" />
  </el-col>
  <el-col :span="5">
    <el-button type="primary">搜索</el-button>
    <el-button>重置</el-button>
    <el-button type="success">导出</el-button>
  </el-col>
</el-row>
```

##### 3.3 明细列表
```vue
<el-table>
  列：
  - 用户ID
  - 用户昵称/手机号
  - 积分变动（+100 / -50）
  - 变动类型（签到/消费/兑换）
  - 变动原因
  - 当前余额
  - 操作时间
</el-table>
```

##### 3.4 手动调整对话框
```vue
<el-dialog title="手动调整积分">
  <el-form>
    <el-form-item label="用户ID">
      <el-input placeholder="输入用户ID" />
    </el-form-item>
    
    <el-form-item label="调整类型">
      <el-radio-group>
        <el-radio :value="1">增加积分</el-radio>
        <el-radio :value="2">减少积分</el-radio>
      </el-radio-group>
    </el-form-item>
    
    <el-form-item label="积分数量">
      <el-input-number :min="1" />
    </el-form-item>
    
    <el-form-item label="调整原因">
      <el-input type="textarea" />
    </el-form-item>
  </el-form>
</el-dialog>
```

##### 3.5 代码结构
```javascript
// Records.vue 结构
<template>
  - 统计卡片区
  - 搜索筛选区
  - 手动调整按钮
  - 明细列表表格
  - 分页组件
  - 调整对话框
</template>

<script setup>
// 数据
const records = ref([])
const statistics = ref({...})
const adjustDialogVisible = ref(false)

// 方法
const loadRecords = async () => {...}
const loadStatistics = async () => {...}
const handleAdjust = () => {...}
const handleExport = async () => {...}
</script>

<style scoped>
// 积分变动颜色
.points-add { color: #67C23A; }
.points-reduce { color: #F56C6C; }
</style>
```

**预估代码量**: 约520行

---

### 4. 积分统计页面

**文件**: `frontend/src/views/points/Statistics.vue`

#### 功能设计

##### 4.1 总览卡片
```vue
<el-row :gutter="20">
  <el-col :span="6">
    <el-card class="stat-card total">
      <div class="icon">📊</div>
      <div class="info">
        <div class="number">1,234,567</div>
        <div class="label">累计发放积分</div>
      </div>
    </el-card>
  </el-col>
  <!-- 类似的其他3个卡片 -->
</el-row>
```

##### 4.2 趋势图表（ECharts）
```vue
<el-card title="积分趋势">
  <div class="chart-header">
    <el-radio-group v-model="trendPeriod">
      <el-radio-button value="day">近7天</el-radio-button>
      <el-radio-button value="week">近4周</el-radio-button>
      <el-radio-button value="month">近6月</el-radio-button>
    </el-radio-group>
  </div>
  <div ref="trendChartRef" style="height: 400px"></div>
</el-card>
```

**图表配置**：
```javascript
const trendChartOption = {
  title: { text: '积分趋势' },
  tooltip: { trigger: 'axis' },
  legend: { data: ['发放积分', '消耗积分'] },
  xAxis: {
    type: 'category',
    data: ['周一', '周二', ...]
  },
  yAxis: { type: 'value' },
  series: [
    {
      name: '发放积分',
      type: 'line',
      data: [120, 200, 150, ...],
      itemStyle: { color: '#67C23A' }
    },
    {
      name: '消耗积分',
      type: 'line',
      data: [80, 120, 100, ...],
      itemStyle: { color: '#F56C6C' }
    }
  ]
}
```

##### 4.3 来源分析饼图
```vue
<el-card title="积分来源分析">
  <div ref="sourceChartRef" style="height: 350px"></div>
</el-card>
```

**饼图配置**：
```javascript
const sourceChartOption = {
  tooltip: { trigger: 'item' },
  legend: { bottom: '0%', left: 'center' },
  series: [
    {
      name: '积分来源',
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 1048, name: '签到积分' },
        { value: 735, name: '消费积分' },
        { value: 580, name: '分享积分' },
        { value: 484, name: '评价积分' },
        { value: 300, name: '邀请积分' }
      ]
    }
  ]
}
```

##### 4.5 TOP用户榜单
```vue
<el-card title="积分TOP10用户">
  <el-table :data="topUsers">
    <el-table-column label="排名" width="80">
      <template #default="{ $index }">
        <span class="rank">{{ $index + 1 }}</span>
      </template>
    </el-table-column>
    <el-table-column label="用户" prop="nickname" />
    <el-table-column label="积分" prop="points" align="right">
      <template #default="{ row }">
        <span class="points-num">{{ row.points }}</span>
      </template>
    </el-table-column>
  </el-table>
</el-card>
```

##### 4.6 代码结构
```javascript
// Statistics.vue 结构
<template>
  - 总览卡片区
  - 趋势图表
  - 来源分析饼图
  - TOP用户榜单
</template>

<script setup>
import * as echarts from 'echarts'

// 数据
const statistics = ref({...})
const trendPeriod = ref('week')
const trendChartRef = ref(null)
const sourceChartRef = ref(null)
let trendChart = null
let sourceChart = null

// 初始化图表
const initTrendChart = () => {
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption(trendChartOption)
}

const initSourceChart = () => {
  sourceChart = echarts.init(sourceChartRef.value)
  sourceChart.setOption(sourceChartOption)
}

// 加载数据
const loadStatistics = async () => {...}
const loadTrendData = async () => {...}
const loadSourceData = async () => {...}

// 生命周期
onMounted(() => {
  initTrendChart()
  initSourceChart()
  loadStatistics()
  loadTrendData()
  loadSourceData()
})

onUnmounted(() => {
  trendChart?.dispose()
  sourceChart?.dispose()
})
</script>

<style scoped>
.stat-card { ... }
.rank { ... }
.points-num { color: #409EFF; font-weight: 700; }
</style>
```

**预估代码量**: 约580行

---

## 📦 组件设计

### PointsRuleDialog组件

**文件**: `frontend/src/components/PointsRuleDialog.vue`

```vue
<template>
  <el-dialog v-model="visible" title="积分规则" width="600px">
    <el-form ref="formRef" :model="form" :rules="rules">
      <!-- 规则表单 -->
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>
```

**预估代码量**: 约200行

---

## 🗂️ 路由配置

```javascript
// router/index.js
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
      path: 'records',
      name: 'PointsRecords',
      component: () => import('@/views/points/Records.vue'),
      meta: { title: '积分明细' }
    },
    {
      path: 'statistics',
      name: 'PointsStatistics',
      component: () => import('@/views/points/Statistics.vue'),
      meta: { title: '积分统计' }
    }
  ]
}
```

---

## 📊 数据结构设计

### 积分规则 (PointsRule)
```typescript
interface PointsRule {
  id: number
  ruleName: string          // 规则名称
  ruleType: string          // 规则类型：SIGN_IN/CONSUME等
  points: number            // 积分数量
  validDays: number         // 有效期（天）0=永久
  description: string       // 规则说明
  status: number            // 状态：1-启用 0-禁用
  extra: object             // 扩展配置（如消费比例）
  createTime: string
  updateTime: string
}
```

### 积分明细 (PointsRecord)
```typescript
interface PointsRecord {
  id: number
  userId: number
  nickname: string
  phone: string
  points: number            // 积分变动（正负）
  type: string              // 变动类型
  reason: string            // 变动原因
  balance: number           // 当前余额
  createTime: string
}
```

---

## 🎨 UI设计规范

### 颜色方案
```css
/* 积分相关颜色 */
--points-add: #67C23A;      /* 增加 - 绿色 */
--points-reduce: #F56C6C;   /* 减少 - 红色 */
--points-primary: #409EFF;  /* 主色 - 蓝色 */
--points-warn: #E6A23C;     /* 警告 - 橙色 */
```

### 图标使用
```
📊 统计数据
💰 积分金额
📈 趋势上涨
📉 趋势下跌
🎁 积分奖励
⚙️ 规则设置
```

---

## ⚠️ 待后端实现

### 数据库表设计建议

**积分规则表 (points_rule)**:
```sql
CREATE TABLE points_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_type VARCHAR(50) NOT NULL COMMENT '规则类型',
    points INT NOT NULL COMMENT '积分数量',
    valid_days INT DEFAULT 0 COMMENT '有效期（天）',
    description TEXT COMMENT '规则说明',
    status TINYINT DEFAULT 1 COMMENT '状态',
    extra JSON COMMENT '扩展配置',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type (rule_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';
```

**积分明细表 (points_record)**:
```sql
CREATE TABLE points_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    points INT NOT NULL COMMENT '积分变动',
    type VARCHAR(50) NOT NULL COMMENT '变动类型',
    reason VARCHAR(200) COMMENT '变动原因',
    balance INT NOT NULL COMMENT '当前余额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分明细表';
```

---

## 📈 开发进度预估

| 模块 | 预估时间 | 代码量 |
|-----|---------|--------|
| API接口 | 30min | 172行 ✅ |
| 积分规则页面 | 2小时 | 450行 |
| 积分明细页面 | 2小时 | 520行 |
| 积分统计页面 | 2.5小时 | 580行 |
| 规则对话框组件 | 1小时 | 200行 |
| 路由配置 | 10min | - |
| **总计** | **8小时** | **1,922行** |

---

## 🎯 下一步行动

您希望我：
1. **立即开始实现** - 我将创建所有页面和组件
2. **逐步实现** - 先完成积分规则页面，您确认后再继续
3. **调整方案** - 如有需要修改的地方，请告诉我

请告诉我您的选择！🚀
