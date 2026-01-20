<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>收银台</h2>
      <p class="header-desc">门店收银和会员卡消费管理</p>
    </div>
    <!-- 统计面板 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ statistics.todayAmount || 0 }}</div>
              <div class="stat-label">今日收银</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayCount || 0 }}</div>
              <div class="stat-label">今日订单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><CreditCard /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ statistics.cardAmount || 0 }}</div>
              <div class="stat-label">会员卡支付</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon><Histogram /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ statistics.wechatAmount || 0 }}</div>
              <div class="stat-label">微信支付</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 收银主界面 -->
    <el-row :gutter="20">
      <!-- 左侧：扫码区域 -->
      <el-col :span="10">
        <el-card class="scan-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><Document /></el-icon>
              <span>扫码收银</span>
            </div>
          </template>

          <!-- 扫码输入 -->
          <div class="scan-section">
            <el-input
              v-model="scanCode"
              placeholder="请扫描会员卡二维码或输入卡号"
              size="large"
              clearable
              autofocus
              @keyup.enter="handleScan"
              ref="scanInput">
              <template #prefix>
                <el-icon><Document /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" size="large" @click="handleScan" class="scan-btn">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
          </div>

          <!-- 会员信息 -->
          <div v-if="memberInfo" class="member-info-section">
            <el-divider>会员信息</el-divider>
            <div class="member-details">
              <el-descriptions :column="2" >
                <el-descriptions-item label="卡号">{{ memberInfo.cardNo }}</el-descriptions-item>
                <el-descriptions-item label="用户名">{{ memberInfo.userName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="卡片余额">
                  <span class="balance-text">¥{{ memberInfo.balance }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="会员等级">
                  <el-tag>{{ getMemberLevel(memberInfo.cardType) }}</el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </div>

          <!-- 收银金额 -->
          <div class="amount-section">
            <el-divider>收银金额</el-divider>
            <el-input
              v-model="amount"
              placeholder="请输入金额"
              size="large"
              type="number"
              class="amount-input">
              <template #prefix>
                <span class="amount-prefix">¥</span>
              </template>
            </el-input>
            
            <!-- 快捷金额 -->
            <div class="quick-amount">
              <el-button v-for="amt in quickAmounts" :key="amt" 
                @click="amount = amt.toString()" plain>
                ¥{{ amt }}
              </el-button>
            </div>
          </div>

          <!-- 支付方式 -->
          <div class="payment-section">
            <el-divider>支付方式</el-divider>
            <el-radio-group v-model="paymentMethod" size="large">
              <el-radio value="CARD">
                <el-icon><CreditCard /></el-icon>
                会员卡支付
              </el-radio>
              <el-radio value="WECHAT">
                <el-icon><Wallet /></el-icon>
                微信支付
              </el-radio>
            </el-radio-group>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons">
            <el-button type="primary" size="large" @click="handlePay" :disabled="!canPay">
              <el-icon><Check /></el-icon>
              确认支付
            </el-button>
            <el-button size="large" @click="handleReset">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：交易记录 -->
      <el-col :span="14">
        <el-card class="history-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><List /></el-icon>
              <span>今日交易记录</span>
              <el-button type="primary" link @click="loadTransactions">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>

          <el-table :data="transactions" v-loading="loading" max-height="600" >
            <el-table-column prop="transactionNo" label="交易流水号" width="180" />
            <el-table-column prop="cardNo" label="会员卡号" width="140" />
            <el-table-column prop="amount" label="金额" width="100" >
              <template #default="{ row }">
                <span class="amount-text">¥{{ row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethod" label="支付方式" width="100" >
              <template #default="{ row }">
                <el-tag v-if="row.paymentMethod === 'CARD'" type="success">会员卡</el-tag>
                <el-tag v-else type="primary">微信支付</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="交易时间" width="160" />
            <el-table-column prop="remark" label="备注" show-overflow-tooltip />
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.size"
              :total="pagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="loadTransactions"
              @size-change="loadTransactions"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Money, Wallet, CreditCard, Histogram, Document, Search, 
  Check, RefreshLeft, List, Refresh 
} from '@element-plus/icons-vue'
import { scanMemberCard, cashierPay, getCashierRecords } from '@/api/cashier'

const scanInput = ref(null)
const scanCode = ref('')
const amount = ref('')
const paymentMethod = ref('CARD')
const memberInfo = ref(null)
const loading = ref(false)
const transactions = ref([])

const quickAmounts = [10, 20, 50, 100, 200, 500]

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const statistics = reactive({
  todayAmount: 0,
  todayCount: 0,
  cardAmount: 0,
  wechatAmount: 0
})

// 是否可以支付
const canPay = computed(() => {
  if (paymentMethod.value === 'CARD') {
    return memberInfo.value && amount.value && parseFloat(amount.value) > 0
  } else {
    return amount.value && parseFloat(amount.value) > 0
  }
})

// 扫码查询会员信息
const handleScan = async () => {
  if (!scanCode.value) {
    ElMessage.warning('请输入会员卡号或扫描二维码')
    return
  }

  try {
    loading.value = true
    const res = await scanMemberCard(scanCode.value)
    
    if (res && res.cardNo) {
      memberInfo.value = res
      ElMessage.success('会员信息获取成功')
    } else {
      ElMessage.error('未找到会员信息')
      memberInfo.value = null
    }
  } catch (error) {
    console.error('扫码失败:', error)
    ElMessage.error(error.message || '扫码失败')
    memberInfo.value = null
  } finally {
    loading.value = false
  }
}

// 确认支付
const handlePay = async () => {
  const amt = parseFloat(amount.value)
  
  if (amt <= 0) {
    ElMessage.warning('请输入正确的金额')
    return
  }

  // 会员卡支付需要检查余额
  if (paymentMethod.value === 'CARD') {
    if (!memberInfo.value) {
      ElMessage.warning('请先扫描会员卡')
      return
    }
    
    const balance = parseFloat(memberInfo.value.balance)
    if (amt > balance) {
      ElMessage.error('会员卡余额不足')
      return
    }
  }

  // 确认支付
  const paymentText = paymentMethod.value === 'CARD' ? '会员卡支付' : '微信支付'
  try {
    await ElMessageBox.confirm(
      `确认收银 ¥${amt}？支付方式：${paymentText}`,
      '确认支付',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    loading.value = true
    const params = {
      amount: amt,
      paymentMethod: paymentMethod.value,
      cardNo: memberInfo.value?.cardNo,
      userId: memberInfo.value?.userId,
      remark: `收银${paymentText}`
    }

    const res = await cashierPay(params)
    
    if (res) {
      ElMessage.success('支付成功')
      // 刷新数据
      handleReset()
      loadTransactions()
      loadStatistics()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('支付失败:', error)
      ElMessage.error(error.message || '支付失败')
    }
  } finally {
    loading.value = false
  }
}

// 重置
const handleReset = () => {
  scanCode.value = ''
  amount.value = ''
  memberInfo.value = null
  paymentMethod.value = 'CARD'
  scanInput.value?.focus()
}

// 获取会员等级
const getMemberLevel = (cardType) => {
  const levels = {
    1: '普通会员',
    2: 'VIP会员',
    3: '钻石会员'
  }
  return levels[cardType] || '普通会员'
}

// 加载交易记录
const loadTransactions = async () => {
  try {
    loading.value = true
    // 获取今日交易记录
    const today = new Date().toISOString().split('T')[0]
    const res = await getCashierRecords({
      startDate: today,
      endDate: today,
      page: pagination.page,
      size: pagination.size
    })
    
    if (res && res.records) {
      transactions.value = res.records
      pagination.total = res.total || 0
    }
  } catch (error) {
    console.error('加载交易记录失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载统计数据
const loadStatistics = () => {
  // 计算今日统计
  const todayTrans = transactions.value
  statistics.todayCount = todayTrans.length
  statistics.todayAmount = todayTrans.reduce((sum, item) => {
    return sum + parseFloat(item.amount || 0)
  }, 0).toFixed(2)
  
  statistics.cardAmount = todayTrans
    .filter(item => item.paymentMethod === 'CARD')
    .reduce((sum, item) => sum + parseFloat(item.amount || 0), 0)
    .toFixed(2)
  
  statistics.wechatAmount = todayTrans
    .filter(item => item.paymentMethod === 'WECHAT')
    .reduce((sum, item) => sum + parseFloat(item.amount || 0), 0)
    .toFixed(2)
}

onMounted(() => {
  loadTransactions()
  // 自动聚焦到扫码输入框
  setTimeout(() => {
    scanInput.value?.focus()
  }, 500)
})
</script>

<style scoped>
.cashier-page {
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

.cashier-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon .el-icon {
  font-size: 28px;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

/* 卡片 */
.scan-card,
.history-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.card-header .el-icon {
  font-size: 18px;
}

.card-header .el-button {
  margin-left: auto;
}

/* 扫码区域 */
.scan-section {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.scan-btn {
  width: 100px;
}

/* 会员信息 */
.member-info-section {
  margin: 20px 0;
}

.balance-text {
  font-size: 18px;
  font-weight: bold;
  color: #67c23a;
}

/* 金额输入 */
.amount-section {
  margin: 20px 0;
}

.amount-input {
  font-size: 24px;
}

.amount-input :deep(.el-input__inner) {
  font-size: 24px;
  font-weight: bold;
  text-align: center;
}

.amount-prefix {
  font-size: 20px;
  font-weight: bold;
  color: #909399;
}

.quick-amount {
  display: flex;
  gap: 10px;
  margin-top: 15px;
  flex-wrap: wrap;
}

.quick-amount .el-button {
  flex: 1;
  min-width: 80px;
}

/* 支付方式 */
.payment-section {
  margin: 20px 0;
}

.payment-section .el-radio-group {
  display: flex;
  gap: 20px;
}

.payment-section .el-radio {
  flex: 1;
  margin: 0;
}

.payment-section :deep(.el-radio__label) {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 30px;
}

.action-buttons .el-button {
  flex: 1;
}

/* 交易记录 */
.amount-text {
  font-weight: bold;
  color: #67c23a;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
