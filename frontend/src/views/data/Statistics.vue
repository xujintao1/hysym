<template>
  <div class="statistics-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>数据统计分析</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateChange"
        />
        <el-button type="primary" @click="refreshData">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><User /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总会员数</div>
              <div class="metric-value">{{ statistics.totalMembers.toLocaleString() }}</div>
              <div class="metric-trend">
                <span class="trend-up">
                  <el-icon><CaretTop /></el-icon>
                  {{ statistics.memberGrowth }}%
                </span>
                较上月
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><Money /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总交易额</div>
              <div class="metric-value">¥{{ statistics.totalAmount.toLocaleString() }}</div>
              <div class="metric-trend">
                <span class="trend-up">
                  <el-icon><CaretTop /></el-icon>
                  {{ statistics.amountGrowth }}%
                </span>
                较上月
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总订单数</div>
              <div class="metric-value">{{ statistics.totalOrders.toLocaleString() }}</div>
              <div class="metric-trend">
                <span class="trend-up">
                  <el-icon><CaretTop /></el-icon>
                  {{ statistics.orderGrowth }}%
                </span>
                较上月
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">商品总数</div>
              <div class="metric-value">{{ statistics.totalProducts.toLocaleString() }}</div>
              <div class="metric-trend">
                <span class="trend-up">
                  <el-icon><CaretTop /></el-icon>
                  {{ statistics.productGrowth }}%
                </span>
                较上月
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <!-- 交易趋势图 -->
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><TrendCharts /></el-icon>
                交易趋势分析
              </span>
              <el-radio-group v-model="trendPeriod" size="small" @change="loadTrendData">
                <el-radio-button label="day">日</el-radio-button>
                <el-radio-button label="week">周</el-radio-button>
                <el-radio-button label="month">月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChart" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 会员等级分布 -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><PieChart /></el-icon>
                会员等级分布
              </span>
            </div>
          </template>
          <div ref="levelChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <!-- 商品分类销售 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Histogram /></el-icon>
                商品分类销售TOP10
              </span>
            </div>
          </template>
          <div ref="categoryChart" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 支付方式占比 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Wallet /></el-icon>
                支付方式占比
              </span>
            </div>
          </template>
          <div ref="paymentChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格区域 -->
    <el-row :gutter="20" class="table-row">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Document /></el-icon>
                热销商品排行
              </span>
              <el-button type="primary" size="small" @click="exportData">
                <el-icon><Download /></el-icon>
                导出数据
              </el-button>
            </div>
          </template>
          
          <el-table :data="hotProducts" stripe >
            <el-table-column type="index" label="排名" width="80" align="center" />
            <el-table-column prop="name" label="商品名称" min-width="200" />
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column prop="sales" label="销量" width="120" align="right" >
              <template #default="{ row }">
                <span class="sales-num">{{ row.sales.toLocaleString() }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="销售额" width="150" align="right" >
              <template #default="{ row }">
                <span class="amount-value">¥{{ row.amount.toLocaleString() }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="growth" label="增长率" width="120" align="center" >
              <template #default="{ row }">
                <el-tag :type="row.growth > 0 ? 'success' : 'danger'" size="small">
                  {{ row.growth > 0 ? '+' : '' }}{{ row.growth }}%
                </el-tag>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="loadHotProducts"
            @size-change="loadHotProducts"
            class="pagination"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  User,
  Money,
  ShoppingCart,
  Goods,
  TrendCharts,
  PieChart,
  Histogram,
  Wallet,
  Document,
  Download,
  Refresh,
  CaretTop
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 数据
const dateRange = ref([])
const trendPeriod = ref('day')

const statistics = ref({
  totalMembers: 15847,
  memberGrowth: 12.5,
  totalAmount: 2845620,
  amountGrowth: 18.3,
  totalOrders: 8934,
  orderGrowth: 15.7,
  totalProducts: 1256,
  productGrowth: 8.2
})

const hotProducts = ref([
  { name: '星巴克咖啡券', category: '餐饮', sales: 2580, amount: 103200, growth: 25.5 },
  { name: 'iPhone 15 Pro', category: '数码', sales: 1892, amount: 1892000, growth: 18.2 },
  { name: '优衣库T恤', category: '服饰', sales: 3421, amount: 68420, growth: 32.1 },
  { name: '海底捞火锅券', category: '餐饮', sales: 1956, amount: 97800, growth: 15.8 },
  { name: 'AirPods Pro', category: '数码', sales: 1234, amount: 246800, growth: 21.3 },
  { name: '星巴克月饼礼盒', category: '食品', sales: 987, amount: 197400, growth: 45.6 },
  { name: 'Nike运动鞋', category: '运动', sales: 876, amount: 175200, growth: 12.4 },
  { name: '迪士尼门票', category: '娱乐', sales: 765, amount: 382500, growth: -5.2 },
  { name: '哈根达斯冰淇淋', category: '食品', sales: 654, amount: 65400, growth: 8.9 },
  { name: '屈臣氏护肤品', category: '美妆', sales: 543, amount: 108600, growth: 19.7 }
])

const pagination = ref({
  page: 1,
  size: 10,
  total: 100
})

// 图表实例
const trendChart = ref(null)
const levelChart = ref(null)
const categoryChart = ref(null)
const paymentChart = ref(null)

let trendChartInstance = null
let levelChartInstance = null
let categoryChartInstance = null
let paymentChartInstance = null

// 初始化交易趋势图
const initTrendChart = () => {
  if (!trendChart.value) return
  
  trendChartInstance = echarts.init(trendChart.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['交易额', '订单数']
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
      data: ['11-16', '11-17', '11-18', '11-19', '11-20', '11-21', '11-22']
    },
    yAxis: [
      {
        type: 'value',
        name: '交易额',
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
        name: '交易额',
        type: 'line',
        smooth: true,
        data: [45000, 52000, 61000, 58000, 67000, 72000, 78000],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.5)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.1)' }
          ])
        },
        itemStyle: {
          color: '#667eea'
        }
      },
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: [320, 380, 420, 410, 480, 510, 560],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 87, 108, 0.5)' },
            { offset: 1, color: 'rgba(245, 87, 108, 0.1)' }
          ])
        },
        itemStyle: {
          color: '#f5576c'
        }
      }
    ]
  }
  
  trendChartInstance.setOption(option)
}

