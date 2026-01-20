<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>用户分析</h2>
      <p class="header-desc">统计分析用户资料完善度、地区分布、兴趣偏好等数据</p>
    </div>

    <!-- 统计面板 -->
    <el-row :gutter="20" class="admin-metrics-row">
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-purple">
              <el-icon><User /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">总用户数</div>
              <div class="admin-metric-value">{{ overviewData.totalUsers || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-green">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">资料完善</div>
              <div class="admin-metric-value metric-value-success">{{ overviewData.completeness?.fullyCompleted || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-orange">
              <el-icon><Loading /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">部分完善</div>
              <div class="admin-metric-value metric-value-warning">{{ overviewData.completeness?.partiallyCompleted || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-pink">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">平均完善度</div>
              <div class="admin-metric-value">{{ overviewData.completeness?.avgCompleteness || 0 }}%</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="goToUserList">
            <el-icon><User /></el-icon>
            查看用户列表
          </el-button>
          <el-button type="success" @click="goToCompletenessDetail">
            <el-icon><Document /></el-icon>
            完善度详情
          </el-button>
          <el-button type="warning" @click="goToRegionDetail">
            <el-icon><Location /></el-icon>
            地区分布详情
          </el-button>
          <el-button type="info" @click="goToInterestDetail">
            <el-icon><Star /></el-icon>
            兴趣偏好详情
          </el-button>
          <el-button @click="loadOverview">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据展示区域 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <!-- 资料完善度 -->
      <el-col :span="12">
        <el-card class="table-card" shadow="hover">
          <div class="table-header">
            <div class="table-title">
              <el-icon><Document /></el-icon>
              <span>资料完善度分布</span>
            </div>
          </div>
          <div class="field-stats">
            <div v-for="field in overviewData.completeness?.fieldStats || []" :key="field.field" class="field-item">
              <div class="field-label">{{ field.field }}</div>
              <el-progress 
                :percentage="field.percentage" 
                :stroke-width="12"
                :color="getProgressColor(field.percentage)"
              />
              <div class="field-count">{{ field.count }}人</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 性别分布 -->
      <el-col :span="12">
        <el-card class="table-card" shadow="hover">
          <div class="table-header">
            <div class="table-title">
              <el-icon><User /></el-icon>
              <span>性别分布</span>
            </div>
          </div>
          <div class="gender-stats">
            <div class="gender-item male">
              <el-icon><Male /></el-icon>
              <div class="gender-info">
                <div class="gender-label">男性</div>
                <div class="gender-value">{{ overviewData.genderStats?.male || 0 }}</div>
              </div>
              <div class="gender-percent">
                {{ getPercent(overviewData.genderStats?.male, overviewData.totalUsers) }}%
              </div>
            </div>
            <div class="gender-item female">
              <el-icon><Female /></el-icon>
              <div class="gender-info">
                <div class="gender-label">女性</div>
                <div class="gender-value">{{ overviewData.genderStats?.female || 0 }}</div>
              </div>
              <div class="gender-percent">
                {{ getPercent(overviewData.genderStats?.female, overviewData.totalUsers) }}%
              </div>
            </div>
            <div class="gender-item unknown">
              <el-icon><QuestionFilled /></el-icon>
              <div class="gender-info">
                <div class="gender-label">未知</div>
                <div class="gender-value">{{ overviewData.genderStats?.unknown || 0 }}</div>
              </div>
              <div class="gender-percent">
                {{ getPercent(overviewData.genderStats?.unknown, overviewData.totalUsers) }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-bottom: 20px;">
      <!-- 地区分布 -->
      <el-col :span="12">
        <el-card class="table-card" shadow="hover">
          <div class="table-header">
            <div class="table-title">
              <el-icon><Location /></el-icon>
              <span>地区分布 TOP10</span>
            </div>
            <div class="table-actions">
              <el-tag type="info" size="small">{{ overviewData.regionStats?.noRegion || 0 }}人未填写</el-tag>
            </div>
          </div>
          <div class="region-list">
            <div v-for="(region, index) in (overviewData.regionStats?.provinces || []).slice(0, 10)" :key="region.name" class="region-item">
              <span class="region-rank" :class="getRankClass(index)">{{ index + 1 }}</span>
              <span class="region-name">{{ region.name }}</span>
              <el-progress 
                :percentage="getPercent(region.value, overviewData.totalUsers)"
                :stroke-width="8"
                :show-text="false"
              />
              <span class="region-count">{{ region.value }}人</span>
            </div>
            <el-empty v-if="!overviewData.regionStats?.provinces?.length" description="暂无数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>

      <!-- 兴趣偏好 -->
      <el-col :span="12">
        <el-card class="table-card" shadow="hover">
          <div class="table-header">
            <div class="table-title">
              <el-icon><Star /></el-icon>
              <span>兴趣偏好 TOP15</span>
            </div>
            <div class="table-actions">
              <el-tag type="success" size="small">{{ overviewData.interestStats?.hasInterests || 0 }}人已选</el-tag>
            </div>
          </div>
          <div class="interest-cloud">
            <el-tag
              v-for="interest in (overviewData.interestStats?.interests || []).slice(0, 15)"
              :key="interest.name"
              :type="getInterestTagType(interest.value)"
              class="interest-tag"
              effect="plain"
            >
              {{ interest.name }} ({{ interest.value }})
            </el-tag>
            <el-empty v-if="!overviewData.interestStats?.interests?.length" description="暂无数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 用户位置分布地图 -->
    <el-card class="table-card" shadow="hover" style="margin-bottom: 20px;">
      <div class="table-header">
        <div class="table-title">
          <el-icon><Location /></el-icon>
          <span>用户位置分布</span>
        </div>
        <div class="table-actions">
          <el-tag type="success" size="small">{{ locationData.total || 0 }}人已授权</el-tag>
          <el-tag type="info" size="small">{{ (overviewData.totalUsers || 0) - (locationData.total || 0) }}人未授权</el-tag>
        </div>
      </div>
      <div id="mapContainer" class="map-container"></div>
    </el-card>

    <!-- 会员状态分布 -->
    <el-card class="table-card" shadow="hover">
      <div class="table-header">
        <div class="table-title">
          <el-icon><Medal /></el-icon>
          <span>会员状态分布</span>
        </div>
      </div>
      <div class="level-stats">
        <div v-for="level in overviewData.levelStats?.levels || []" :key="level.level" class="level-item">
          <div class="level-badge" :class="'level-' + level.level">
            {{ level.name }}
          </div>
          <div class="level-count">{{ level.count }}人</div>
          <div class="level-percent">{{ getPercent(level.count, overviewData.totalUsers) }}%</div>
        </div>
        <el-empty v-if="!overviewData.levelStats?.levels?.length" description="暂无数据" />
      </div>
    </el-card>

  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  User, CircleCheck, Loading, TrendCharts, Male, Female, QuestionFilled,
  Document, Location, Star, Refresh, Medal
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const overviewData = ref({})
const locationData = ref({})
let map = null
let heatmap = null

const loadOverview = async () => {
  try {
    const res = await request.get('/api/admin/user-analytics/overview')
    // request拦截器已处理code=200，直接返回data
    if (res) {
      overviewData.value = res
    }
  } catch (error) {
    ElMessage.error('加载用户分析数据失败')
    console.error(error)
  }
}

const getPercent = (value, total) => {
  if (!total || !value) return 0
  return Math.round((value / total) * 100)
}

const getProgressColor = (percentage) => {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 50) return '#e6a23c'
  return '#f56c6c'
}

const getRankClass = (index) => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

const getInterestTagType = (count) => {
  if (count >= 50) return 'danger'
  if (count >= 20) return 'warning'
  if (count >= 10) return 'success'
  return 'info'
}

// 跳转方法
const goToUserList = () => {
  router.push('/user/member')
}

// 加载用户位置数据
const loadLocationData = async () => {
  try {
    const res = await request.get('/api/admin/user-analytics/user-locations')
    if (res) {
      locationData.value = res
      await nextTick()
      initMap(res.locations || [])
    }
  } catch (error) {
    console.error('加载位置数据失败:', error)
  }
}

// 动态加载高德地图脚本
const loadAMapScript = () => {
  return new Promise((resolve, reject) => {
    if (window.AMap) {
      resolve()
      return
    }
    const script = document.createElement('script')
    script.src = 'https://webapi.amap.com/maps?v=2.0&key=c9b59418658236d4e04e283dbeca9f3a&plugin=AMap.HeatMap,AMap.Scale,AMap.ToolBar'
    script.onload = resolve
    script.onerror = reject
    document.head.appendChild(script)
  })
}

// 初始化地图
const initMap = async (locations) => {
  try {
    await loadAMapScript()
    
    // 创建地图（默认中心：蚌埠市义乌商贸城）
    map = new window.AMap.Map('mapContainer', {
      zoom: 12,
      center: [117.389, 32.916], // 蚌埠市义乌商贸城
      mapStyle: 'amap://styles/light'
    })
    
    // 添加地图控件
    map.addControl(new window.AMap.Scale())  // 比例尺
    map.addControl(new window.AMap.ToolBar({ position: 'RT' }))  // 缩放工具栏

    // 如果有位置数据
    if (locations.length > 0) {
      const markers = []
      
      // 添加标记点（所有用户位置）- 使用圆点标记
      locations.forEach((loc, index) => {
        const marker = new window.AMap.CircleMarker({
          center: [parseFloat(loc.lng), parseFloat(loc.lat)],
          radius: 8,  // 圆点半径（像素）
          strokeColor: '#fff',
          strokeWeight: 2,
          strokeOpacity: 0.8,
          fillColor: '#f56c6c',
          fillOpacity: 0.8,
          zIndex: 10,
          cursor: 'pointer'
        })
        markers.push(marker)
        map.add(marker)
      })

      // 如果数据量大于5，同时显示热力图
      if (locations.length > 5) {
        const heatmapData = locations.map(loc => ({
          lng: parseFloat(loc.lng),
          lat: parseFloat(loc.lat),
          count: loc.count || 1
        }))

        map.plugin(['AMap.HeatMap'], function() {
          heatmap = new window.AMap.HeatMap(map, {
            radius: 30,
            opacity: [0, 0.8],
            gradient: {
              0.4: 'rgb(0, 255, 255)',
              0.65: 'rgb(0, 110, 255)',
              0.85: 'rgb(100, 0, 255)',
              1.0: 'rgb(255, 0, 0)'
            }
          })
          heatmap.setDataSet({
            data: heatmapData,
            max: 10
          })
        })
      }

      // 自动调整视野到所有标记点
      map.setFitView(markers)
    }
  } catch (error) {
    console.error('初始化地图失败:', error)
  }
}

onMounted(() => {
  loadOverview()
  loadLocationData()
})

onUnmounted(() => {
  if (map) {
    map.destroy()
    map = null
  }
})
</script>

<style scoped>
/* 使用与 MemberCard.vue 一致的样式 */
.admin-page-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.admin-page-header {
  margin-bottom: 20px;
}

.admin-page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.header-desc {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.admin-metrics-row {
  margin-bottom: 20px;
}

.admin-metric-card {
  border-radius: 12px;
  border: none;
}

.admin-metric-content {
  display: flex;
  align-items: center;
}

.admin-metric-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  margin-right: 16px;
}

.gradient-purple { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.gradient-green { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
.gradient-orange { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.gradient-pink { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.admin-metric-info {
  flex: 1;
}

.admin-metric-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.admin-metric-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.metric-value-success { color: #67c23a; }
.metric-value-warning { color: #e6a23c; }

.filter-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.table-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.table-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.table-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.field-stats {
  padding: 10px 0;
}

.field-item {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.field-label {
  width: 80px;
  font-size: 14px;
  color: #606266;
}

.field-item .el-progress {
  flex: 1;
  margin: 0 12px;
}

.field-count {
  width: 60px;
  text-align: right;
  font-size: 13px;
  color: #909399;
}

.gender-stats {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}

.gender-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  min-width: 120px;
}

.gender-item .el-icon {
  font-size: 36px;
  margin-bottom: 12px;
}

.gender-item.male {
  background: linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%);
  color: #1976d2;
}

.gender-item.female {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #e91e63;
}

.gender-item.unknown {
  background: linear-gradient(135deg, #e0e0e0 0%, #bdbdbd 100%);
  color: #757575;
}

.gender-info {
  text-align: center;
}

.gender-label {
  font-size: 14px;
  margin-bottom: 4px;
}

.gender-value {
  font-size: 24px;
  font-weight: bold;
}

.gender-percent {
  margin-top: 8px;
  font-size: 14px;
  font-weight: 500;
}

.region-list {
  padding: 10px 0;
}

.region-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.region-rank {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  margin-right: 12px;
}

.region-rank.gold {
  background: linear-gradient(135deg, #f5af19 0%, #f12711 100%);
  color: white;
}

.region-rank.silver {
  background: linear-gradient(135deg, #bdc3c7 0%, #2c3e50 100%);
  color: white;
}

.region-rank.bronze {
  background: linear-gradient(135deg, #b79891 0%, #94716b 100%);
  color: white;
}

.region-name {
  width: 80px;
  font-size: 14px;
}

.region-item .el-progress {
  flex: 1;
  margin: 0 12px;
}

.region-count {
  width: 60px;
  text-align: right;
  font-size: 13px;
  color: #909399;
}

.interest-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 10px 0;
  min-height: 100px;
}

.interest-tag {
  font-size: 14px;
  padding: 6px 12px;
}

.level-stats {
  display: flex;
  justify-content: center;
  gap: 40px;
  padding: 20px;
}

.level-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.level-badge {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: bold;
  color: white;
  margin-bottom: 12px;
}

.level-badge.level-0 {
  background: linear-gradient(135deg, #757575 0%, #9e9e9e 100%);
}

.level-badge.level-1 {
  background: linear-gradient(135deg, #f5af19 0%, #f12711 100%);
}

.level-count {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.level-percent {
  font-size: 14px;
  color: #909399;
}

/* 地图容器样式 */
.map-container {
  width: 100%;
  height: 400px;
  border-radius: 8px;
  overflow: hidden;
  margin-top: 16px;
}
</style>
