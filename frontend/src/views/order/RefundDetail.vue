<template>
  <div class="refund-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Wallet /></el-icon>
        <h2 class="page-title">退款详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="refund">
        <el-row :gutter="24">
          <!-- 左侧：退款信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">退款信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">退款单号</label>
                    <div class="info-value">{{ refund.refundNo || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">订单号</label>
                    <div class="info-value">
                      <el-link type="primary" @click="viewOrder">{{ refund.orderNo || '-' }}</el-link>
                    </div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">用户ID</label>
                    <div class="info-value">{{ refund.userId || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">退款金额</label>
                    <div class="info-value refund-amount">¥{{ refund.amount || 0 }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">退款方式</label>
                    <div class="info-value">
                      <el-tag v-if="refund.refundMethod === 1" type="success">原路退回</el-tag>
                      <el-tag v-else-if="refund.refundMethod === 2" type="warning">退到余额</el-tag>
                      <el-tag v-else-if="refund.status === 1" type="info">待审核确定</el-tag>
                      <el-tag v-else-if="refund.status === 2" type="info">待执行</el-tag>
                      <span v-else>-</span>
                    </div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">申请时间</label>
                    <div class="info-value">{{ formatDateTime(refund.createTime) }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">退款原因</label>
                    <div class="info-value description">{{ refund.reason || '无' }}</div>
                  </div>
                </el-col>
              </el-row>

              <!-- 退款凭证 -->
              <div v-if="refund.refundImages && refund.refundImages.length > 0" class="refund-images">
                <label class="info-label">退款凭证</label>
                <div class="images-container">
                  <el-image
                    v-for="(img, index) in refund.refundImages"
                    :key="index"
                    :src="img"
                    :preview-src-list="refund.refundImages"
                    :initial-index="index"
                    fit="cover"
                    class="refund-image"
                  />
                </div>
              </div>
            </el-card>

            <!-- 审核信息 -->
            <el-card v-if="refund.auditTime || refund.auditRemark" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">审核信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">审核时间</label>
                    <div class="info-value">{{ formatDateTime(refund.auditTime) }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">审核人</label>
                    <div class="info-value">{{ refund.auditBy || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row v-if="refund.auditRemark" :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">审核备注</label>
                    <div class="info-value description">{{ refund.auditRemark }}</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>
          </el-col>

          <!-- 右侧：状态 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">退款状态</span>
              </template>
              
              <div class="status-display">
                <el-tag :type="getStatusType(refund.status)" size="large">
                  {{ getStatusText(refund.status) }}
                </el-tag>
              </div>

              <!-- 待审核状态显示审核按钮 -->
              <div v-if="refund.status === 1" class="action-buttons">
                <el-button type="success" @click="handleApprove">
                  <el-icon><Check /></el-icon>
                  通过
                </el-button>
                <el-button type="danger" @click="handleReject">
                  <el-icon><Close /></el-icon>
                  拒绝
                </el-button>
              </div>
            </el-card>

            <!-- 时间线 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">处理进度</span>
              </template>
              
              <el-timeline>
                <el-timeline-item
                  :timestamp="formatDateTime(refund.createTime)"
                  placement="top"
                  type="primary"
                >
                  提交退款申请
                </el-timeline-item>
                <el-timeline-item
                  v-if="refund.status === 2"
                  :timestamp="formatDateTime(refund.auditTime)"
                  placement="top"
                  type="success"
                >
                  退款审核通过
                </el-timeline-item>
                <el-timeline-item
                  v-if="refund.status === 3"
                  :timestamp="formatDateTime(refund.auditTime)"
                  placement="top"
                  type="danger"
                >
                  退款审核拒绝
                </el-timeline-item>
                <el-timeline-item
                  v-if="refund.status === 4"
                  :timestamp="formatDateTime(refund.refundTime)"
                  placement="top"
                  type="primary"
                >
                  退款已完成
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>
        </el-row>
      </template>

      <el-empty v-else-if="!loading" description="退款记录不存在" />
    </div>

    <!-- 审核对话框 -->
    <el-dialog v-model="auditDialogVisible" :title="auditAction === 'approve' ? '通过审核' : '拒绝退款'" width="500px">
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="审核备注">
          <el-input v-model="auditForm.remark" type="textarea" :rows="3" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button :type="auditAction === 'approve' ? 'success' : 'danger'" :loading="submitting" @click="submitAudit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Wallet, Check, Close } from '@element-plus/icons-vue'
import { getRefundDetail, approveRefund, rejectRefund } from '@/api/refund'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const refund = ref(null)
const auditDialogVisible = ref(false)
const auditAction = ref('')
const auditForm = reactive({
  remark: ''
})

const goBack = () => {
  router.push('/order/refund')
}

const viewOrder = () => {
  if (refund.value?.orderNo) {
    router.push(`/order/detail/${refund.value.orderId || refund.value.orderNo}`)
  }
}

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: 'success', 3: 'danger', 4: 'primary' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 1: '待审核', 2: '已通过', 3: '已拒绝', 4: '已退款' }
  return texts[status] || '未知'
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadRefund = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getRefundDetail(id)
    if (res) {
      refund.value = res
    } else {
      ElMessage.error('退款记录不存在')
    }
  } catch (error) {
    console.error('加载退款详情失败:', error)
    ElMessage.error('加载退款详情失败')
  } finally {
    loading.value = false
  }
}

const handleApprove = () => {
  auditAction.value = 'approve'
  auditForm.remark = ''
  auditDialogVisible.value = true
}

const handleReject = () => {
  auditAction.value = 'reject'
  auditForm.remark = ''
  auditDialogVisible.value = true
}

const submitAudit = async () => {
  submitting.value = true
  try {
    if (auditAction.value === 'approve') {
      await approveRefund(refund.value.id, auditForm.remark)
      ElMessage.success('审核通过')
    } else {
      await rejectRefund(refund.value.id, auditForm.remark)
      ElMessage.success('已拒绝退款')
    }
    auditDialogVisible.value = false
    await loadRefund()
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error('审核失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadRefund()
})
</script>

<style scoped lang="scss">
.refund-detail-page {
  padding: 20px 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 100px);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  color: #667eea;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
}

.detail-content {
  min-height: 400px;
}

.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
  }
}

.info-item {
  margin-bottom: 16px;
  
  .info-label {
    display: block;
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
  }
  
  .info-value {
    font-size: 14px;
    color: #303133;
    line-height: 1.6;
    
    &.refund-amount {
      font-size: 20px;
      font-weight: 600;
      color: #f56c6c;
    }
    
    &.description {
      white-space: pre-wrap;
      background: #f8f9fa;
      padding: 12px;
      border-radius: 6px;
    }
  }
}

.refund-images {
  margin-top: 16px;
  
  .images-container {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    margin-top: 8px;
  }
  
  .refund-image {
    width: 100px;
    height: 100px;
    border-radius: 6px;
    cursor: pointer;
  }
}

.status-display {
  text-align: center;
  padding: 20px 0;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 20px;
}
</style>
