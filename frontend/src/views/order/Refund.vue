<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>退款管理</h2>
      <p class="header-desc">管理订单退款申请和审核</p>
    </div>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 统计卡片 -->
      <div class="stats-row">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stats-card pending-card">
              <div class="stats-content">
                <div class="stats-icon">📝</div>
                <div class="stats-info">
                  <div class="stats-number">{{ refundStats.pendingCount }}</div>
                  <div class="stats-label">待审核</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stats-card approved-card">
              <div class="stats-content">
                <div class="stats-icon">✅</div>
                <div class="stats-info">
                  <div class="stats-number">{{ refundStats.approvedCount }}</div>
                  <div class="stats-label">已同意</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stats-card rejected-card">
              <div class="stats-content">
                <div class="stats-icon">❌</div>
                <div class="stats-info">
                  <div class="stats-number">{{ refundStats.rejectedCount }}</div>
                  <div class="stats-label">已拒绝</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stats-card amount-card">
              <div class="stats-content">
                <div class="stats-icon">💰</div>
                <div class="stats-info">
                  <div class="stats-number">¥{{ refundStats.totalAmount }}</div>
                  <div class="stats-label">退款总额</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 搜索筛选区域 -->
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-input
              v-model="searchForm.refundNo"
              placeholder="退款单号"
              clearable
            />
          </el-col>
          <el-col :span="5">
            <el-input
              v-model="searchForm.orderNo"
              placeholder="订单号"
              clearable
            />
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.status"
              placeholder="退款状态"
              clearable
            >
              <el-option label="待审核" :value="1" />
              <el-option label="已同意" :value="2" />
              <el-option label="已拒绝" :value="3" />
              <el-option label="已退款" :value="4" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-col>
          <el-col :span="4">
            <el-button type="primary" @click="handleSearch" :icon="Search">
              搜索
            </el-button>
            <el-button @click="handleReset" :icon="Refresh">
              重置
            </el-button>
          </el-col>
        </el-row>
        <!-- 手动创建退款按钮（已注释）
        <el-row style="margin-top: 16px">
          <el-col :span="24">
            <el-button type="success" @click="showManualRefundDialog" :icon="Plus">
              手动创建退款
            </el-button>
            <el-button type="info" @click="handleExport" :icon="Download">
              导出
            </el-button>
            <el-tag type="info" style="margin-left: 10px">
              用于已完成订单的线下退货处理
            </el-tag>
          </el-col>
        </el-row>
        -->
      </div>

      <!-- 快捷筛选标签 -->
      <div class="filter-tags">
        <el-tag
          :type="currentStatus === null ? 'primary' : 'info'"
          @click="handleStatusFilter(null)"
          style="cursor: pointer; margin-right: 10px"
        >
          全部 ({{ refundStats.totalCount }})
        </el-tag>
        <el-tag
          :type="currentStatus === 1 ? 'warning' : ''"
          @click="handleStatusFilter(1)"
          style="cursor: pointer; margin-right: 10px"
        >
          待审核({{ refundStats.pendingCount }})
        </el-tag>
        <el-tag
          :type="currentStatus === 2 ? 'success' : ''"
          @click="handleStatusFilter(2)"
          style="cursor: pointer; margin-right: 10px"
        >
          已同意({{ refundStats.approvedCount }})
        </el-tag>
        <el-tag
          :type="currentStatus === 3 ? 'danger' : ''"
          @click="handleStatusFilter(3)"
          style="cursor: pointer"
        >
          已拒绝({{ refundStats.rejectedCount }})
        </el-tag>
      </div>

      <!-- 表格区域 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        style="width: 100%" border
      >
        <el-table-column prop="refundNo" label="退款单号" width="180" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column label="支付订单号" width="200" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.paymentNo" style="font-family: monospace; font-size: 12px;">
              {{ scope.row.paymentNo }}
            </span>
            <span v-else style="color: #c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="shopName" label="所属店铺" width="120" show-overflow-tooltip />
        <el-table-column label="店铺位置" width="120" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.shopAddress || scope.row.address || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户ID" width="90" />
        <el-table-column label="退款金额" width="120" align="right">
          <template #default="scope">
            <span class="refund-amount">¥{{ scope.row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="退款原因" min-width="150">
          <template #default="scope">
            <el-tooltip :content="scope.row.reason" placement="top">
              <span class="reason-text">{{ scope.row.reason }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right" >
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row)">
              详情
            </el-button>
            <el-button
              v-if="scope.row.status === 1"
              size="small"
              type="primary"
              @click="handleAudit(scope.row)"
            >
              审核
            </el-button>
            <el-button
              v-if="scope.row.status === 3"
              size="small"
              type="info"
              disabled
            >
              已拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 退款详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="退款详情"
      width="700px"
      destroy-on-close
    >
      <div v-if="refundDetail" class="refund-detail-content">
        <el-descriptions :column="2" >
          <el-descriptions-item label="退款单号">{{ refundDetail.refundNo }}</el-descriptions-item>
          <el-descriptions-item label="订单号">{{ refundDetail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ refundDetail.userId }}</el-descriptions-item>
          <el-descriptions-item label="退款金额">
            <span class="refund-amount">¥{{ refundDetail.amount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="退款状态">
            <el-tag :type="getStatusType(refundDetail.status)">
              {{ getStatusText(refundDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="退款方式" v-if="refundDetail.refundMethod">
            {{ refundDetail.refundMethod === 1 ? '原路退回' : '退到余额' }}
          </el-descriptions-item>
          <el-descriptions-item label="退款原因" span="2">
            {{ refundDetail.reason }}
          </el-descriptions-item>
          <el-descriptions-item label="申请时间" span="2">
            {{ refundDetail.createTime }}
          </el-descriptions-item>
          <el-descriptions-item
            v-if="refundDetail.auditRemark"
            label="审核备注"
            span="2"
          >
            {{ refundDetail.auditRemark }}
          </el-descriptions-item>
          <el-descriptions-item
            v-if="refundDetail.auditTime"
            label="审核时间"
            span="2"
          >
            {{ refundDetail.auditTime }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 退款凭证图片 -->
        <div v-if="refundDetail.refundImages && refundDetail.refundImages.length > 0" class="refund-images">
          <div class="section-title">退款凭证</div>
          <el-image
            v-for="(img, index) in refundDetail.refundImages"
            :key="index"
            :src="img"
            :preview-src-list="refundDetail.refundImages"
            :initial-index="index"
            fit="cover"
            style="width: 100px; height: 100px; margin-right: 10px; cursor: pointer;"
            :z-index="3000"
            preview-teleported
            hide-on-click-modal
          />
        </div>
      </div>
    </el-dialog>

    <!-- 退款审核对话框 -->
    <RefundAuditDialog
      v-model="auditDialogVisible"
      :refund-data="currentRefund"
      @success="handleAuditSuccess"
    />

    <!-- 手动创建退款对话框 -->
    <el-dialog
      v-model="manualRefundDialogVisible"
      title="手动创建退款"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="manualRefundFormRef"
        :model="manualRefundForm"
        :rules="manualRefundRules"
        label-width="100px"
      >
        <el-form-item label="订单号" prop="orderNo">
          <el-input
            v-model="manualRefundForm.orderNo"
            placeholder="请输入订单号"
            @blur="handleOrderNoBlur"
          >
            <template #append>
              <el-button @click="fetchOrderInfo" :loading="fetchingOrder">查询</el-button>
            </template>
          </el-input>
        </el-form-item>

        <!-- 订单信息预览 -->
        <div v-if="orderInfo" class="order-info-preview">
          <el-alert 
            :type="orderInfo.orderStatus === 5 ? 'warning' : orderInfo.orderStatus === 4 ? 'info' : 'success'" 
            :closable="false" 
            style="margin-bottom: 16px"
          >
            <div><strong>用户ID:</strong> {{ orderInfo.userId }}</div>
            <div><strong>订单金额:</strong> ¥{{ orderInfo.actualAmount }}</div>
            <div><strong>订单状态:</strong> {{ orderInfo.statusText }}</div>
            <div v-if="orderInfo.orderStatus === 5" style="color: #E6A23C; margin-top: 8px;">
              <el-icon><WarningFilled /></el-icon>
              <strong>警告：该订单已取消！</strong>
            </div>
            <div v-if="orderInfo.orderStatus === 6" style="color: #909399; margin-top: 8px;">
              <el-icon><WarningFilled /></el-icon>
              <strong>警告：该订单已退款，请勿重复操作！</strong>
            </div>
            <div v-if="orderInfo.orderStatus === 4" style="color: #909399; margin-top: 8px;">
              <el-icon><InfoFilled /></el-icon>
              <strong>提示：该订单已完成，请确认是否需要退款！</strong>
            </div>
          </el-alert>
        </div>

        <el-form-item label="退款金额" prop="amount">
          <el-input-number
            v-model="manualRefundForm.amount"
            :precision="2"
            :step="0.01"
            :min="0.01"
            :max="orderInfo ? orderInfo.actualAmount : 99999"
            placeholder="请输入退款金额"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="退款原因" prop="reason">
          <el-input
            v-model="manualRefundForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入退款原因（线下退货原因）"
          />
        </el-form-item>

        <el-form-item label="退款方式" prop="refundMethod">
          <el-radio-group v-model="manualRefundForm.refundMethod">
            <el-radio :label="2">退到余额（推荐）</el-radio>
            <el-radio :label="1">原路退回</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="审核备注">
          <el-input
            v-model="manualRefundForm.auditRemark"
            type="textarea"
            :rows="2"
            placeholder="可选：管理员备注"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="manualRefundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleManualRefundSubmit" :loading="submittingRefund">
          确认创建并立即退款
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, WarningFilled, InfoFilled, Download } from '@element-plus/icons-vue'
import { getRefundList, getRefundDetail, getRefundStats, createManualRefund, exportRefunds } from '@/api/refund'
import { getOrderDetailByNo } from '@/api/order'
import RefundAuditDialog from '@/components/RefundAuditDialog.vue'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const refundDetail = ref(null)
const auditDialogVisible = ref(false)
const currentRefund = ref({})
const currentStatus = ref(null)

// 手动创建退款
const manualRefundDialogVisible = ref(false)
const manualRefundFormRef = ref(null)
const fetchingOrder = ref(false)
const submittingRefund = ref(false)
const orderInfo = ref(null)
const manualRefundForm = reactive({
  orderNo: '',
  amount: null,
  reason: '',
  refundMethod: 2,
  auditRemark: ''
})
const manualRefundRules = {
  orderNo: [
    { required: true, message: '请输入订单号', trigger: 'blur' }
  ],
  amount: [
    { required: true, message: '请输入退款金额', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请输入退款原因', trigger: 'blur' },
    { min: 5, message: '退款原因至少 5 个字', trigger: 'blur' }
  ],
  refundMethod: [
    { required: true, message: '请选择退款方式', trigger: 'change' }
  ]
}

// 退款统计
const refundStats = ref({
  totalCount: 0,
  pendingCount: 0,
  approvedCount: 0,
  rejectedCount: 0,
  totalAmount: 0
})

// 搜索表单
const searchForm = reactive({
  refundNo: '',
  orderNo: '',
  status: null,
  dateRange: null
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    1: 'warning',   // 待审核
    2: 'success',   // 已同意
    3: 'danger',    // 已拒绝
    4: 'success'    // 已退款
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    1: '待审核',
    2: '已同意',
    3: '已拒绝',
    4: '已退款'
  }
  return texts[status] || '未知'
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      refundNo: searchForm.refundNo || undefined,
      orderNo: searchForm.orderNo || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined,
      startDate: searchForm.dateRange?.[0],
      endDate: searchForm.dateRange?.[1]
    }

    const response = await getRefundList(params)
    if (response && response.records) {
      tableData.value = response.records
      pagination.total = response.total
    }
  } catch (error) {
    console.error('加载退款数据失败', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const response = await getRefundStats()
    if (response) {
      // 后端返回字段: agreedCount, refusedCount, completedCount
      refundStats.value = {
        totalCount: response.totalCount || 0,
        pendingCount: response.pendingCount || 0,
        approvedCount: response.agreedCount || 0,  // 已同意
        rejectedCount: response.refusedCount || 0, // 已拒绝
        totalAmount: response.totalAmount || 0
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    refundNo: '',
    orderNo: '',
    status: null,
    dateRange: null
  })
  currentStatus.value = null
  handleSearch()
}

// 状态快捷筛选
const handleStatusFilter = (status) => {
  currentStatus.value = status
  searchForm.status = status
  handleSearch()
}

// 导出退款记录
const handleExport = async () => {
  try {
    const params = {
      refundNo: searchForm.refundNo || undefined,
      orderNo: searchForm.orderNo || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined,
      startDate: searchForm.dateRange?.[0],
      endDate: searchForm.dateRange?.[1]
    }
    
    const blob = await exportRefunds(params)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `退款记录_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请重试')
  }
}

// 查看详情 - 跳转到详情页
const handleViewDetail = (row) => {
  router.push(`/order/refund/detail/${row.id}`)
}

// 审核 - 跳转到详情页进行审核
const handleAudit = (row) => {
  router.push(`/order/refund/detail/${row.id}`)
}

// 审核成功回调
const handleAuditSuccess = () => {
  auditDialogVisible.value = false
  loadData()
  loadStats()
}

// 显示手动创建退款对话框
const showManualRefundDialog = () => {
  // 重置表单
  Object.assign(manualRefundForm, {
    orderNo: '',
    amount: null,
    reason: '',
    refundMethod: 2,
    auditRemark: ''
  })
  orderInfo.value = null
  manualRefundDialogVisible.value = true
}

// 订单号失焦时自动查询
const handleOrderNoBlur = () => {
  if (manualRefundForm.orderNo && manualRefundForm.orderNo.trim()) {
    fetchOrderInfo()
  }
}

// 查询订单信息
const fetchOrderInfo = async () => {
  if (!manualRefundForm.orderNo || !manualRefundForm.orderNo.trim()) {
    ElMessage.warning('请输入订单号')
    return
  }

  fetchingOrder.value = true
  try {
    // 根据订单号查询订单
    const response = await getOrderDetailByNo(manualRefundForm.orderNo.trim())
    if (response) {
      orderInfo.value = response
      // 自动填充退款金额
      if (!manualRefundForm.amount) {
        manualRefundForm.amount = response.actualAmount || response.payAmount
      }
      
      // 检查订单状态
      if (response.orderStatus === 6) {
        ElMessage.warning('该订单已退款，请勿重复操作')
      } else if (response.orderStatus === 5) {
        ElMessage.warning('该订单已取消')
      } else if (response.orderStatus === 4) {
        ElMessage.warning('该订单已完成，请确认是否需要退款')
      } else {
        ElMessage.success('订单信息加载成功')
      }
    }
  } catch (error) {
    console.error('查询订单失败:', error)
    ElMessage.error(error.message || '查询订单失败')
    orderInfo.value = null
  } finally {
    fetchingOrder.value = false
  }
}

// 提交手动退款
const handleManualRefundSubmit = async () => {
  if (!manualRefundFormRef.value) return

  const valid = await manualRefundFormRef.value.validate()
  if (!valid) return

  if (!orderInfo.value) {
    ElMessage.warning('请先查询订单信息')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认为订单 ${manualRefundForm.orderNo} 创建退款并立即处理吗？<br/>
      退款金额：¥${manualRefundForm.amount}<br/>
      退款方式：${manualRefundForm.refundMethod === 2 ? '退到余额' : '原路退回'}<br/>
      <br/><strong>此操作将直接执行退款，请仔细核对！</strong>`,
      '确认退款',
      {
        confirmButtonText: '确认退款',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: true
      }
    )

    submittingRefund.value = true
    const params = {
      orderNo: manualRefundForm.orderNo,
      userId: orderInfo.value.userId,
      amount: manualRefundForm.amount,
      reason: manualRefundForm.reason,
      refundMethod: manualRefundForm.refundMethod,
      auditRemark: manualRefundForm.auditRemark || '管理员手动创建退款（线下退货）'
    }

    await createManualRefund(params)

    ElMessage.success('退款创建成功并已完成')
    manualRefundDialogVisible.value = false
    loadData()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('创建退款失败', error)
      ElMessage.error(error.message || '创建退款失败')
    }
  } finally {
    submittingRefund.value = false
  }
}

// 分页变化
const handleSizeChange = (size) => {
  pagination.size = size
  loadData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadData()
}

onMounted(() => {
  loadData()
  loadStats()
})
</script>

<style scoped>
.refund-page {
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

.refund-container {
  padding: 0;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  border-radius: 12px;
  transition: all 0.3s ease;
  border: none;
  overflow: hidden;
}

.stats-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stats-content {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stats-icon {
  font-size: 48px;
  margin-right: 16px;
}

.stats-info {
  flex: 1;
}

.stats-number {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 4px;
}

.stats-label {
  font-size: 14px;
  color: #909399;
}

.pending-card .stats-number {
  color: #E6A23C;
}

.approved-card .stats-number {
  color: #67C23A;
}

.rejected-card .stats-number {
  color: #F56C6C;
}

.amount-card .stats-number {
  color: #409EFF;
}

/* 搜索区域 */
.search-section {
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
}

/* 筛选标签 */
.filter-tags {
  margin-bottom: 20px;
}

/* 退款金额 */
.refund-amount {
  color: #F56C6C;
  font-weight: 600;
  font-size: 16px;
}

/* 原因文本省略 */
.reason-text {
  display: inline-block;
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 退款详情 */
.refund-detail-content {
  padding: 10px 0;
}

.refund-images {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}
</style>
