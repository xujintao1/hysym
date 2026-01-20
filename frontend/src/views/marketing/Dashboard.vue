<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>营销数据统计</h2>
      <p class="header-desc">查看活动报名、核销、优惠券、好价商品等核心营销数据</p>
    </div>

    <!-- 概览卡片 - 6个模块统计 -->
    <el-row :gutter="16" class="overview-cards">
      <el-col :span="4">
        <el-card class="stat-card" :body-style="{ padding: '16px' }">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon :size="20"><Picture /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">轮播图</div>
              <div class="stat-value">{{ bannerStats.total || 0 }}</div>
              <div class="stat-detail">启用: {{ bannerStats.enabled || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stat-card" :body-style="{ padding: '16px' }">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon :size="20"><Ticket /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">优惠券</div>
              <div class="stat-value">{{ couponStats.totalCount || 0 }}</div>
              <div class="stat-detail">已领: {{ couponStats.totalReceived || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stat-card" :body-style="{ padding: '16px' }">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon :size="20"><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">中恒好价</div>
              <div class="stat-value">{{ goodPriceStats.total || 0 }}</div>
              <div class="stat-detail">上架: {{ goodPriceStats.online || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stat-card" :body-style="{ padding: '16px' }">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon :size="20"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">活动数</div>
              <div class="stat-value">{{ activityStats.total || 0 }}</div>
              <div class="stat-detail">进行中: {{ activityStats.ongoing || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stat-card" :body-style="{ padding: '16px' }">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon :size="20"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">报名人数</div>
              <div class="stat-value">{{ signupStats.totalSignups || 0 }}</div>
              <div class="stat-detail">今日: {{ signupStats.todaySignups || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="4">
        <el-card class="stat-card" :body-style="{ padding: '16px' }">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)">
              <el-icon :size="20"><Check /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">累计核销</div>
              <div class="stat-value">{{ verifyStats.totalVerified || 0 }}</div>
              <div class="stat-detail">今日: {{ verifyStats.todayVerified || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第一行榜单 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 热门优惠券TOP5 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>🎫 热门优惠券 TOP5</span>
              <el-tag type="info" size="small">按领取量排序</el-tag>
            </div>
          </template>
          <el-table :data="topCoupons" height="240">
            <el-table-column label="排名" width="60" align="center">
              <template #default="{ $index }">
                <span :class="['rank-badge', $index === 0 ? 'rank-gold' : $index === 1 ? 'rank-silver' : $index === 2 ? 'rank-bronze' : '']">{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="优惠券名称" min-width="120" show-overflow-tooltip />
            <el-table-column prop="amount" label="金额" width="70" align="right">
              <template #default="{ row }">
                <span class="amount">¥{{ row.amount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="minAmount" label="门槛" width="80" align="right">
              <template #default="{ row }">
                <span v-if="row.minAmount && row.minAmount > 0">满¥{{ row.minAmount }}</span>
                <span v-else class="no-threshold">无门槛</span>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="80">
              <template #default="{ row }">
                <el-tag size="small">{{ getCouponTypeName(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="receivedCount" label="已领取" width="80" align="right">
              <template #default="{ row }">
                <span class="highlight">{{ row.receivedCount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="usedCount" label="已使用" width="80" align="right" />
          </el-table>
        </el-card>
      </el-col>

      <!-- 热门活动TOP5 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>🎯 热门活动 TOP5</span>
              <el-tag type="info" size="small">按报名量排序</el-tag>
            </div>
          </template>
          <el-table :data="topActivities" height="240">
            <el-table-column label="排名" width="60" align="center">
              <template #default="{ $index }">
                <span :class="['rank-badge', $index === 0 ? 'rank-gold' : $index === 1 ? 'rank-silver' : $index === 2 ? 'rank-bronze' : '']">{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="活动名称" min-width="140" show-overflow-tooltip />
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="getActivityStatus(row) === 'ongoing'" type="success" size="small">进行中</el-tag>
                <el-tag v-else-if="getActivityStatus(row) === 'preview'" type="info" size="small">未开始</el-tag>
                <el-tag v-else type="danger" size="small">已结束</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="signupCount" label="报名" width="70" align="right">
              <template #default="{ row }">
                <span class="highlight">{{ row.signupCount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="verifiedCount" label="核销" width="70" align="right">
              <template #default="{ row }">
                <span class="success-text">{{ row.verifiedCount || 0 }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行榜单 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 热销好价商品TOP5 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>🛒 热销好价商品 TOP5</span>
              <el-tag type="info" size="small">按销量排序</el-tag>
            </div>
          </template>
          <el-table :data="topGoodPrice" height="240">
            <el-table-column label="排名" width="60" align="center">
              <template #default="{ $index }">
                <span :class="['rank-badge', $index === 0 ? 'rank-gold' : $index === 1 ? 'rank-silver' : $index === 2 ? 'rank-bronze' : '']">{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="productName" label="商品名称" min-width="150" show-overflow-tooltip />
            <el-table-column prop="currentPrice" label="好价" width="80" align="right">
              <template #default="{ row }">
                <span class="amount">¥{{ row.currentPrice || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="totalSold" label="销量" width="80" align="right">
              <template #default="{ row }">
                <span class="highlight">{{ row.totalSold || 0 }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 核销员绩效排行 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>🏆 核销员绩效排行</span>
              <el-tag type="info" size="small">本月数据</el-tag>
            </div>
          </template>
          <el-table :data="verifierRank" height="240">
            <el-table-column label="排名" width="60" align="center">
              <template #default="{ $index }">
                <span :class="['rank-badge', $index === 0 ? 'rank-gold' : $index === 1 ? 'rank-silver' : $index === 2 ? 'rank-bronze' : '']">{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="verifierName" label="核销员" min-width="100" />
            <el-table-column prop="todayCount" label="今日" width="70" align="right">
              <template #default="{ row }">
                <span>{{ row.todayCount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="weekCount" label="本周" width="70" align="right">
              <template #default="{ row }">
                <span>{{ row.weekCount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="monthCount" label="本月" width="70" align="right">
              <template #default="{ row }">
                <span class="highlight">{{ row.monthCount || 0 }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势图 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>📈 报名&核销趋势</span>
              <el-radio-group v-model="trendDays" size="small" @change="loadTrendData">
                <el-radio-button :value="7">近7天</el-radio-button>
                <el-radio-button :value="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { 
  Picture, 
  Ticket, 
  ShoppingCart, 
  Calendar,
  User,
  Check
} from '@element-plus/icons-vue'

// 统计数据
const bannerStats = ref({})
const couponStats = ref({})
const goodPriceStats = ref({})
const activityStats = ref({})
const signupStats = ref({})
const verifyStats = ref({})

// 排行数据
const topCoupons = ref([])
const topGoodPrice = ref([])
const topActivities = ref([])
const verifierRank = ref([])

// 趋势图
const trendDays = ref(7)
const trendChart = ref(null)
let trendChartInstance = null

// 获取优惠券类型名称
const getCouponTypeName = (type) => {
  const typeMap = {
    1: '满减券',
    2: '折扣券',
    3: '现金券'
  }
  return typeMap[type] || '优惠券'
}

// 获取活动状态
const getActivityStatus = (activity) => {
  const now = new Date()
  const startTime = new Date(activity.startTime)
  const endTime = new Date(activity.endTime)
  if (now < startTime) return 'preview'
  if (now > endTime) return 'past'
  return 'ongoing'
}

// 加载轮播图统计
const loadBannerStats = async () => {
  try {
    const res = await request.get('/api/banner/stats')
    // request拦截器已返回data，直接使用
    if (res) {
      bannerStats.value = res || {}
    }
  } catch (error) {
    console.error('加载轮播图统计失败:', error)
  }
}

// 加载优惠券统计
const loadCouponStats = async () => {
  try {
    const res = await request.get('/api/coupon/stats')
    // request拦截器已返回data，直接使用
    if (res) {
      couponStats.value = res || {}
    }
  } catch (error) {
    console.error('加载优惠券统计失败:', error)
  }
}

// 加载中恒好价统计
const loadGoodPriceStats = async () => {
  try {
    const res = await request.get('/api/good-price/stats')
    // request拦截器已返回data，直接使用
    if (res) {
      goodPriceStats.value = res || {}
    }
  } catch (error) {
    console.error('加载中恒好价统计失败:', error)
  }
}

// 加载活动统计
const loadActivityStats = async () => {
  try {
    const res = await request.get('/api/promotion/list', { params: { current: 1, size: 1000 } })
    if (res && res.records) {
      const activities = res.records
      const now = new Date()
      const ongoing = activities.filter(a => {
        const start = new Date(a.startTime)
        const end = new Date(a.endTime)
        return now >= start && now <= end
      })
      activityStats.value = {
        total: res.total || 0,
        ongoing: ongoing.length
      }
    }
  } catch (error) {
    console.error('加载活动统计失败:', error)
  }
}

// 加载报名统计
const loadSignupStats = async () => {
  try {
    const res = await request.get('/api/activity-signup/stats')
    if (res) {
      signupStats.value = res
    }
  } catch (error) {
    console.error('加载报名统计失败:', error)
  }
}

// 加载核销统计
const loadVerifyStats = async () => {
  try {
    const res = await request.get('/api/activity-signup/verify-stats')
    if (res) {
      verifyStats.value = res
    }
  } catch (error) {
    console.error('加载核销统计失败:', error)
  }
}

// 加载热门优惠券
const loadTopCoupons = async () => {
  try {
    const res = await request.get('/api/coupon/list', {
      params: { current: 1, size: 5 }
    })
    // request拦截器已返回data，直接使用
    if (res && res.records) {
      // 按领取量排序
      const records = res.records || []
      topCoupons.value = records.sort((a, b) => (b.receivedCount || 0) - (a.receivedCount || 0)).slice(0, 5)
    }
  } catch (error) {
    console.error('加载热门优惠券失败:', error)
  }
}

// 加载热销好价商品
const loadTopGoodPrice = async () => {
  try {
    const res = await request.get('/api/good-price/list', {
      params: { current: 1, size: 5 }
    })
    if (res && res.records) {
      const records = res.records || []
      topGoodPrice.value = records.sort((a, b) => (b.totalSold || 0) - (a.totalSold || 0)).slice(0, 5)
    }
  } catch (error) {
    console.error('加载热销好价商品失败:', error)
  }
}

// 加载热门活动TOP5
const loadTopActivities = async () => {
  try {
    const res = await request.get('/api/promotion/list', {
      params: { current: 1, size: 10, status: 1 }
    })
    if (res && res.records) {
      // 按报名人数排序
      const records = res.records || []
      topActivities.value = records.sort((a, b) => (b.signupCount || 0) - (a.signupCount || 0)).slice(0, 5)
    }
  } catch (error) {
    console.error('加载热门活动失败:', error)
  }
}

// 加载核销员绩效排行
const loadVerifierRank = async () => {
  try {
    const res = await request.get('/api/activity-signup/verifier-rank')
    if (res) {
      verifierRank.value = res.slice(0, 5)
    }
  } catch (error) {
    console.error('加载核销员排行失败:', error)
  }
}

// 加载趋势数据（报名&核销双线）
const loadTrendData = async () => {
  if (!trendChartInstance) return
  
  try {
    const res = await request.get('/api/activity-signup/trend', {
      params: { days: trendDays.value }
    })
    
    const dates = res?.dates || []
    const signupData = res?.signupData || []
    const verifyData = res?.verifyData || []
  
  const option = {
    tooltip: { 
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['报名人数', '核销人数'],
      top: 0
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '40px', containLabel: true },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#ddd' } },
      axisLabel: { color: '#666' }
    },
    yAxis: { 
      type: 'value',
      name: '人数',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [
      {
        name: '报名人数',
        type: 'line',
        data: signupData,
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(67, 233, 123, 0.4)' },
            { offset: 1, color: 'rgba(67, 233, 123, 0.05)' }
          ])
        },
        lineStyle: { color: '#43e97b', width: 2 },
        itemStyle: { color: '#43e97b' }
      },
      {
        name: '核销人数',
        type: 'line',
        data: verifyData,
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.4)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ])
        },
        lineStyle: { color: '#667eea', width: 2 },
        itemStyle: { color: '#667eea' }
      }
    ]
  }
  trendChartInstance.setOption(option)
  } catch (error) {
    console.error('加载趋势数据失败:', error)
  }
}

// 初始化图表
const initCharts = () => {
  trendChartInstance = echarts.init(trendChart.value)
  loadTrendData()
  
  window.addEventListener('resize', () => {
    trendChartInstance?.resize()
  })
}

// 加载所有数据
const loadAllData = () => {
  loadBannerStats()
  loadCouponStats()
  loadGoodPriceStats()
  loadActivityStats()
  loadSignupStats()
  loadVerifyStats()
  loadTopCoupons()
  loadTopGoodPrice()
  loadTopActivities()
  loadVerifierRank()
}

onMounted(() => {
  loadAllData()
  setTimeout(() => {
    initCharts()
  }, 100)
})

onUnmounted(() => {
  trendChartInstance?.dispose()
})
</script>

<style scoped>
.marketing-dashboard {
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

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  transition: all 0.3s ease;
}

.stat-card:hover .stat-icon {
  transform: scale(1.1) rotate(5deg);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.stat-detail {
  font-size: 12px;
  color: #666;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.highlight {
  color: #409eff;
  font-weight: bold;
}

.amount {
  color: #f56c6c;
  font-weight: bold;
}

.no-threshold {
  color: #909399;
  font-size: 12px;
}

.success-text {
  color: #67c23a;
  font-weight: 500;
}

.rank-badge {
  display: inline-block;
  width: 26px;
  height: 26px;
  line-height: 26px;
  text-align: center;
  border-radius: 50%;
  background: #f0f2f5;
  color: #606266;
  font-size: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
}

/* 金牌 - 第1名 */
.rank-gold {
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(255, 215, 0, 0.4);
}

/* 银牌 - 第2名 */
.rank-silver {
  background: linear-gradient(135deg, #C0C0C0 0%, #A8A8A8 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(192, 192, 192, 0.4);
}

/* 铜牌 - 第3名 */
.rank-bronze {
  background: linear-gradient(135deg, #CD7F32 0%, #B8860B 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(205, 127, 50, 0.4);
}

.top-rank {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

/* 表格美化 - 斑马纹和悬浮高亮 */
:deep(.el-table) {
  --el-table-row-hover-bg-color: rgba(64, 158, 255, 0.08);
}

:deep(.el-table__row:nth-child(even)) {
  background-color: #fafbfc;
}

:deep(.el-table__row:hover > td) {
  background-color: rgba(102, 126, 234, 0.08) !important;
}
</style>
