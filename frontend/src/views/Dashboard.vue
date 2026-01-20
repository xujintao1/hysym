<template>
  <div class="dashboard">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">数据概览</h2>
      <p class="page-description">查看系统整体运营数据和统计图表</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon members">
            <el-icon size="32"><User /></el-icon>
          </div>
          <div class="stat-info">
            <h3>{{ statistics.totalMembers || 0 }}</h3>
            <p>会员总数</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon products">
            <el-icon size="32"><Goods /></el-icon>
          </div>
          <div class="stat-info">
            <h3>{{ statistics.totalProducts || 0 }}</h3>
            <p>商品总数</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon orders">
            <el-icon size="32"><List /></el-icon>
          </div>
          <div class="stat-info">
            <h3>{{ statistics.totalOrders || 0 }}</h3>
            <p>订单总数</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon revenue">
            <el-icon size="32"><Money /></el-icon>
          </div>
          <div class="stat-info">
            <h3>￥{{ statistics.totalRevenue || 0 }}</h3>
            <p>总销售额</p>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <div class="chart-grid">
      <el-card class="chart-card">
        <template #header>
          <span>订单趋势</span>
        </template>
        <div class="chart-container">
          <v-chart :option="orderTrendOption" style="height: 300px;" />
        </div>
      </el-card>

      <el-card class="chart-card">
        <template #header>
          <span>销售统计</span>
        </template>
        <div class="chart-container">
          <v-chart :option="salesOption" style="height: 300px;" />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { LineChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

// 注册ECharts组件
use([
  LineChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  CanvasRenderer
])

// 统计数据
const statistics = ref({
  totalMembers: 0,
  totalProducts: 0,
  totalOrders: 0,
  totalRevenue: 0
})

// 订单趋势图配置
const orderTrendOption = ref({
  tooltip: {
    trigger: 'axis'
  },
  xAxis: {
    type: 'category',
    data: ['1月', '2月', '3月', '4月', '5月', '6月']
  },
  yAxis: {
    type: 'value'
  },
  series: [{
    name: '订单数量',
    data: [120, 200, 150, 80, 70, 110],
    type: 'line',
    smooth: true,
    itemStyle: {
      color: '#ff4757'
    }
  }]
})

// 销售统计饼图配置
const salesOption = ref({
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [{
    name: '销售统计',
    type: 'pie',
    radius: '50%',
    data: [
      { value: 1048, name: '服装' },
      { value: 735, name: '数码' },
      { value: 580, name: '美妆' },
      { value: 484, name: '家居' }
    ],
    emphasis: {
      itemStyle: {
        shadowBlur: 10,
        shadowOffsetX: 0,
        shadowColor: 'rgba(0, 0, 0, 0.5)'
      }
    }
  }]
})

// 加载数据
const loadStatistics = async () => {
  try {
    const res = await request({
      url: '/api/dashboard/statistics',
      method: 'get'
    })
    
    if (res) {
      statistics.value = {
        totalMembers: res.totalMembers || 0,
        totalProducts: res.totalProducts || 0,
        totalOrders: res.totalOrders || 0,
        totalRevenue: res.totalRevenue || 0
      }
      
      // 更新订单趋势
      if (res.orderTrend && res.orderTrend.length > 0) {
        orderTrendOption.value.xAxis.data = res.orderTrend.map(item => item.month)
        orderTrendOption.value.series[0].data = res.orderTrend.map(item => item.count)
      }
      
      // 更新销售统计饼图
      if (res.salesByCategory && res.salesByCategory.length > 0) {
        salesOption.value.series[0].data = res.salesByCategory
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.dashboard {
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  color: white;
}

.stat-icon.members {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.products {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.orders {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.revenue {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info h3 {
  font-size: 24px;
  font-weight: bold;
  margin: 0 0 4px 0;
  color: #333;
}

.stat-info p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.chart-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-card {
  border-radius: 8px;
}

.chart-container {
  width: 100%;
}

@media (max-width: 768px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
