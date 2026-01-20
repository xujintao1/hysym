<template>
  <div class="admin-page-container">
    <!-- 欢迎横幅 -->
    <el-card class="welcome-card" shadow="never">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>欢迎回来，管理员 👋</h2>
          <p>今天是{{ currentDate }}，祝您工作愉快！</p>
        </div>
      </div>
    </el-card>

    <!-- 核心数据卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card sales">
          <div class="stat-icon">
            <el-icon :size="40"><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatNumber(stats.totalSales) }}</div>
            <div class="stat-label">今日销售额</div>
            <div class="stat-trend up">
              <el-icon><CaretTop /></el-icon>
              <span>{{ stats.salesGrowth }}%</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card orders">
          <div class="stat-icon">
            <el-icon :size="40"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(stats.totalOrders) }}</div>
            <div class="stat-label">今日订单</div>
            <div class="stat-trend up">
              <el-icon><CaretTop /></el-icon>
              <span>{{ stats.ordersGrowth }}%</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card users">
          <div class="stat-icon">
            <el-icon :size="40"><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(stats.totalUsers) }}</div>
            <div class="stat-label">总用户数</div>
            <div class="stat-trend up">
              <el-icon><CaretTop /></el-icon>
              <span>{{ stats.usersGrowth }}%</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card products">
          <div class="stat-icon">
            <el-icon :size="40"><Goods /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(stats.totalProducts) }}</div>
            <div class="stat-label">商品总数</div>
            <div class="stat-trend down">
              <el-icon><CaretBottom /></el-icon>
              <span>{{ stats.productsGrowth }}%</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <!-- 销售趋势 -->
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span class="card-title">销售趋势</span>
              <el-radio-group v-model="salesPeriod" size="small" @change="loadSalesData">
                <el-radio-button value="week">本周</el-radio-button>
                <el-radio-button value="month">本月</el-radio-button>
                <el-radio-button value="year">本年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <v-chart :option="salesChartOption" style="height: 350px;" autoresize />
        </el-card>
      </el-col>

      <!-- 订单状态 -->
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <span class="card-title">订单状态分布</span>
          </template>
          <v-chart :option="orderStatusOption" style="height: 350px;" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格区域 -->
    <el-row :gutter="20" class="tables-row">
      <!-- 热销商品 -->
      <el-col :xs="24" :lg="12">
        <el-card class="table-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span class="card-title">热销商品 TOP 5</span>
              <el-button text type="info" @click="$router.push('/product/list')">
                查看更多 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <el-table :data="hotProducts" style="width: 100%" >
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="name" label="商品名称" show-overflow-tooltip />
            <el-table-column prop="sales" label="销量" width="80" align="center" />
            <el-table-column prop="revenue" label="销售额" width="120" align="right" >
              <template #default="{ row }">
                <span class="revenue-text">¥{{ formatNumber(row.revenue) }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 最新订单 -->
      <el-col :xs="24" :lg="12">
        <el-card class="table-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span class="card-title">最新订单</span>
              <el-button text type="info" @click="$router.push('/order/list')">
                查看更多 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <el-table :data="recentOrders" style="width: 100%" >
            <el-table-column prop="orderNo" label="订单号" width="140" />
            <el-table-column prop="userName" label="用户" show-overflow-tooltip />
            <el-table-column prop="amount" label="金额" width="100" align="right" >
              <template #default="{ row }">
                ¥{{ formatNumber(row.amount) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80" align="center" >
              <template #default="{ row }">
                <el-tag :type="getOrderStatusType(row.status)" size="small">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { LineChart, PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import {
  Money,
  ShoppingCart,
  User,
  Goods,
  Plus,
  Document,
  CaretTop,
  CaretBottom,
  ArrowRight
} from '@element-plus/icons-vue'
import request from '@/utils/request'

// 注册 ECharts 组件
use([
  LineChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  CanvasRenderer
])

const router = useRouter()

// 当前日期
const currentDate = computed(() => {
  const date = new Date()
  const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
  return date.toLocaleDateString('zh-CN', options)
})

// 统计数据
const stats = ref({
  totalSales: 0,
  salesGrowth: 0,
  totalOrders: 0,
  ordersGrowth: 0,
  totalUsers: 0,
  usersGrowth: 0,
  totalProducts: 0,
  productsGrowth: 0
})

// 加载状态
const loading = ref(false)

// 销售周期
const salesPeriod = ref('month')

// 销售趋势图表配置
const salesChartOption = ref({
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'cross'
    }
  },
  legend: {
    data: ['销售额', '订单数']
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: []
  },
  yAxis: [
    {
      type: 'value',
      name: '销售额(元)',
      position: 'left',
      axisLabel: {
        formatter: '{value}'
      }
    },
    {
      type: 'value',
      name: '订单数',
      position: 'right',
      axisLabel: {
        formatter: '{value}'
      }
    }
  ],
  series: [
    {
      name: '销售额',
      type: 'line',
      smooth: true,
      data: [],
      itemStyle: {
        color: '#667eea'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ]
        }
      }
    },
    {
      name: '订单数',
      type: 'line',
      smooth: true,
      yAxisIndex: 1,
      data: [],
      itemStyle: {
        color: '#52c41a'
      }
    }
  ]
})

