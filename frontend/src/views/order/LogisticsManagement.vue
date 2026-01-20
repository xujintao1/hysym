<template>
  <div class="logistics-management">
    <!-- 页面标题 -->
    <el-page-header @back="$router.go(-1)" content="物流管理" class="mb-20" />

    <!-- 物流公司管理 -->
    <el-card class="mb-20" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Van /></el-icon>
            物流公司管理
          </span>
          <el-tag type="info">共 {{ companies.length }} 家</el-tag>
        </div>
      </template>

      <el-table 
        :data="companies" 
        v-loading="companiesLoading"
        stripe
        style="width: 100%" border
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="code" label="公司编码" width="120" />
        <el-table-column prop="name" label="公司名称" width="200" />
        <el-table-column prop="sortOrder" label="排序" width="100" align="center" />
        
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleCompanyStatusChange(row)"
            />
          </template>
        </el-table-column>
        
        <el-table-column label="创建时间" width="180" >
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 物流查询 -->
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Search /></el-icon>
            物流信息查询
          </span>
        </div>
      </template>

      <el-form :model="queryForm" inline>
        <el-form-item label="订单号">
          <el-input 
            v-model="queryForm.orderNo" 
            placeholder="请输入订单号"
            clearable
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleTrack" :loading="trackLoading">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 物流轨迹展示 -->
      <div v-if="trackData" class="track-info mt-20">
        <el-divider content-position="left">物流轨迹</el-divider>
        
        <div class="logistics-header mb-20">
          <el-descriptions :column="3" >
            <el-descriptions-item label="订单号">
              {{ trackData.orderNo }}
            </el-descriptions-item>
            <el-descriptions-item label="物流公司">
              {{ trackData.logisticsCompany }}
            </el-descriptions-item>
            <el-descriptions-item label="快递单号">
              {{ trackData.trackingNumber }}
              <el-button 
                type="primary" 
                link 
                size="small"
                @click="copyTrackingNumber"
              >
                复制
              </el-button>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <el-timeline v-if="trackData.traces && trackData.traces.length > 0">
          <el-timeline-item
            v-for="(item, index) in trackData.traces"
            :key="index"
            :timestamp="item.acceptTime"
            :type="index === 0 ? 'primary' : 'info'"
            :size="index === 0 ? 'large' : 'normal'"
            placement="top"
          >
            <el-card shadow="hover" :class="{ 'latest-trace': index === 0 }">
              <p>{{ item.acceptStation }}</p>
              <p v-if="item.remark" class="text-muted">{{ item.remark }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>

        <el-empty v-else description="暂无物流信息" />
      </div>

      <el-empty 
        v-else-if="!trackLoading && queryForm.orderNo" 
        description="暂无物流信息"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Van, Search, Refresh } from '@element-plus/icons-vue'
import { getLogisticsCompanies, trackLogistics } from '@/api/logistics'
import { useClipboard } from '@vueuse/core'
import request from '@/utils/request'

// 数据定义
const companiesLoading = ref(false)
const trackLoading = ref(false)
const companies = ref([])
const trackData = ref(null)

const queryForm = reactive({
  orderNo: ''
})

// 加载物流公司列表
const loadCompanies = async () => {
  companiesLoading.value = true
  try {
    const data = await getLogisticsCompanies()
    companies.value = data
  } catch (error) {
    ElMessage.error('加载物流公司失败')
    console.error(error)
  } finally {
    companiesLoading.value = false
  }
}

// 查询物流
const handleTrack = async () => {
  if (!queryForm.orderNo) {
    ElMessage.warning('请输入订单号')
    return
  }

  trackLoading.value = true
  try {
    const data = await trackLogistics(queryForm.orderNo)
    trackData.value = data
    
    if (!data || !data.traces || data.traces.length === 0) {
      ElMessage.info('暂无物流信息')
    }
  } catch (error) {
    ElMessage.error('查询物流信息失败')
    console.error(error)
    trackData.value = null
  } finally {
    trackLoading.value = false
  }
}

// 重置
const handleReset = () => {
  queryForm.orderNo = ''
  trackData.value = null
}

// 物流公司状态切换
const handleCompanyStatusChange = async (row) => {
  try {
    // 调用API更新物流公司状态
    await request({
      url: `/api/logistics/company/${row.id}/status`,
      method: 'put',
      data: { status: row.status }
    })
    ElMessage.success(`${row.name} 状态已更新`)
  } catch (error) {
    console.error('状态更新失败:', error)
    ElMessage.error('状态更新失败')
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
  }
}

// 复制快递单号
const copyTrackingNumber = () => {
  if (trackData.value && trackData.value.trackingNumber) {
    const { copy, isSupported } = useClipboard()
    if (isSupported) {
      copy(trackData.value.trackingNumber)
      ElMessage.success('快递单号已复制')
    } else {
      ElMessage.warning('您的浏览器不支持复制功能')
    }
  }
}

// 格式化日
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 页面挂载
onMounted(() => {
  loadCompanies()
})
</script>

<style scoped lang="scss">
.logistics-management {
  padding: 20px;
}

.mb-20 {
  margin-bottom: 20px;
}

.mt-20 {
  margin-top: 20px;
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
  
  .el-icon {
    font-size: 18px;
  }
}

.track-info {
  .logistics-header {
    background: #f5f7fa;
    padding: 15px;
    border-radius: 4px;
  }
}

.latest-trace {
  border-left: 3px solid var(--el-color-primary);
  
  :deep(.el-card__body) {
    p:first-child {
      color: var(--el-color-primary);
      font-weight: 600;
    }
  }
}

.text-muted {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
}

:deep(.el-timeline-item__timestamp) {
  color: #909399;
  font-size: 12px;
}
</style>
