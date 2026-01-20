<template>
  <div class="statistics-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">数据统计</h2>
      <p class="page-description">查看系统各项数据统计和报表</p>
    </div>

    <!-- 日期范围选择和导出按钮 -->
    <el-card class="filter-card" style="margin-bottom: 20px;">
      <el-row :gutter="20" align="middle">
        <el-col :span="12">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD HH:mm:ss"
            @change="handleDateRangeChange"
            style="width: 100%;"
          />
        </el-col>
        <el-col :span="12" style="text-align: right;">
          <el-button type="primary" :icon="Download" @click="handleExport" :loading="exportLoading">
            导出Excel报表
          </el-button>
          <el-button :icon="Refresh" @click="handleRefresh">
            刷新数据
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 核心指标卡片 -->
    <div class="overview-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="metric-card">
            <div class="metric-content">
              <div class="metric-icon sales">
                <el-icon size="40"><Money /></el-icon>
              </div>
              <div class="metric-info">
                <h3>￥{{ salesData.totalRevenue.toLocaleString() }}</h3>
                <p>总销售额</p>
                <span class="trend up">+12.5%</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="metric-card">
            <div class="metric-content">
              <div class="metric-icon orders">
                <el-icon size="40"><List /></el-icon>
              </div>
              <div class="metric-info">
                <h3>{{ salesData.totalOrders.toLocaleString() }}</h3>
                <p>总订单数</p>
                <span class="trend up">+8.3%</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="metric-card">
            <div class="metric-content">
              <div class="metric-icon users">
                <el-icon size="40"><User /></el-icon>
              </div>
              <div class="metric-info">
                <h3>{{ salesData.totalUsers.toLocaleString() }}</h3>
                <p>注册用户</p>
                <span class="trend up">+15.7%</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="metric-card">
            <div class="metric-content">
              <div class="metric-icon products">
                <el-icon size="40"><Goods /></el-icon>
              </div>
              <div class="metric-info">
                <h3>{{ salesData.totalProducts.toLocaleString() }}</h3>
                <p>商品总数</p>
                <span class="trend up">+5.2%</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 图表区域 -->
    <div class="charts-container">
      <el-row :gutter="20">
        <!-- 销售趋势图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>销售趋势</span>
                <el-radio-group v-model="salesTrendPeriod" size="small">
                  <el-radio-button value="week">本周</el-radio-button>
                  <el-radio-button value="month">本月</el-radio-button>
                  <el-radio-button value="year">本年</el-radio-button>
                </el-radio-group>
              </div>
            </template>
            <v-chart :option="salesTrendOption" style="height: 350px;" />
          </el-card>
        </el-col>

        <!-- 订单状态分布 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>订单状态分布</span>
            </template>
            <v-chart :option="orderStatusOption" style="height: 350px;" />
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <!-- 商品销量排行 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>热销商品TOP10</span>
            </template>
            <v-chart :option="productRankOption" style="height: 350px;" />
          </el-card>
        </el-col>

        <!-- 用户增长趋势 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>用户增长趋势</span>
            </template>
            <v-chart :option="userGrowthOption" style="height: 350px;" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 地区销售分布 -->
      <el-row style="margin-top: 20px;">
        <el-col :span="24">
          <el-card class="chart-card">
            <template #header>
              <span>地区销售分布</span>
            </template>
            <v-chart :option="regionSalesOption" style="height: 400px;" />
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 数据表格 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>热销商品明细</span>
          </template>
          <el-table :data="hotProducts" stripe >
            <el-table-column prop="rank" label="排名" width="60" />
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column prop="sales" label="销量" width="80" />
            <el-table-column prop="revenue" label="销售额" width="100" >
              <template #default="scope">
                ￥{{ scope.row.revenue.toLocaleString() }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>用户活跃度</span>
          </template>
          <el-table :data="userActivity" stripe >
            <el-table-column prop="level" label="会员等级" />
            <el-table-column prop="count" label="用户数" />
            <el-table-column prop="percentage" label="占比" width="80" >
              <template #default="scope">
                {{ scope.row.percentage }}%
              </template>
            </el-table-column>
            <el-table-column prop="avgConsumption" label="平均消费" width="100" >
              <template #default="scope">
                ￥{{ scope.row.avgConsumption.toLocaleString() }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { LineChart, PieChart, BarChart, MapChart } from 'echarts/charts'
import { 
  TitleComponent, 
  TooltipComponent, 
  LegendComponent, 
  GridComponent,
  GeoComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { 
  getCoreMetrics,
  getSalesTrend,
  getOrderStatusDistribution,
  getProductRanking,
  getUserGrowthTrend,
  getRegionSalesDistribution,
  getHotProductsDetail,
  getUserActivityStats,
  exportStatistics
} from '@/api/statistics'
import { ElMessage } from 'element-plus'
import { Download, Refresh, Money, List, User, Goods } from '@element-plus/icons-vue'

// 注册ECharts组件
use([
  LineChart,
  PieChart,
  BarChart,
  MapChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  GeoComponent,
  CanvasRenderer
])

// 销售数据
const salesData = ref({
  totalRevenue: 1234567,
  totalOrders: 5678,
  totalUsers: 12345,
  totalProducts: 890
})

// 日期范围
const dateRange = ref([])

// 导出加载状态
const exportLoading = ref(false)

// 销售趋势周期
const salesTrendPeriod = ref('month')

// 销售趋势图配置
const salesTrendOption = ref({
  tooltip: {
    trigger: 'axis'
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
    data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
  },
  yAxis: [
    {
      type: 'value',
      name: '销售额(万元)',
      position: 'left'
    },
    {
      type: 'value',
      name: '订单数',
      position: 'right'
    }
  ],
  series: [
    {
      name: '销售额',
      type: 'line',
      smooth: true,
      data: [45, 52, 48, 61, 55, 67, 73, 78, 82, 89, 95, 108],
      itemStyle: {
        color: '#1890ff'
      }
    },
    {
      name: '订单数',
      type: 'line',
      smooth: true,
      yAxisIndex: 1,
      data: [320, 380, 350, 420, 380, 450, 480, 520, 560, 600, 650, 720],
      itemStyle: {
        color: '#52c41a'
      }
    }
  ]
})

// 订单状态分布
const orderStatusOption = ref({
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: '订单状态',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: '18',
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: [
        { value: 1048, name: '已完成' },
        { value: 735, name: '已发货' },
        { value: 580, name: '已支付' },
        { value: 484, name: '待支付' },
        { value: 300, name: '已取消' }
      ]
    }
  ]
})

// 商品销量排行
const productRankOption = ref({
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
    data: ['商品J', '商品I', '商品H', '商品G', '商品F', '商品E', '商品D', '商品C', '商品B', '商品A']
  },
  series: [
    {
      name: '销量',
      type: 'bar',
      data: [80, 95, 105, 120, 135, 150, 165, 180, 195, 210],
      itemStyle: {
        color: '#ff7875'
      }
    }
  ]
})

