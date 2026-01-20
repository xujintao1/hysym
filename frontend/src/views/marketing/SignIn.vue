<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>签到活动</h2>
      <p class="header-desc">管理签到活动设置，配置签到奖励规则</p>
    </div>

    <!-- 签到规则配置 -->
    <el-card class="admin-form-card" shadow="hover">
      <template #header>
        <span>签到规则配置</span>
      </template>

      <el-form :model="config" label-width="140px">
        <el-form-item label="启用签到功能">
          <el-switch v-model="config.enabled" />
          <span style="margin-left: 10px; color: #999;">关闭后用户无法签到</span>
        </el-form-item>
        
        <el-form-item label="每日签到积分">
          <el-input-number v-model="config.dailyPoints" :min="1" :max="9999" />
          <span style="margin-left: 10px; color: #999;">用户每天首次签到获得的积分</span>
        </el-form-item>

        <el-form-item label="补签价格">
          <el-input-number v-model="config.makeupPrice" :min="0" :precision="2" />
          <span style="margin-left: 10px; color: #999;">元（0表示不允许补签）</span>
        </el-form-item>

        <el-form-item label="连续签到奖励">
          <el-table :data="config.continuousRewards" >
            <el-table-column label="连续天数" width="150" align="center" >
              <template #default="{ row }">
                <el-input-number v-model="row.days" :min="1" :max="365" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="额外奖励积分" width="150" align="center" >
              <template #default="{ row }">
                <el-input-number v-model="row.points" :min="0" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="奖励类型" width="150" >
              <template #default="{ row }">
                <el-select v-model="row.type" size="small">
                  <el-option label="仅积分" value="points" />
                  <el-option label="优惠券" value="coupon" />
                  <el-option label="积分+优惠券" value="both" />
                </el-select>
              </template>
            </el-table-column>

            <el-table-column label="优惠券ID" width="120" >
              <template #default="{ row }">
                <el-input v-model="row.couponId" size="small" :disabled="row.type === 'points'" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center" >
              <template #default="{ $index }">
                <el-button link type="danger" @click="removeReward($index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" plain size="small" style="margin-top: 10px" @click="addReward">
            <el-icon><Plus /></el-icon>
            添加奖励规则
          </el-button>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="saveLoading">
            <el-icon><Select /></el-icon>
            保存配置
          </el-button>
          <el-button @click="loadConfig">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 签到统计 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>签到统计</span>
          <el-button @click="loadStatistics">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>
      
      <el-row :gutter="20" class="statistics-row">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="今日签到人数" :value="statistics.todayCount">
              <template #prefix>
                <el-icon color="#409eff"><User /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="本月签到人数" :value="statistics.monthCount">
              <template #prefix>
                <el-icon color="#67c23a"><UserFilled /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="累计签到次数" :value="statistics.totalCount">
              <template #prefix>
                <el-icon color="#e6a23c"><Histogram /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <el-statistic title="发放积分总计" :value="statistics.totalPoints">
              <template #prefix>
                <el-icon color="#f56c6c"><Coin /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>

      <!-- 签到趋势图表 -->
      <div class="chart-container" style="margin-top: 30px;">
        <div ref="chartRef" style="height: 300px;"></div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Select, Refresh, User, UserFilled, Histogram, Coin } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const config = reactive({
  enabled: true,
  dailyPoints: 10,
  makeupPrice: 0,
  continuousRewards: [
    { days: 7, points: 20, type: 'points', couponId: '' },
    { days: 15, points: 50, type: 'points', couponId: '' },
    { days: 30, points: 100, type: 'both', couponId: '1' }
  ]
})

const statistics = reactive({
  todayCount: 0,
  monthCount: 0,
  totalCount: 0,
  totalPoints: 0
})

const saveLoading = ref(false)
const chartRef = ref(null)
let chartInstance = null

// 添加奖励规则
const addReward = () => {
  config.continuousRewards.push({ 
    days: config.continuousRewards.length + 1, 
    points: 0, 
    type: 'points',
    couponId: '' 
  })
}

// 删除奖励规则
const removeReward = (index) => {
  if (config.continuousRewards.length === 1) {
    ElMessage.warning('至少保留一个奖励规则')
    return
  }
  config.continuousRewards.splice(index, 1)
}

// 保存配置
const handleSave = async () => {
  // 验证连续天数不重
  const days = config.continuousRewards.map(r => r.days)
  if (new Set(days).size !== days.length) {
    ElMessage.error('连续天数不能重复')
    return
  }

  saveLoading.value = true
  try {
    const res = await request({
      url: '/api/signin/config',
      method: 'post',
      data: config
    })
    if (res.code === 200) {
      ElMessage.success('保存成功')
    }
  } finally {
    saveLoading.value = false
  }
}

// 加载配置
const loadConfig = async () => {
  const res = await request({
    url: '/api/signin/config',
    method: 'get'
  })
  if (res.code === 200 && res.data) {
    Object.assign(config, res.data)
  }
}

// 加载统计数据
const loadStatistics = async () => {
  const res = await request({
    url: '/api/signin/statistics',
    method: 'get'
  })
  if (res.code === 200) {
    Object.assign(statistics, res.data)
    renderChart(res.data.trendData || [])
  }
}

// 渲染图表
const renderChart = (trendData) => {
  if (!chartRef.value) return

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  const option = {
    title: {
      text: '最近30天签到趋势'
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: trendData.map(item => item.date)
    },
    yAxis: {
      type: 'value',
      name: '签到人数'
    },
    series: [
      {
        name: '签到人数',
        type: 'line',
        smooth: true,
        data: trendData.map(item => item.count),
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ])
        }
      }
    ]
  }

  chartInstance.setOption(option)
}

onMounted(() => {
  loadConfig()
  loadStatistics()
  
  // 响应式图表
  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
})
</script>

<style scoped>
.sign-in-page {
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

.config-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.statistics-row {
  margin-bottom: 20px;
}

.stat-card {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.chart-container {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}
</style>
