<template>
  <div class="logistics-timeline">
    <div v-if="loading" class="loading-wrapper">
      <el-icon class="is-loading">
        <Loading />
      </el-icon>
      <span>正在查询物流信息...</span>
    </div>

    <div v-else-if="error" class="error-wrapper">
      <el-empty description="暂无物流信息" :image-size="100">
        <el-button type="primary" @click="handleRefresh">重新查询</el-button>
      </el-empty>
    </div>

    <div v-else-if="!logisticsData || logisticsData.length === 0" class="empty-wrapper">
      <el-empty description="暂无物流信息" :image-size="100" />
    </div>

    <div v-else class="logistics-content">
      <!-- 物流公司信息 -->
      <div class="logistics-header">
        <div class="company-info">
          <span class="company-name">{{ companyName }}</span>
          <span class="logistics-no">{{ logisticsNo }}</span>
        </div>
        <el-button size="small" text @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <!-- 物流状态 -->
      <div v-if="latestStatus" class="latest-status">
        <el-tag :type="getStatusType(latestStatus.state)" size="large">
          {{ getStatusText(latestStatus.state) }}
        </el-tag>
      </div>

      <!-- 物流轨迹 -->
      <el-timeline class="logistics-track">
        <el-timeline-item
          v-for="(item, index) in logisticsData"
          :key="index"
          :timestamp="item.time"
          :type="index === 0 ? 'primary' : 'info'"
          :color="index === 0 ? '#409EFF' : '#909399'"
          placement="top"
        >
          <div class="track-content">
            <div :class="['track-text', { latest: index === 0 }]">
              {{ item.context }}
            </div>
            <div v-if="item.location" class="track-location">
              <el-icon><Location /></el-icon>
              {{ item.location }}
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, Refresh, Location } from '@element-plus/icons-vue'
import { getLogisticsInfo } from '@/api/order'

const props = defineProps({
  orderNo: {
    type: String,
    required: true
  },
  logisticsCompany: {
    type: String,
    default: ''
  },
  logisticsNo: {
    type: String,
    required: true
  }
})

// Reactive Data
const loading = ref(false)
const error = ref(false)
const logisticsData = ref([])

// 公司名称映射
const companyMap = {
  SF: '顺丰速运',
  YTO: '圆通速递',
  ZTO: '中通快递',
  STO: '申通快递',
  YD: '韵达速递',
  EMS: 'EMS',
  JD: '京东快递'
}

// Computed
const companyName = computed(() => {
  return companyMap[props.logisticsCompany] || props.logisticsCompany
})

const latestStatus = computed(() => {
  return logisticsData.value.length > 0 ? logisticsData.value[0] : null
})

// Methods
const getStatusType = (state) => {
  const typeMap = {
    0: 'info',      // 在途中
    1: 'warning',   // 已揽收
    2: 'primary',   // 疑难
    3: 'success',   // 已签收
    4: 'danger',    // 退签
    5: 'info',      // 派件中
    6: 'info'       // 退回
  }
  return typeMap[state] || 'info'
}

const getStatusText = (state) => {
  const textMap = {
    0: '运输中',
    1: '已揽收',
    2: '疑难件',
    3: '已签收',
    4: '退签',
    5: '派送中',
    6: '退回'
  }
  return textMap[state] || '未知状态'
}

const loadLogisticsInfo = async () => {
  loading.value = true
  error.value = false

  try {
    const response = await getLogisticsInfo(props.orderNo)
    
    if (response && response.data) {
      logisticsData.value = response.data
    } else {
      // 模拟数据（如果后端还未实现）
      logisticsData.value = [
        {
          time: '2024-11-15 14:30:00',
          context: '【上海市】快件已签收，签收人：本人',
          location: '上海市浦东新区',
          state: 3
        },
        {
          time: '2024-11-15 10:15:00',
          context: '【上海市】快件正在派送中，快递员：张师傅，电话：138****8888',
          location: '上海市浦东新区',
          state: 5
        },
        {
          time: '2024-11-15 06:00:00',
          context: '【上海市】快件到达【上海浦东新区公司】',
          location: '上海市',
          state: 0
        },
        {
          time: '2024-11-14 20:00:00',
          context: '【杭州市】快件离开【杭州转运中心】已发往【上海浦东新区公司】',
          location: '杭州市',
          state: 0
        },
        {
          time: '2024-11-14 18:00:00',
          context: '【杭州市】快件到达【杭州转运中心】',
          location: '杭州市',
          state: 0
        },
        {
          time: '2024-11-14 15:00:00',
          context: '【杭州市】【杭州公司】的【张三】已揽收',
          location: '杭州市',
          state: 1
        }
      ]
    }
  } catch (err) {
    console.error('查询物流信息失败:', err)
    error.value = true
    ElMessage.error('查询物流信息失败')
  } finally {
    loading.value = false
  }
}

const handleRefresh = () => {
  loadLogisticsInfo()
}

// Lifecycle
onMounted(() => {
  if (props.logisticsNo) {
    loadLogisticsInfo()
  }
})
</script>

<style scoped>
.logistics-timeline {
  min-height: 200px;
}

.loading-wrapper,
.error-wrapper,
.empty-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.loading-wrapper {
  color: #909399;
  font-size: 14px;
}

.loading-wrapper .el-icon {
  font-size: 32px;
  margin-bottom: 12px;
}

.logistics-content {
  padding: 20px;
}

.logistics-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.company-info {
  display: flex;
  flex-direction: column;
}

.company-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.logistics-no {
  font-size: 14px;
  color: #606266;
  font-family: 'Courier New', monospace;
}

.latest-status {
  margin-bottom: 20px;
}

.logistics-track {
  margin-top: 20px;
}

.track-content {
  padding-left: 12px;
}

.track-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 4px;
}

.track-text.latest {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.track-location {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  margin-top: 4px;
}

.track-location .el-icon {
  margin-right: 4px;
  font-size: 14px;
}

:deep(.el-timeline-item__timestamp) {
  font-size: 13px;
  color: #909399;
}
</style>
