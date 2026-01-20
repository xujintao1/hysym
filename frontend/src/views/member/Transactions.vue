<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <div class="header-content">
        <h2>交易记录</h2>
        <p class="header-desc">查看会员卡的所有交易记录，包括充值、消费、退款等</p>
      </div>
    </div>

    <!-- Tab分类 -->
    <el-tabs v-model="activeTab" class="type-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="全部" name="all">
        <template #label>
          <span class="tab-label">
            <el-icon><List /></el-icon>
            全部
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="充值" name="recharge">
        <template #label>
          <span class="tab-label">
            <el-icon><Plus /></el-icon>
            充值
            <el-badge v-if="tabCounts.recharge" :value="tabCounts.recharge" class="tab-badge" />
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="消费" name="consume">
        <template #label>
          <span class="tab-label">
            <el-icon><ShoppingCart /></el-icon>
            消费
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="退款" name="refund">
        <template #label>
          <span class="tab-label">
            <el-icon><RefreshLeft /></el-icon>
            退款
          </span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <!-- 统计面板 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><DocumentCopy /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总交易数</div>
              <div class="metric-value">{{ statistics.total || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">交易总额</div>
              <div class="metric-value">¥{{ statistics.totalAmount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">今日交易</div>
              <div class="metric-value">{{ statistics.todayCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon><User /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">交易用户</div>
              <div class="metric-value">{{ statistics.userCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选器 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="用户ID">
          <el-input v-model="queryForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="卡号">
          <el-input v-model="queryForm.cardNumber" placeholder="会员卡号" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="reset">重置</el-button>
          <el-button type="success" @click="exportData">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
          <el-button @click="loadRecords">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 交易记录列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table 
        :data="records" 
        v-loading="loading"
        style="width: 100%" >
        <el-table-column prop="id" label="交易ID" width="80" />
        <el-table-column prop="transactionNo" label="交易单号" width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.transactionNo" style="font-family: monospace; font-size: 12px;">
              {{ row.transactionNo }}
            </span>
            <span v-else style="color: #c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="cardNumber" label="会员卡号" width="150" />
        <el-table-column label="交易类型" width="120" >
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.transactionType)">
              {{ getTypeText(row.transactionType, row.remark) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="交易金额" width="150" >
          <template #default="{ row }">
            <span :class="['amount', isNegativeAmount(row) ? 'negative' : 'positive']">
              {{ isNegativeAmount(row) ? '-' : '+' }}¥{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceBefore" label="交易前余额" width="120" >
          <template #default="{ row }">
            ¥{{ row.balanceBefore }}
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="交易后余额" width="120" >
          <template #default="{ row }">
            ¥{{ row.balanceAfter }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="交易说明" min-width="150" />
        <el-table-column prop="createdAt" label="交易时间" width="160" />
        <el-table-column label="操作" width="160" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button type="warning" link size="small" @click="handleEditRemark(row)">
              <el-icon><Edit /></el-icon>
              备注
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadRecords"
        @current-change="loadRecords"
        class="pagination"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="交易详情"
      width="600px"
      :close-on-click-modal="false"
      class="detail-dialog"
    >
      <div class="detail-content" v-if="currentDetail">
        <div class="detail-header" :style="{
          background: currentDetail.transactionType === 2 
            ? 'linear-gradient(135deg, #f56c6c 0%, #ff6b81 100%)' 
            : 'linear-gradient(135deg, #67c23a 0%, #95de64 100%)'
        }">
          <div class="amount-display">
            <div class="amount-label">交易金额</div>
            <div class="amount-value">
              {{ currentDetail.transactionType === 2 ? '-' : '+' }}¥{{ currentDetail.amount }}
            </div>
          </div>
          <el-tag :type="getTypeColor(currentDetail.transactionType)" size="large">
            {{ getTypeText(currentDetail.transactionType) }}
          </el-tag>
        </div>
        
        <el-divider />
        
        <div class="detail-grid">
          <div class="detail-item">
            <div class="item-label">
              <el-icon><User /></el-icon>
              用户ID
            </div>
            <div class="item-value">{{ currentDetail.userId }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Wallet /></el-icon>
              会员卡号
            </div>
            <div class="item-value">{{ currentDetail.cardNumber || '-' }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Money /></el-icon>
              交易前余额
            </div>
            <div class="item-value">¥{{ currentDetail.balanceBefore }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Money /></el-icon>
              交易后余额
            </div>
            <div class="item-value">¥{{ currentDetail.balanceAfter }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Wallet /></el-icon>
              支付方式
            </div>
            <div class="item-value">{{ currentDetail.paymentMethod || '-' }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Document /></el-icon>
              交易流水
            </div>
            <div class="item-value">{{ currentDetail.transactionNo || '-' }}</div>
          </div>
          
          <div class="detail-item" style="grid-column: 1 / -1;">
            <div class="item-label">
              <el-icon><Document /></el-icon>
              交易说明
            </div>
            <div class="item-value">{{ currentDetail.remark || '-' }}</div>
          </div>
          
          <div class="detail-item" style="grid-column: 1 / -1;">
            <div class="item-label">
              <el-icon><Clock /></el-icon>
              交易时间
            </div>
            <div class="item-value">{{ currentDetail.createdAt }}</div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 手动充值对话框 -->
    <el-dialog
      v-model="rechargeVisible"
      title="手动充值"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="rechargeForm" :rules="rechargeRules" ref="rechargeFormRef" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model="rechargeForm.userId" placeholder="请输入用户ID" type="number" />
        </el-form-item>
        <el-form-item label="充值金额" prop="amount">
          <el-input-number 
            v-model="rechargeForm.amount" 
            :min="0.01" 
            :max="100000"
            :precision="2"
            :step="100"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-select v-model="rechargeForm.paymentMethod" placeholder="请选择" style="width: 100%">
            <el-option label="微信支付" value="wechat" />
            <el-option label="支付宝" value="alipay" />
            <el-option label="现金" value="cash" />
            <el-option label="银行卡" value="bank" />
            <el-option label="系统赠送" value="gift" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input 
            v-model="rechargeForm.remark" 
            type="textarea" 
            :rows="2"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="rechargeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRecharge" :loading="rechargeLoading">
          确认充值
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Download, Refresh, DocumentCopy, Wallet, TrendCharts, User, View, Document, Clock, Money, Edit, Delete, Plus, List, ShoppingCart, RefreshLeft } from '@element-plus/icons-vue'
import { getTransactions, updateTransactionRemark, deleteTransaction, getTransactionStatistics, exportTransactions, manualRecharge } from '@/api/transaction'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const records = ref([])
const activeTab = ref('all')
const tabCounts = ref({ recharge: 0, consume: 0, refund: 0 })

const queryForm = ref({
  userId: '',
  cardNumber: '',
  dateRange: null
})

// 手动充值相关
const rechargeVisible = ref(false)
const rechargeLoading = ref(false)
const rechargeFormRef = ref(null)
const rechargeForm = reactive({
  userId: '',
  amount: 100,
  paymentMethod: 'wechat',
  remark: ''
})

const rechargeRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入充值金额', trigger: 'blur' }],
  paymentMethod: [{ required: true, message: '请选择支付方式', trigger: 'change' }]
}

const pagination = ref({
  page: 1,
  size: 20,
  total: 0
})

const statistics = ref({
  total: 0,
  totalAmount: 0,
  todayCount: 0,
  userCount: 0
})

const detailVisible = ref(false)
const currentDetail = ref(null)

// Tab切换
const handleTabChange = (tab) => {
  pagination.value.page = 1
  loadRecords()
}

// 手动充值
const handleManualRecharge = () => {
  Object.assign(rechargeForm, {
    userId: '',
    amount: 100,
    paymentMethod: 'wechat',
    remark: ''
  })
  rechargeVisible.value = true
}

const submitRecharge = () => {
  rechargeFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    rechargeLoading.value = true
    try {
      await manualRecharge(rechargeForm)
      ElMessage.success('充值成功')
      rechargeVisible.value = false
      loadRecords()
    } catch (error) {
      ElMessage.error('充值失败: ' + (error.message || '未知错误'))
    } finally {
      rechargeLoading.value = false
    }
  })
}

const loadRecords = async () => {
  loading.value = true
  try {
    // 根据Tab决定交易类型
    const transactionType = activeTab.value === 'recharge' ? 1 : 
                            activeTab.value === 'consume' ? 2 : 
                            activeTab.value === 'refund' ? 3 : null
    
    const res = await getTransactions({
      page: pagination.value.page,
      size: pagination.value.size,
      userId: queryForm.value.userId,
      cardNumber: queryForm.value.cardNumber,
      startDate: queryForm.value.dateRange?.[0],
      endDate: queryForm.value.dateRange?.[1],
      transactionType
    })
    
    // request.js拦截器已经处理了code=200的情况，直接返回data
    // res就是MyBatis-Plus的Page对象：{records: [...], total: 5, current: 1, ...}
    if (res && res.records !== undefined) {
      records.value = res.records || []
      pagination.value.total = res.total || 0
      loadStatistics()
    } else {
      records.value = []
      pagination.value.total = 0
    }
  } catch (error) {
    console.error('加载交易记录失败:', error)
    ElMessage.error('加载失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const search = () => {
  pagination.value.page = 1
  loadRecords()
}

const reset = () => {
  queryForm.value = {
    userId: '',
    cardNumber: '',
    dateRange: null
  }
  activeTab.value = 'all'
  search()
}

const getTypeColor = (type) => {
// 后端存储的是数字 1=充值 2=消费, 3=退款
const colors = { 
1: 'success',   // 充值
2: 'warning',   // 消费
3: 'info',      // 退款
4: 'danger',    // 冻结
5: 'success',   // 解冻
6: 'info'       // 过期
}
return colors[type] || 'info'
}

const getTypeText = (type, remark = '') => {
  // 后端存储的是数字 1=充值 2=消费, 3=退款
  const texts = { 
    1: '充值',
    2: '消费',
    4: '冻结',
    5: '解冻',
    6: '过期'
  }
  
  // 退款类型需要细分
  if (type === 3) {
    if (remark && (remark.includes('订单退款') || remark.includes('ORD'))) {
      return '订单退款'
    } else if (remark && (remark.includes('退款申请') || remark.includes('充值金额错误') || remark.includes('余额退款'))) {
      return '余额退款'
    }
    return '退款'
  }
  
  return texts[type] || '未知'
}

// 判断是否是负数金额（余额减少）
const isNegativeAmount = (row) => {
  // 消费：余额减少
  if (row.transactionType === 2) return true
  // 会员卡余额退款到微信：余额减少
  if (row.transactionType === 3) {
    const remark = row.remark || ''
    if (remark.includes('退款申请') || remark.includes('充值金额错误') || remark.includes('余额退款')) {
      return true
    }
  }
  // 冻结：余额减少
  if (row.transactionType === 4) return true
  return false
}

// 查看详情 - 跳转到详情页
const viewDetail = (row) => {
  router.push(`/user/transactions/${row.id}`)
}

const exportData = async () => {
  try {
    const params = {
      userId: queryForm.value.userId,
      transactionType: queryForm.value.transactionType === 'recharge' ? 1 : 
                       queryForm.value.transactionType === 'consume' ? 2 : 
                       queryForm.value.transactionType === 'refund' ? 3 : null
    }
    const response = await exportTransactions(params)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `交易记录_${new Date().getTime()}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
    console.error(error)
  }
}

// 编辑备注
const handleEditRemark = (row) => {
  ElMessageBox.prompt('请输入备注信息', '编辑备注', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputValue: row.remark || '',
    inputType: 'textarea'
  }).then(async ({ value }) => {
    try {
      await updateTransactionRemark(row.id, value || '')
      ElMessage.success('备注更新成功')
      loadRecords()
    } catch (error) {
      ElMessage.error('更新失败: ' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

// 删除交易记录
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确认删除该交易记录吗？此操作不可恢复！`,
    '删除确认',
    {
      type: 'warning',
      confirmButtonText: '确认删除',
      cancelButtonText: '取消'
    }
  ).then(async () => {
    try {
      await deleteTransaction(row.id)
      ElMessage.success('删除成功')
      loadRecords()
    } catch (error) {
      ElMessage.error('删除失败: ' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

const loadStatistics = async () => {
  try {
    const transactionType = activeTab.value === 'recharge' ? 1 : 
                            activeTab.value === 'consume' ? 2 : 
                            activeTab.value === 'refund' ? 3 : null
    const params = {
      userId: queryForm.value.userId,
      transactionType
    }
    const data = await getTransactionStatistics(params)
    if (data) {
      statistics.value = {
        total: data.total || 0,
        totalAmount: data.totalAmount || 0,
        todayCount: data.todayCount || 0,
        userCount: data.userCount || 0
      }
      // 更新Tab计数
      tabCounts.value = {
        recharge: data.rechargeCount || 0,
        consume: data.consumeCount || 0,
        refund: data.refundCount || 0
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  // 支持从URL参数跳转（如从会员卡管理跳转）
  const { userId, type } = route.query
  if (userId) queryForm.value.userId = userId
  if (type) activeTab.value = type
  
  loadStatistics()
  loadRecords()
})
</script>

<style scoped>
.transactions-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e4e7ed;
}

.header-left {
  flex: 1;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.title-icon {
  color: #667eea;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

/* Tab样式 */
.type-tabs {
  margin-bottom: 20px;
}

.type-tabs :deep(.el-tabs__header) {
  margin: 0;
  background: #fff;
  border-radius: 12px;
  padding: 12px;
}

.type-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.type-tabs :deep(.el-tabs__item) {
  padding: 18px 36px;
  height: auto;
  line-height: 1.5;
  border-radius: 8px;
  transition: all 0.3s;
  font-size: 15px;
  min-width: 110px;
  text-align: center;
}

.type-tabs :deep(.el-tabs__item.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.tab-badge {
  margin-left: 4px;
}

/* 统计卡片 - 统一标准样式 */
.metrics-row {
  margin-bottom: 20px;
}

.metric-card {
  border-radius: 12px;
  transition: all 0.3s;
  border: none;
}

.metric-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.metric-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.metric-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.metric-icon .el-icon {
  font-size: 32px;
  color: white;
}

.metric-info {
  flex: 1;
}

.metric-label {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 8px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  color: #2c3e50;
}

/* 筛选卡片样式 */
.filter-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.filter-card :deep(.el-form-item) {
  margin-bottom: 0;
}

/* 表格卡片样式 */
.table-card {
  border-radius: 12px;
}

.table-card :deep(.el-table) {
  border-radius: 8px;
  font-size: 14px;
}

.table-card :deep(.el-table th .cell) {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
}

.table-card :deep(.el-table td .cell) {
  font-size: 14px;
  color: #333;
}

.table-card :deep(.el-table__header) {
  font-weight: 600;
}

.table-card :deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}

/* 金额样式 */
.amount {
  font-weight: bold;
  font-size: 16px;
}

.amount.positive {
  color: #67c23a;
}

.amount.negative {
  color: #f56c6c;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 详情对话框样式 */
.detail-content {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  color: white;
  margin-bottom: 20px;
}

.amount-display {
  flex: 1;
}

.amount-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.amount-value {
  font-size: 36px;
  font-weight: bold;
  font-family: 'Arial Black', sans-serif;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  padding: 10px 0;
}

.detail-item {
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.detail-item:hover {
  background: #e9ecef;
  transform: translateY(-2px);
}

.item-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #6c757d;
  margin-bottom: 8px;
}

.item-label .el-icon {
  font-size: 16px;
  color: #67c23a;
}

.item-value {
  font-size: 15px;
  color: #212529;
  font-weight: 500;
  word-break: break-all;
}

:deep(.detail-dialog) {
  border-radius: 16px;
}

:deep(.detail-dialog .el-dialog__header) {
  padding: 20px 24px;
  background: linear-gradient(to right, #f8f9fa, #ffffff);
  border-bottom: 1px solid #e9ecef;
}

:deep(.detail-dialog .el-dialog__body) {
  padding: 24px;
}

:deep(.detail-dialog .el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid #e9ecef;
}

/* 按钮样式优化 */
.el-button + .el-button {
  margin-left: 10px;
}
</style>