// 订单状态分布
const orderStatusOption = ref({
  tooltip: {
    trigger: 'item',
    formatter: '{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    left: 'left',
    top: 'center'
  },
  series: [
    {
      name: '订单状态',
      type: 'pie',
      radius: ['45%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      data: []
    }
  ]
})

// 热销商品
const hotProducts = ref([])

// 最新订单
const recentOrders = ref([])

// 格式化数字
const formatNumber = (num) => {
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 获取订单状态类型
const getOrderStatusType = (status) => {
  const typeMap = {
    '待支付': 'danger',
    '已支付': 'warning',
    '待发货': 'warning',
    '配送中': 'primary',
    '已完成': 'success',
    '已取消': 'info'
  }
  return typeMap[status] || 'info'
}

// 快速操作
const handleQuickAction = (type) => {
  if (type === 'product') {
    router.push('/product/list')
  } else if (type === 'order') {
    router.push('/order/list')
  }
}

// 加载仪表板数据
const loadDashboardData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/api/dashboard/full',
      method: 'get'
    })
    
    console.log('Dashboard API响应:', res)
    
    // 兼容两种返回格式: {code, data} 或直接返回data
    let data = null
    if (res && res.code === 200 && res.data) {
      data = res.data
    } else if (res && !res.code) {
      // request工具可能已经解包了data
      data = res
    }
    
    if (data) {
      console.log('Dashboard数据:', data)
      
      // 更新统计数据 - 使用Object.assign确保响应式更新
      Object.assign(stats.value, {
        totalSales: data.totalSales || 0,
        salesGrowth: data.salesGrowth || 0,
        totalOrders: data.totalOrders || 0,
        ordersGrowth: data.ordersGrowth || 0,
        totalUsers: data.totalUsers || 0,
        usersGrowth: data.usersGrowth || 0,
        totalProducts: data.totalProducts || 0,
        productsGrowth: data.productsGrowth || 0
      })
      
      console.log('更新后的stats:', stats.value)
      
      // 更新销售趋势图表 - 深拷贝确保响应式更新
      if (data.salesTrend) {
        const newOption = JSON.parse(JSON.stringify(salesChartOption.value))
        newOption.xAxis.data = data.salesTrend.dates || []
        newOption.series[0].data = data.salesTrend.sales || []
        newOption.series[1].data = data.salesTrend.orders || []
        salesChartOption.value = newOption
      }
      
      // 更新订单状态分布 - 深拷贝确保响应式更新
      if (data.orderStatus && data.orderStatus.length > 0) {
        const newStatusOption = JSON.parse(JSON.stringify(orderStatusOption.value))
        newStatusOption.series[0].data = data.orderStatus
        orderStatusOption.value = newStatusOption
      } else {
        const newStatusOption = JSON.parse(JSON.stringify(orderStatusOption.value))
        newStatusOption.series[0].data = []
        orderStatusOption.value = newStatusOption
      }
      
      // 强制更新热销商品和最新订单
      hotProducts.value = [...(data.hotProducts || [])]
      recentOrders.value = [...(data.recentOrders || [])]
    }
  } catch (error) {
    console.error('加载仪表板数据失败', error)
    ElMessage.error('加载数据失败，请刷新重试')
  } finally {
    loading.value = false
  }
}

// 加载销售数据（切换周期时调用）
const loadSalesData = () => {
  // 根据选择的周期重新加载数据
  console.log('切换销售周期', salesPeriod.value)
  loadDashboardData()
}

onMounted(() => {
  // 组件挂载时加载数据
  loadDashboardData()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

/* 欢迎卡片 */
.welcome-card {
  margin-bottom: 20px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

:deep(.welcome-card .el-card__body) {
  padding: 24px;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
}

.welcome-text h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.welcome-text p {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}

.welcome-actions {
  display: flex;
  gap: 12px;
}

.welcome-actions .el-button {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
}

.welcome-actions .el-button:hover {
  background: rgba(255, 255, 255, 0.3);
}

.welcome-actions .el-button--primary {
  background: #fff;
  color: #667eea;
  border: none;
}

.welcome-actions .el-button--primary:hover {
  background: #f0f0f0;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  margin-bottom: 20px;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-card.sales .stat-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card.orders .stat-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card.users .stat-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-card.products .stat-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  font-weight: 600;
}

.stat-trend.up {
  color: #52c41a;
}

.stat-trend.down {
  color: #ff4d4f;
}

/* 图表卡片 */
.charts-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

/* 表格卡片 */
.tables-row {
  margin-bottom: 20px;
}

.table-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.revenue-text {
  color: #52c41a;
  font-weight: 600;
}

/* 响应式 */
@media (max-width: 768px) {
  .welcome-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .welcome-actions {
    width: 100%;
  }

  .welcome-actions .el-button {
    flex: 1;
  }
}
</style>
