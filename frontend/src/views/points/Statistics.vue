<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>积分统计</h2>
      <p class="header-desc">查看积分发放、消耗和用户活跃度统计</p>
    </div>

    <!-- 总览卡片 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :span="6">
        <el-card class="overview-card">
          <div class="overview-content">
            <div class="overview-icon">📊</div>
            <div class="overview-info">
              <div class="overview-number">{{ statistics.totalIssued }}</div>
              <div class="overview-label">累计发放</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="overview-card">
          <div class="overview-content">
            <div class="overview-icon">💸</div>
            <div class="overview-info">
              <div class="overview-number">{{ statistics.totalConsumed }}</div>
              <div class="overview-label">累计消耗</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="overview-card">
          <div class="overview-content">
            <div class="overview-icon">💰</div>
            <div class="overview-info">
              <div class="overview-number">{{ statistics.currentBalance }}</div>
              <div class="overview-label">当前余额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="overview-card">
          <div class="overview-content">
            <div class="overview-icon">👥</div>
            <div class="overview-info">
              <div class="overview-number">{{ statistics.activeUsers }}</div>
              <div class="overview-label">活跃用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势图表 -->
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>积分趋势</span>
          <el-radio-group v-model="trendPeriod" size="small" @change="loadTrendData">
            <el-radio-button value="day">日</el-radio-button>
            <el-radio-button value="week">周</el-radio-button>
            <el-radio-button value="month">月</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <div ref="trendChartRef" style="height: 400px"></div>
    </el-card>

    <!-- 来源分析和TOP用户 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>积分来源分析</span>
          </template>
          <div ref="sourceChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>积分TOP10用户</span>
          </template>
          <el-table :data="topUsers" style="width: 100%" max-height="350" >
            <el-table-column label="排名" width="80" align="center" >
              <template #default="{ $index }">
                <span class="rank" :class="`rank-${$index + 1}`">
                  {{ $index + 1 }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="nickname" label="用户" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column label="积分" align="right" >
              <template #default="{ row }">
                <span class="points-value">{{ row.points }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  getPointsStatistics,
  getPointsTrend,
  getPointsSourceAnalysis,
  getPointsTopUsers
} from '@/api/points'

// 响应式数据
const trendChartRef = ref(null)
const sourceChartRef = ref(null)
const trendPeriod = ref('week')
const topUsers = ref([])

const statistics = ref({
  totalIssued: 0,
  totalConsumed: 0,
  currentBalance: 0,
  activeUsers: 0
})

let trendChart = null
let sourceChart = null

// 加载统计数据
const loadStatistics = async () => {
  try {
    const response = await getPointsStatistics()
    // request拦截器已经返回了data
    if (response) {
      statistics.value = response
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 初始化趋势图
const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['发放积分', '消耗积分'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: []
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '发放积分',
        type: 'line',
        smooth: true,
        data: [],
        itemStyle: {
          color: '#67C23A'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ])
        }
      },
      {
        name: '消耗积分',
        type: 'line',
        smooth: true,
        data: [],
        itemStyle: {
          color: '#F56C6C'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
          ])
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 加载趋势数据
const loadTrendData = async () => {
  try {
    const response = await getPointsTrend({ period: trendPeriod.value })
    // request拦截器已经返回了data
    if (response && Array.isArray(response) && trendChart) {
      const dates = response.map(item => item.date)
      const issued = response.map(item => item.issued)
      const consumed = response.map(item => item.consumed)
      
      trendChart.setOption({
        xAxis: { data: dates },
        series: [
          { data: issued },
          { data: consumed }
        ]
      })
    }
  } catch (error) {
    console.error('加载趋势数据失败:', error)
  }
}

// 初始化来源饼图
const initSourceChart = () => {
  if (!sourceChartRef.value) return
  
  sourceChart = echarts.init(sourceChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 0,
      left: 'center'
    },
    series: [
      {
        name: '积分来源',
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
        data: []
      }
    ]
  }
  
  sourceChart.setOption(option)
}

// 加载来源数据
const loadSourceData = async () => {
  try {
    const response = await getPointsSourceAnalysis()
    // request拦截器已经返回了data
    if (response && Array.isArray(response) && sourceChart) {
      sourceChart.setOption({
        series: [{
          data: response.map(item => ({
            value: item.value,
            name: item.name
          }))
        }]
      })
    }
  } catch (error) {
    console.error('加载来源数据失败:', error)
  }
}

// 加载TOP用户
const loadTopUsers = async () => {
  try {
    const response = await getPointsTopUsers({ limit: 10 })
    // request拦截器已经返回了data
    if (response && Array.isArray(response)) {
      topUsers.value = response
    }
  } catch (error) {
    console.error('加载TOP用户失败:', error)
  }
}

onMounted(() => {
  loadStatistics()
  initTrendChart()
  initSourceChart()
  loadTrendData()
  loadSourceData()
  loadTopUsers()
  
  // 响应式调整
  window.addEventListener('resize', () => {
    trendChart?.resize()
    sourceChart?.resize()
  })
})

onUnmounted(() => {
  trendChart?.dispose()
  sourceChart?.dispose()
  window.removeEventListener('resize', () => {})
})
</script>

<style scoped>
.points-statistics-page {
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

/* 总览卡片 */
.overview-row {
  margin-bottom: 20px;
}

.overview-card {
  border-radius: 12px;
  border: none;
  overflow: hidden;
}

.overview-content {
  display: flex;
  align-items: center;
  padding: 20px;
}

.overview-icon {
  font-size: 48px;
  margin-right: 16px;
}

.overview-info {
  flex: 1;
}

.overview-number {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 4px;
  color: #409EFF;
}

.overview-label {
  font-size: 14px;
  color: #909399;
}

/* 图表卡片 */
.chart-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* TOP用户排名 */
.rank {
  display: inline-block;
  width: 32px;
  height: 32px;
  line-height: 32px;
  text-align: center;
  border-radius: 50%;
  font-weight: 600;
  background: #f5f7fa;
  color: #606266;
}

.rank-1 {
  background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
  color: #fff;
  font-size: 16px;
}

.rank-2 {
  background: linear-gradient(135deg, #c0c0c0 0%, #e8e8e8 100%);
  color: #fff;
  font-size: 14px;
}

.rank-3 {
  background: linear-gradient(135deg, #cd7f32 0%, #e8a87c 100%);
  color: #fff;
}

.points-value {
  color: #409EFF;
  font-weight: 600;
  font-size: 16px;
}
</style>
