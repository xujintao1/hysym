<template>
  <div class="cashier-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Wallet /></el-icon>
        <h2 class="page-title">交易详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="transaction">
        <el-row :gutter="24">
          <!-- 左侧：交易信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">交易信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">交易流水号</label>
                    <div class="info-value transaction-no">{{ transaction.transactionNo || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">店铺名称</label>
                    <div class="info-value">{{ transaction.shopName || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">店铺位置</label>
                    <div class="info-value">{{ transaction.shopAddress || transaction.address || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">会员卡号</label>
                    <div class="info-value">{{ transaction.cardNumber || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">用户名</label>
                    <div class="info-value">{{ transaction.userName || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">交易类型</label>
                    <div class="info-value">
                      <el-tag v-if="transaction.transactionType === 1" type="success">充值</el-tag>
                      <el-tag v-else-if="transaction.transactionType === 2" type="warning">消费</el-tag>
                      <el-tag v-else-if="transaction.transactionType === 3" type="info">退款</el-tag>
                      <span v-else>-</span>
                    </div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">支付方式</label>
                    <div class="info-value">
                      <el-tag v-if="transaction.paymentMethod === 'CARD'" type="primary">会员卡</el-tag>
                      <el-tag v-else-if="transaction.paymentMethod === 'WECHAT'" type="success">微信</el-tag>
                      <span v-else>{{ transaction.paymentMethod || '-' }}</span>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 金额信息 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">金额明细</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="amount-card" :class="{ consume: transaction.transactionType === 2 }">
                    <div class="amount-label">交易金额</div>
                    <div class="amount-value">
                      {{ transaction.transactionType === 2 ? '-' : '+' }}¥{{ transaction.amount || 0 }}
                    </div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="amount-card">
                    <div class="amount-label">交易前余额</div>
                    <div class="amount-value">¥{{ transaction.balanceBefore || 0 }}</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="amount-card after">
                    <div class="amount-label">交易后余额</div>
                    <div class="amount-value">¥{{ transaction.balanceAfter || 0 }}</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 备注信息 -->
            <el-card v-if="transaction.remark" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">备注信息</span>
              </template>
              <div class="remark-content">{{ transaction.remark }}</div>
            </el-card>
          </el-col>

          <!-- 右侧：时间信息 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">交易类型</span>
              </template>
              
              <div class="status-display">
                <el-tag v-if="transaction.transactionType === 1" type="success" size="large">充值</el-tag>
                <el-tag v-else-if="transaction.transactionType === 2" type="warning" size="large">消费</el-tag>
                <el-tag v-else-if="transaction.transactionType === 3" type="info" size="large">退款</el-tag>
              </div>
            </el-card>

            <!-- 时间信息 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">时间信息</span>
              </template>
              
              <div class="info-item">
                <label class="info-label">交易时间</label>
                <div class="info-value">{{ formatDateTime(transaction.createdAt) }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </template>

      <el-empty v-else-if="!loading" description="交易记录不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Wallet } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const transaction = ref(null)

const goBack = () => {
  router.push('/finance/offline-cashier')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadTransaction = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request({
      url: `/api/member-card/transactions/${id}`,
      method: 'get'
    })
    // 处理响应数据结构
    if (res && res.data) {
      transaction.value = res.data
    } else if (res && res.id) {
      // 兼容直接返回数据的情况
      transaction.value = res
    } else {
      ElMessage.error('交易记录不存在')
    }
  } catch (error) {
    console.error('加载交易详情失败:', error)
    ElMessage.error('加载交易详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadTransaction()
})
</script>

<style scoped lang="scss">
.cashier-detail-page {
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
    
    &.transaction-no {
      font-family: monospace;
      color: #667eea;
      font-size: 16px;
    }
  }
}

.amount-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  
  .amount-label {
    font-size: 13px;
    color: #909399;
    margin-bottom: 8px;
  }
  
  .amount-value {
    font-size: 20px;
    font-weight: 600;
    color: #67c23a;
  }
  
  &.consume .amount-value {
    color: #f56c6c;
  }
  
  &.after {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .amount-label {
      color: rgba(255, 255, 255, 0.8);
    }
    
    .amount-value {
      color: #fff;
    }
  }
}

.remark-content {
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  color: #606266;
  line-height: 1.6;
}

.status-display {
  text-align: center;
  padding: 20px 0;
}
</style>