// 用户增长趋势
const userGrowthOption = ref({
  tooltip: {
    trigger: 'axis'
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: ['1月', '2月', '3月', '4月', '5月', '6月']
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '新增用户',
      type: 'bar',
      data: [320, 450, 380, 520, 460, 680],
      itemStyle: {
        color: '#73d13d'
      }
    }
  ]
})

// 地区销售分布
const regionSalesOption = ref({
  tooltip: {
    trigger: 'item'
  },
  legend: {
    data: ['销售额']
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: ['北京', '上海', '广州', '深圳', '杭州', '成都', '西安', '武汉', '南京', '重庆']
  },
  yAxis: {
    type: 'value',
    name: '销售额(万元)'
  },
  series: [
    {
      name: '销售额',
      type: 'bar',
      data: [180, 165, 145, 135, 120, 110, 95, 85, 75, 65],
      itemStyle: {
        color: '#40a9ff'
      }
    }
  ]
})

// 热销商品数据
const hotProducts = ref([
  { rank: 1, productName: '迪士尼联名充电宝', sales: 1250, revenue: 125000 },
  { rank: 2, productName: 'FILA童鞋', sales: 980, revenue: 219520 },
  { rank: 3, productName: '半高领衫', sales: 750, revenue: 216112 },
  { rank: 4, productName: '电吹风', sales: 560, revenue: 630000 },
  { rank: 5, productName: '护肤套装', sales: 450, revenue: 225000 }
])

// 用户活跃度数据
const userActivity = ref([
  { level: '钻石会员', count: 125, percentage: 5.2, avgConsumption: 5680 },
  { level: '金卡会员', count: 380, percentage: 15.8, avgConsumption: 2340 },
  { level: '银卡会员', count: 860, percentage: 35.7, avgConsumption: 1450 },
  { level: '普通会员', count: 1045, percentage: 43.3, avgConsumption: 680 }
])

// 监听销售趋势周期变化
watch(salesTrendPeriod, (newPeriod) => {
  // 根据选择的周期加载真实数据
  loadSalesTrendData(newPeriod)
})

// 更新销售趋势数据
const updateSalesTrend = (period) => {
  let xAxisData = []
  let salesData = []
  let orderData = []

  switch (period) {
    case 'week':
      xAxisData = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
      salesData = [12, 15, 18, 22, 20, 25, 28]
      orderData = [45, 55, 65, 78, 72, 88, 95]
      break
    case 'month':
      xAxisData = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      salesData = [45, 52, 48, 61, 55, 67, 73, 78, 82, 89, 95, 108]
      orderData = [320, 380, 350, 420, 380, 450, 480, 520, 560, 600, 650, 720]
      break
    case 'year':
      xAxisData = ['2019', '2020', '2021', '2022', '2023']
      salesData = [580, 620, 750, 890, 1080]
      orderData = [3200, 3800, 4500, 5200, 6800]
      break
  }

  salesTrendOption.value.xAxis.data = xAxisData
  salesTrendOption.value.series[0].data = salesData
  salesTrendOption.value.series[1].data = orderData
}