// 初始化会员等级分布图
const initLevelChart = () => {
  if (!levelChart.value) return
  
  levelChartInstance = echarts.init(levelChart.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        name: '会员等级',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 5847, name: '普通会员', itemStyle: { color: '#91cc75' } },
          { value: 4520, name: '银卡会员', itemStyle: { color: '#5470c6' } },
          { value: 3280, name: '金卡会员', itemStyle: { color: '#fac858' } },
          { value: 2200, name: '铂金会员', itemStyle: { color: '#ee6666' } }
        ]
      }
    ]
  }
  
  levelChartInstance.setOption(option)
}

// 初始化商品分类销售图
const initCategoryChart = () => {
  if (!categoryChart.value) return
  
  categoryChartInstance = echarts.init(categoryChart.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: ['美妆', '娱乐', '运动', '食品', '数码', '服饰', '餐饮']
    },
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: [58600, 90200, 105400, 142800, 186500, 228400, 312600],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ])
        },
        barWidth: '60%'
      }
    ]
  }
  
  categoryChartInstance.setOption(option)
}

// 初始化支付方式占比图
const initPaymentChart = () => {
  if (!paymentChart.value) return
  
  paymentChartInstance = echarts.init(paymentChart.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 10,
      left: 'center'
    },
    series: [
      {
        name: '支付方式',
        type: 'pie',
        radius: '65%',
        center: ['50%', '45%'],
        data: [
          { value: 4520, name: '微信支付', itemStyle: { color: '#07c160' } },
          { value: 2850, name: '支付宝', itemStyle: { color: '#1677ff' } },
          { value: 1240, name: '会员卡余额', itemStyle: { color: '#667eea' } },
          { value: 324, name: '银行卡', itemStyle: { color: '#f5576c' } }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  
  paymentChartInstance.setOption(option)
}

// 方法
const handleDateChange = (dates) => {
  console.log('日期范围:', dates)
  refreshData()
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
  // TODO: 调用API刷新数据
}

const loadTrendData = () => {
  // TODO: 根据周期加载趋势数据
  console.log('加载趋势数据:', trendPeriod.value)
}

const loadHotProducts = () => {
  // TODO: 加载热销商品数据
  console.log('加载热销商品')
}

const exportData = () => {
  if (hotProducts.value.length === 0) {
    ElMessage.warning('没有数据可导出')
    return
  }
  
  try {
    ElMessage.info('正在导出数据...')
    
    // 构建CSV内容
    const headers = ['排名', '商品名称', '分类', '销量', '销售额', '增长率']
    const rows = hotProducts.value.map((row, index) => [
      index + 1,
      row.name,
      row.category,
      row.sales,
      row.amount,
      `${row.growth > 0 ? '+' : ''}${row.growth}%`
    ])
    
    // 生成CSV
    const csvContent = [
      headers.join(','),
      ...rows.map(row => row.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(','))
    ].join('\n')
    
    // 添加BOM以支持中文
    const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `热销商品排行_${new Date().toISOString().slice(0, 10)}.csv`
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请重试')
  }
}

// 生命周期
onMounted(() => {
  nextTick(() => {
    initTrendChart()
    initLevelChart()
    initCategoryChart()
    initPaymentChart()
    
    // 监听窗口大小变化
    window.addEventListener('resize', () => {
      trendChartInstance?.resize()
      levelChartInstance?.resize()
      categoryChartInstance?.resize()
      paymentChartInstance?.resize()
    })
  })
})
</script>

<style scoped>
.statistics-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #2c3e50;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 12px;
}

/* 指标卡片 */
.metrics-row {
  margin-bottom: 20px;
}

.metric-card {
  border-radius: 12px;
  transition: all 0.3s;
  border: none;
}

.metric-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.metric-content {
  display: flex;
  gap: 16px;
}

.metric-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.metric-icon .el-icon {
  font-size: 32px;
  color: white;
}

.metric-info {
  flex: 1;
}

.metric-label {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 8px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 8px;
}

.metric-trend {
  font-size: 13px;
  color: #6c757d;
}

.trend-up {
  color: #67c23a;
  font-weight: 500;
  margin-right: 4px;
}

/* 图表区域 */
.charts-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
  border: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

.card-title .el-icon {
  font-size: 18px;
  color: #667eea;
}

.chart-container {
  width: 100%;
  height: 350px;
}

/* 表格区域 */
.table-row {
  margin-bottom: 20px;
}

.sales-num {
  color: #667eea;
  font-weight: 500;
}

.amount-value {
  color: #f5576c;
  font-weight: 600;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 响应式 */
@media (max-width: 1400px) {
  .metric-value {
    font-size: 24px;
  }
  
  .chart-container {
    height: 300px;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 16px;
  }
  
  .header-actions {
    width: 100%;
    flex-direction: column;
  }
  
  .metric-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
}
</style>
