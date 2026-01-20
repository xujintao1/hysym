<template>
  <div class="revenue-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Shop /></el-icon>
        <h2 class="page-title">{{ shopName }} - 营业额详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <!-- 日期筛选 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 280px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
      <div class="date-hint" v-if="dateRange && dateRange.length === 2">
        当前统计时间段：{{ dateRange[0] }} 至 {{ dateRange[1] }}
      </div>
    </el-card>

    <div class="detail-content" v-loading="loading">
      <!-- 统计卡片：订单数、销售额、退款支出、总收入 -->
      <el-row :gutter="20" class="stat-cards">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon orders">
                <el-icon><ShoppingCart /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.orderCount || 0 }}</div>
                <div class="stat-label">订单数（净）</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon sales">
                <el-icon><Money /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">¥{{ formatMoney(statistics.salesAmount) }}</div>
                <div class="stat-label">销售额</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon refund">
                <el-icon><RefreshLeft /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value refund-text">¥{{ formatMoney(statistics.refundAmount) }}</div>
                <div class="stat-label">退款支出</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon total-income">
                <el-icon><Wallet /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value net-text">¥{{ formatMoney(statistics.totalIncome) }}</div>
                <div class="stat-label">总收入</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 收入分类 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="form-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span class="card-title">线上订单收入</span>
                <el-tag type="success">{{ onlineOrders.length }} 笔</el-tag>
              </div>
            </template>
            
            <div class="summary-row">
              <span>销售额</span>
              <span class="money">¥{{ formatMoney(onlineSummary.salesAmount) }}</span>
            </div>
            <div class="summary-row">
              <span>退款支出</span>
              <span class="money refund-text">-¥{{ formatMoney(onlineSummary.refundAmount) }}</span>
            </div>
            <el-divider style="margin: 8px 0" />
            <div class="summary-row total-row">
              <span class="total-label">总收入</span>
              <span class="money highlight">¥{{ formatMoney(onlineSummary.totalIncome) }}</span>
            </div>
            <el-divider style="margin: 8px 0" />
            <div class="summary-row">
              <span>微信支付</span>
              <span class="money">¥{{ formatMoney(onlineSummary.wechatAmount) }}</span>
            </div>
            <div class="summary-row">
              <span>会员卡支付</span>
              <span class="money">¥{{ formatMoney(onlineSummary.balanceAmount) }}</span>
            </div>

            <el-divider />

            <el-table :data="onlineOrders" size="small" max-height="300" v-if="onlineOrders.length" style="width: 100%">
              <el-table-column prop="orderNo" label="订单号" min-width="130" show-overflow-tooltip />
              <el-table-column prop="payAmount" label="金额" width="90" align="right">
                <template #default="{ row }">
                  <span :class="{ 'refund-text': row.orderStatus === 6 }">¥{{ formatMoney(row.payAmount) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.orderStatus === 6" type="info" size="small">已退款</el-tag>
                  <el-tag v-else-if="row.orderStatus === 5" type="warning" size="small">已取消</el-tag>
                  <el-tag v-else-if="row.orderStatus === 4" type="success" size="small">已完成</el-tag>
                  <el-tag v-else-if="row.orderStatus === 3" type="primary" size="small">已发货</el-tag>
                  <el-tag v-else type="" size="small">已支付</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="payTime" label="支付时间" min-width="100" show-overflow-tooltip>
                <template #default="{ row }">
                  {{ formatDateTime(row.payTime) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="60" align="center">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="goToOnlineDetail(row)">查看</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无线上订单" :image-size="60" />
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card class="form-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span class="card-title">线下收银收入</span>
                <el-tag type="warning">{{ offlineTransactions.length }} 笔</el-tag>
              </div>
            </template>
            
            <div class="summary-row">
              <span>消费总金额</span>
              <span class="money">¥{{ formatMoney(offlineSummary.consumeAmount) }}</span>
            </div>
            <div class="summary-row">
              <span>充值金额</span>
              <span class="money">¥{{ formatMoney(offlineSummary.rechargeAmount) }}</span>
            </div>
            <div class="summary-row">
              <span>会员卡支付</span>
              <span class="money">¥{{ formatMoney(offlineSummary.cardAmount) }}</span>
            </div>
            <div class="summary-row">
              <span>微信支付</span>
              <span class="money">¥{{ formatMoney(offlineSummary.wechatAmount) }}</span>
            </div>

            <el-divider />

            <el-table :data="offlineTransactions" size="small" max-height="300" v-if="offlineTransactions.length" style="width: 100%">
              <el-table-column prop="transactionNo" label="流水号" min-width="120" show-overflow-tooltip />
              <el-table-column prop="transactionType" label="类型" width="60" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.transactionType === 1" type="success" size="small">充值</el-tag>
                  <el-tag v-else-if="row.transactionType === 2" type="warning" size="small">消费</el-tag>
                  <el-tag v-else type="info" size="small">其他</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="amount" label="金额" width="80" align="right">
                <template #default="{ row }">
                  ¥{{ formatMoney(row.amount) }}
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="时间" min-width="100" show-overflow-tooltip>
                <template #default="{ row }">
                  {{ formatDateTime(row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="70" align="center">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="goToOfflineDetail(row)">查看</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无线下交易" :image-size="60" />
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Shop, ShoppingCart, Money, Wallet, RefreshLeft } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const shopName = ref('')
const onlineOrders = ref([])
const offlineTransactions = ref([])

// 从路由参数获取日期范围，默认今日
const today = new Date().toISOString().split('T')[0]
const dateRange = ref([today, today])

const statistics = reactive({
  orderCount: 0,      // 订单数
  totalIncome: 0,     // 总收入（含退款）
  refundAmount: 0,    // 退款金额
  salesAmount: 0      // 营业额（排除退款）
})

const onlineSummary = computed(() => {
  const orders = onlineOrders.value
  // 排除已取消的订单，保留已退款订单用于计算销售额
  const paidOrders = orders.filter(o => o.orderStatus !== 5)
  // 销售额 = 所有已支付订单金额（包含全额退款订单）
  const salesAmount = paidOrders.reduce((sum, o) => sum + (o.payAmount || 0), 0)
  // 退款金额 = 从Refund表获取（使用statistics中的值）
  const refundAmount = statistics.refundAmount || 0
  // 总收入 = 销售额 - 退款支出
  const totalIncome = salesAmount - refundAmount
  // 有效订单（排除已取消和已退款）用于计算支付方式分布
  const validOrders = orders.filter(o => o.orderStatus !== 5 && o.orderStatus !== 6)
  return {
    salesAmount,      // 销售额（包含退款订单）
    refundAmount,     // 退款支出（从Refund表）
    totalIncome,      // 总收入 = 销售额 - 退款支出
    wechatAmount: validOrders.filter(o => o.paymentType === 1).reduce((sum, o) => sum + (o.payAmount || 0), 0),
    balanceAmount: validOrders.filter(o => o.paymentType === 2).reduce((sum, o) => sum + (o.payAmount || 0), 0)
  }
})

const offlineSummary = computed(() => {
  const txs = offlineTransactions.value
  return {
    consumeAmount: txs.filter(t => t.transactionType === 2).reduce((sum, t) => sum + (t.amount || 0), 0),
    rechargeAmount: txs.filter(t => t.transactionType === 1).reduce((sum, t) => sum + (t.amount || 0), 0),
    cardAmount: txs.filter(t => t.paymentMethod === 'CARD').reduce((sum, t) => sum + (t.amount || 0), 0),
    wechatAmount: txs.filter(t => t.paymentMethod === 'WECHAT').reduce((sum, t) => sum + (t.amount || 0), 0)
  }
})

const goBack = () => {
  router.push('/finance/shop-revenue')
}

const goToOnlineDetail = (row) => {
  router.push(`/finance/online-income/detail/${row.id}`)
}

const goToOfflineDetail = (row) => {
  router.push(`/finance/offline-cashier/detail/${row.id}`)
}

const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toFixed(2)
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 16)
}

const loadData = async () => {
  const shopId = route.params.id
  if (!shopId) return

  loading.value = true
  try {
    // 加载店铺基本信息
    const shopRes = await request.get(`/api/shops/${shopId}`)
    if (shopRes) {
      shopName.value = shopRes.shopName || `店铺${shopId}`
    }

    // 获取日期范围
    const startDate = dateRange.value?.[0] || today
    const endDate = dateRange.value?.[1] || today
    const startDateTime = new Date(startDate + ' 00:00:00')
    const endDateTime = new Date(endDate + ' 23:59:59')

    // 1. 加载线上订单列表（所有已支付的订单）
    const orderRes = await request.get('/api/order/merchant/list', {
      params: { shopId, page: 1, size: 200, payStatus: 1 }
    })
    const allOrders = orderRes?.records || []
    
    // 根据日期范围过滤订单
    onlineOrders.value = allOrders.filter(o => {
      if (!o.payTime) return false
      const payTime = new Date(o.payTime)
      return payTime >= startDateTime && payTime <= endDateTime
    })

    // 2. 加载线下交易列表
    try {
      const txRes = await request.get('/api/member-card/admin/transactions', {
        params: { shopId, page: 1, size: 200 }
      })
      const allTxs = txRes?.records || []
      // 根据日期范围过滤交易
      offlineTransactions.value = allTxs.filter(t => {
        if (!t.createdAt) return false
        const txTime = new Date(t.createdAt)
        return txTime >= startDateTime && txTime <= endDateTime
      })
    } catch (e) {
      console.log('加载线下交易列表失败:', e)
      offlineTransactions.value = []
    }

    // 3. 获取退款统计（从Refund表，按退款完成时间统计）
    try {
      const refundRes = await request.get(`/api/finance/shop-refund-stats/${shopId}`, {
        params: { startDate, endDate }
      })
      statistics.refundAmount = refundRes?.refundAmount || 0
    } catch (e) {
      console.log('加载退款统计失败:', e)
      statistics.refundAmount = 0
    }
    
    // 4. 统计计算（基于筛选后的数据）
    // 统计口径：
    // - 订单数（净）：剔除全额退款(orderStatus=6)和已取消(orderStatus=5)的订单
    // - 销售额：所有已支付订单金额（包含全额退款的订单）
    // - 退款支出：从Refund表获取（已在上面获取）
    // - 总收入：销售额 - 退款支出
    
    const orders = onlineOrders.value
    const offlineTxs = offlineTransactions.value.filter(t => t.transactionType === 2) // 消费类型
    
    // 有效订单 = 排除已取消(5)的订单，保留已退款(6)的订单用于计算销售额
    const paidOrders = orders.filter(o => o.orderStatus !== 5)
    
    // 订单数（净）= 剔除全额退款(6)和已取消(5)的订单
    const validOrders = orders.filter(o => o.orderStatus !== 5 && o.orderStatus !== 6)
    statistics.orderCount = validOrders.length + offlineTxs.length
    
    // 销售额 = 所有已支付订单金额（包含全额退款订单）+ 线下消费
    statistics.salesAmount = paidOrders.reduce((sum, o) => sum + (o.payAmount || 0), 0) +
                             offlineTxs.reduce((sum, t) => sum + (t.amount || 0), 0)
    
    // 退款支出已从后端API获取（Refund表）
    
    // 总收入 = 销售额 - 退款支出
    statistics.totalIncome = statistics.salesAmount - statistics.refundAmount

  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  // 从路由参数获取日期范围
  if (route.query.startDate && route.query.endDate) {
    dateRange.value = [route.query.startDate, route.query.endDate]
  }
  await loadData()
})
</script>

<style scoped lang="scss">
.revenue-detail-page {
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

.stat-cards {
  margin-bottom: 16px;
}

.stat-card {
  .stat-content {
    display: flex;
    align-items: center;
    padding: 10px;
  }

  .stat-icon {
    width: 50px;
    height: 50px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16px;
    
    .el-icon {
      font-size: 24px;
      color: #fff;
    }
    
    &.orders {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    &.total-income {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
    &.refund {
      background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
    }
    &.sales {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
    }
  }

  .stat-value {
    font-size: 18px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 4px;
    
    &.refund-text {
      color: #f56c6c;
    }
    &.net-text {
      color: #67c23a;
    }
  }

  .stat-label {
    font-size: 13px;
    color: #909399;
  }
}

.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
  height: 100%;
  min-height: 420px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
  }
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
  
  .money {
    font-weight: 500;
    color: #303133;
    
    &.highlight {
      color: #f56c6c;
      font-weight: 600;
    }
    &.refund-text {
      color: #f56c6c;
    }
    &.net-text {
      color: #67c23a;
      font-weight: 600;
    }
  }
}

.filter-card {
  margin-bottom: 16px;
  border-radius: 8px;
  
  .date-hint {
    margin-top: 8px;
    padding: 8px 12px;
    background: #f0f9eb;
    border-radius: 4px;
    color: #67c23a;
    font-size: 13px;
  }
}

.refund-text {
  color: #f56c6c !important;
}
</style>
