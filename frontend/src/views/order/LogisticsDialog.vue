<template>
  <el-dialog
    v-model="visible"
    title="物流详情"
    width="600px"
    destroy-on-close
    @close="handleClose"
  >
    <div v-if="logistics" class="logistics-container">
      <!-- 物流基本信息 -->
      <el-descriptions :column="2" border class="mb-20">
        <el-descriptions-item label="物流公司">
          {{ logistics.company || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="物流单号">
          <span class="tracking-number">{{ logistics.number || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="当前状态" :span="2">
          <el-tag :type="getStatusType(logistics.status)">
            {{ logistics.status || '运输中' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 物流轨迹 -->
      <div class="logistics-timeline">
        <h4 style="margin-bottom: 20px">物流轨迹</h4>
        <el-timeline v-if="logistics.traces && logistics.traces.length > 0">
          <el-timeline-item
            v-for="(trace, index) in logistics.traces"
            :key="index"
            :timestamp="trace.time"
            placement="top"
            :type="index === 0 ? 'primary' : ''"
            :size="index === 0 ? 'large' : 'normal'"
          >
            <div class="trace-content">
              {{ trace.status }}
            </div>
          </el-timeline-item>
        </el-timeline>
        <el-empty
          v-else
          description="暂无物流信息"
          :image-size="100"
        />
      </div>
    </div>
    
    <div v-else class="loading-container">
      <el-skeleton :rows="5" animated />
    </div>

    <template #footer>
      <el-button @click="handleClose">关闭</el-button>
      <el-button type="primary" @click="handleRefresh">刷新</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  orderId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['update:modelValue'])

const visible = ref(false)
const logistics = ref(null)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val && props.orderId) {
    loadLogistics()
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 加载物流信息
const loadLogistics = async () => {
  try {
    const response = await request.get(`/api/order/${props.orderId}/admin/logistics`)
    logistics.value = response.data || response
  } catch (error) {
    console.error('获取物流信息失败:', error)
    ElMessage.error(error.message || '获取物流信息失败')
  }
}

// 刷新物流信息
const handleRefresh = () => {
  logistics.value = null
  loadLogistics()
}

// 关闭对话
const handleClose = () => {
  visible.value = false
  logistics.value = null
}

// 获取状态类
const getStatusType = (status) => {
  if (!status) return 'info'
  const statusStr = status.toLowerCase()
  if (statusStr.includes('签收') || statusStr.includes('完成')) return 'success'
  if (statusStr.includes('派件') || statusStr.includes('运输')) return 'primary'
  if (statusStr.includes('揽收') || statusStr.includes('已发')) return 'warning'
  return 'info'
}
</script>

<style scoped>
.logistics-container {
  padding: 10px 0;
}

.mb-20 {
  margin-bottom: 20px;
}

.tracking-number {
  font-family: monospace;
  font-weight: 600;
  color: #409eff;
}

.logistics-timeline {
  margin-top: 30px;
}

.trace-content {
  line-height: 1.6;
  color: #606266;
}

.loading-container {
  padding: 20px;
}

:deep(.el-timeline-item__timestamp) {
  font-size: 13px;
  color: #909399;
}
</style>
