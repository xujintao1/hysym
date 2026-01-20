<template>
  <div class="transaction-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="goBack" :icon="ArrowLeft">返回列表</el-button>
        <h2 class="page-title">
          <el-icon class="title-icon"><Wallet /></el-icon>
          交易详情
        </h2>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-loading="loading" class="content-wrapper">
      <el-card class="info-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span class="header-title">交易基本信息</span>
            <el-tag :type="getTypeTag(detail.transactionType)" size="large">
              {{ getTypeText(detail.transactionType) }}
            </el-tag>
          </div>
        </template>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="交易流水号">
            <span class="value-text">{{ detail.transactionNo || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="交易类型">
            <el-tag :type="getTypeTag(detail.transactionType)">
              {{ getTypeText(detail.transactionType) }}
            </el-tag>
          </el-descriptions-item>
          
          <el-descriptions-item label="用户名">
            <span class="value-text">{{ detail.userName || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="会员卡号">
            <span class="value-text">{{ detail.cardNumber || '-' }}</span>
          </el-descriptions-item>
          
          <el-descriptions-item label="交易金额">
            <span class="amount-large">¥{{ detail.amount || 0 }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="交易状态">
            <el-tag type="success">成功</el-tag>
          </el-descriptions-item>
          
          <el-descriptions-item label="交易前余额">
            <span class="balance-text">¥{{ detail.balanceBefore || 0 }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="交易后余额">
            <span class="balance-text">¥{{ detail.balanceAfter || 0 }}</span>
          </el-descriptions-item>
          
          <el-descriptions-item label="交易时间" :span="2">
            <span class="value-text">{{ formatDateTime(detail.createdAt) }}</span>
          </el-descriptions-item>
          
          <el-descriptions-item label="备注说明" :span="2">
            <span class="remark-text">{{ detail.remark || '无' }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Wallet } from '@element-plus/icons-vue'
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

// 获取交易详情
const loadDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await request.get(`/api/member-card/transactions/${id}`)
    detail.value = res
  } catch (error) {
    console.error('加载交易详情失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 获取交易类型标签
const getTypeTag = (type) => {
  const tags = {
    1: 'success',   // 充值
    2: 'warning',   // 消费
    3: 'info',      // 退款
    4: 'danger',    // 冻结
    5: 'success',   // 解冻
    6: 'info'       // 过期
  }
  return tags[type] || ''
}

// 获取交易类型文本
const getTypeText = (type) => {
  const texts = {
    1: '充值',
    2: '消费',
    3: '退款',
    4: '冻结',
    5: '解冻',
    6: '过期'
  }
  return texts[type] || '未知'
}

// 返回列表
const goBack = () => {
  router.push('/user/transactions')
}

// 页面加载
onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.transaction-detail-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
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
  gap: 16px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.title-icon {
  color: #667eea;
  font-size: 24px;
}

.content-wrapper {
  min-height: 300px;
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