// 加载核心指标数据
const loadCoreMetrics = async () => {
  try {
    const response = await getCoreMetrics()
    if (response) {
      salesData.value = {
        totalRevenue: response.totalRevenue || 0,
        totalOrders: response.totalOrders || 0,
        totalUsers: response.totalUsers || 0,
        totalProducts: response.totalProducts || 0
      }
    }
  } catch (error) {
    console.error('加载核心指标数据失败:', error)
    ElMessage.error('加载核心指标数据失败')
  }
}

// 加载销售趋势数据
const loadSalesTrendData = async (period) => {
  try {
    const params = { period }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const response = await getSalesTrend(params)
    if (response) {
      salesTrendOption.value.xAxis.data = response.xAxisData || []
      salesTrendOption.value.series[0].data = response.salesData || []
      salesTrendOption.value.series[1].data = response.orderData || []
    }
  } catch (error) {
    console.error('加载销售趋势数据失败:', error)
    ElMessage.error('加载销售趋势数据失败')
  }
}

// 加载订单状态分布数据
const loadOrderStatusData = async () => {
  try {
    const response = await getOrderStatusDistribution()
    if (response && response.data) {
      orderStatusOption.value.series[0].data = response.data
    }
  } catch (error) {
    console.error('加载订单状态分布数据失败:', error)
    ElMessage.error('加载订单状态分布数据失败')
  }
}

// 加载商品排行数据
const loadProductRankingData = async () => {
  try {
    const response = await getProductRanking({ limit: 10 })
    if (response) {
      productRankOption.value.yAxis.data = response.productNames || []
      productRankOption.value.series[0].data = response.salesData || []
    }
  } catch (error) {
    console.error('加载商品排行数据失败:', error)
    ElMessage.error('加载商品排行数据失败')
  }
}

// 加载用户增长趋势数据
const loadUserGrowthData = async () => {
  try {
    const response = await getUserGrowthTrend({ period: 'month', limit: 6 })
    if (response) {
      userGrowthOption.value.xAxis.data = response.xAxisData || []
      userGrowthOption.value.series[0].data = response.userData || []
    }
  } catch (error) {
    console.error('加载用户增长趋势数据失败:', error)
    ElMessage.error('加载用户增长趋势数据失败')
  }
}

// 加载地区销售分布数据
const loadRegionSalesData = async () => {
  try {
    const response = await getRegionSalesDistribution()
    if (response) {
      regionSalesOption.value.xAxis.data = response.regionNames || []
      regionSalesOption.value.series[0].data = response.salesData || []
    }
  } catch (error) {
    console.error('加载地区销售分布数据失败:', error)
    ElMessage.error('加载地区销售分布数据失败')
  }
}

// 加载热销商品明细数据
const loadHotProductsData = async () => {
  try {
    const response = await getHotProductsDetail({ limit: 5 })
    if (response && response.records) {
      hotProducts.value = response.records
    }
  } catch (error) {
    console.error('加载热销商品明细数据失败:', error)
    ElMessage.error('加载热销商品明细数据失败')
  }
}

// 加载用户活跃度统计数据
const loadUserActivityData = async () => {
  try {
    const response = await getUserActivityStats()
    if (response && response.data) {
      userActivity.value = response.data
    }
  } catch (error) {
    console.error('加载用户活跃度统计数据失败:', error)
    ElMessage.error('加载用户活跃度统计数据失败')
  }
}

// 加载所有数据
const loadAllData = async () => {
  await Promise.all([
    loadCoreMetrics(),
    loadSalesTrendData(salesTrendPeriod.value),
    loadOrderStatusData(),
    loadProductRankingData(),
    loadUserGrowthData(),
    loadRegionSalesData(),
    loadHotProductsData(),
    loadUserActivityData()
  ])
}

// 处理日期范围变化
const handleDateRangeChange = () => {
  loadAllData()
}

// 处理刷新
const handleRefresh = () => {
  dateRange.value = []
  loadAllData()
}

// 处理导出
const handleExport = async () => {
  try {
    exportLoading.value = true
    
    const params = {}
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    const response = await exportStatistics(params)
    
    // 创建下载链接
    const blob = new Blob([response], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    
    // 生成文件名
    const timestamp = new Date().getTime()
    link.download = `statistics_${timestamp}.xlsx`
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  // 组件挂载时加载所有数据
  loadAllData()
})
</script>

<style scoped>
.statistics-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e4e7ed;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.overview-cards {
  margin-bottom: 24px;
}

.metric-card {
  border-radius: 8px;
  overflow: hidden;
}

.metric-content {
  display: flex;
  align-items: center;
  padding: 16px;
}

.metric-icon {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  color: white;
}

.metric-icon.sales {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.metric-icon.orders {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.metric-icon.users {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.metric-icon.products {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.metric-info {
  flex: 1;
}

.metric-info h3 {
  font-size: 32px;
  font-weight: bold;
  margin: 0 0 8px 0;
  color: #333;
}

.metric-info p {
  margin: 0 0 8px 0;
  color: #666;
  font-size: 16px;
}

.trend {
  font-size: 14px;
  font-weight: 500;
}

.trend.up {
  color: #52c41a;
}

.trend.down {
  color: #ff4d4f;
}

.charts-container {
  margin-bottom: 24px;
}

.chart-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
