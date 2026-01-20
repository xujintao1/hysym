<template>
  <div class="refund-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><RefreshLeft /></el-icon>
        <h2 class="page-title">退款申请详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-loading="loading" class="content-wrapper">
      <!-- 状态提示 -->
      <el-alert
        v-if="detail.status !== undefined"
        :title="getStatusAlertTitle(detail.status)"
        :type="getStatusAlertType(detail.status)"
        :closable="false"
        show-icon
        class="status-alert"
      />

      <el-card class="info-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span class="header-title">退款申请信息</span>
            <el-tag :type="getStatusType(detail.status)" size="large">
              {{ getStatusText(detail.status) }}
            </el-tag>
          </div>
        </template>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">
            <span class="value-text">{{ detail.userName || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="申请状态">
            <el-tag :type="getStatusType(detail.status)">
              {{ getStatusText(detail.status) }}
            </el-tag>
          </el-descriptions-item>
          
          <el-descriptions-item label="会员卡号">
            <span class="value-text">{{ detail.cardNumber || detail.cardNo || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="退款前余额">
            <span class="balance-text">¥{{ detail.balanceBefore || 0 }}</span>
          </el-descriptions-item>
          
          <el-descriptions-item label="退款金额">
            <span class="amount-large">¥{{ detail.amount || 0 }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="申请时间">
            <span class="value-text">{{ formatDateTime(detail.createdAt) }}</span>
          </el-descriptions-item>
          
          <el-descriptions-item label="退款原因" :span="2">
            <span class="value-text">{{ detail.reason || '-' }}</span>
          </el-descriptions-item>
          
          <el-descriptions-item label="审核时间" v-if="detail.processedAt">
            <span class="value-text">{{ formatDateTime(detail.processedAt) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="审核人" v-if="detail.processedAt">
            <span class="value-text">{{ detail.processByName || '管理员' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="审核意见" v-if="detail.processRemark" :span="2">
            <span class="remark-text">{{ detail.processRemark }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 审核操作按钮（放在页面底部） -->
      <div v-if="detail.status === 0" class="action-footer">
        <el-button @click="goBack">取消</el-button>
        <el-button type="danger" :icon="CircleClose" @click="handleReject">拒绝申请</el-button>
        <el-button type="success" :icon="CircleCheck" @click="handleApprove">通过申请</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Back, RefreshLeft, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import request from '@/api/request'

const router = useRouter()
const route = useRoute()

// 响应式数据
const loading = ref(false)
const detail = ref({})

// 格式化时间（去掉T）
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ')
}

// 获取退款详情
const loadDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await request.get(`/api/member-card/refund-applications/${id}`)
    detail.value = res
  } catch (error) {
    console.error('加载退款详情失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    0: 'warning',  // 待审核
    1: 'success',  // 通过
    2: 'danger',   // 拒绝
    3: 'success'   // 已退款
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    0: '待审核',
    1: '审核通过',
    2: '审核拒绝',
    3: '已退款'
  }
  return texts[status] || '未知'
}

// 获取状态提示标题
const getStatusAlertTitle = (status) => {
  const titles = {
    0: '该退款申请正在等待审核',
    1: '该退款申请已审核通过',
    2: '该退款申请已被拒绝',
    3: '该退款申请已完成退款'
  }
  return titles[status] || ''
}

// 获取状态提示类型
const getStatusAlertType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'error',
    3: 'success'
  }
  return types[status] || 'info'
}

// 通过申请
const handleApprove = async () => {
  try {
    await ElMessageBox.prompt('请输入审核意见（可选）', '通过退款申请', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '审核意见'
    })
    
    await request.post(`/api/member-card/refund-applications/${detail.value.id}/approve`, {
      remark: '审核通过'
    })
    
    ElMessage.success('审核通过')
    loadDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
      // 提取错误信息
      let errorMsg = '审核失败'
      if (error.response?.data?.message) {
        errorMsg = error.response.data.message
      } else if (error.message) {
        errorMsg = error.message
      }
      ElMessage.error(errorMsg)
    }
  }
}

// 拒绝申请
const handleReject = async () => {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝退款申请', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '拒绝原因',
      inputValidator: (value) => {
        if (!value) {
          return '请输入拒绝原因'
        }
        return true
      }
    })
    
    await request.post(`/api/member-card/refund-applications/${detail.value.id}/reject`, {
      remark: value
    })
    
    ElMessage.success('已拒绝')
    loadDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('拒绝失败:', error)
      // 提取错误信息
      let errorMsg = '操作失败'
      if (error.response?.data?.message) {
        errorMsg = error.response.data.message
      } else if (error.message) {
        errorMsg = error.message
      }
      ElMessage.error(errorMsg)
    }
  }
}

// 返回列表
const goBack = () => {
  router.push('/user/refund-applications')
}

// 页面加载
onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.refund-detail-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
}

.title-icon {
  color: #e6a23c;
}

.header-right {
  display: flex;
  gap: 12px;
}

.action-footer {
  margin-top: 24px;
  padding: 20px 24px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.content-wrapper {
  min-height: 300px;
}

.status-alert {
  margin-bottom: 20px;
  border-radius: 8px;
}

.info-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.value-text {
  color: #606266;
  font-size: 14px;
}

.amount-large {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.balance-text {
  font-size: 14px;
  font-weight: 500;
  color: #409eff;
}

.remark-text {
  color: #909399;
  font-size: 14px;
  line-height: 1.6;
}

:deep(.el-descriptions__label) {
  font-weight: 600;
  background: #fafafa;
}
</style>
