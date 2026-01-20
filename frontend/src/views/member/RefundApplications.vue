<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>退款申请</h2>
      <p class="header-desc">管理会员卡退款申请，支持审核和处理退款</p>
    </div>

    <!-- 统计面板 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">待审核</div>
              <div class="metric-value">{{ statistics.pendingCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已通过</div>
              <div class="metric-value">{{ statistics.approvedCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已拒绝</div>
              <div class="metric-value">{{ statistics.rejectedCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon><Money /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">退款总额</div>
              <div class="metric-value">¥{{ statistics.totalAmount || 0 }}</div>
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
        <el-form-item label="申请状态">
          <el-select v-model="queryForm.status" placeholder="请选择" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="审核拒绝" :value="2" />
            <el-option label="已退款" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="reset">重置</el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增退款
          </el-button>
          <el-button type="info" @click="exportData">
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

    <!-- 退款申请列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table 
        :data="records" 
        v-loading="loading"
        style="width: 100%" >
        <el-table-column prop="id" label="申请ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="userName" label="用户名" min-width="120" />
        <el-table-column prop="cardNumber" label="会员卡号" width="150" />
        <el-table-column prop="refundAmount" label="退款金额" width="120" >
          <template #default="{ row }">
            <span class="amount">¥{{ row.refundAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="退款原因" min-width="200" />
        <el-table-column label="申请状态" width="120" >
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="申请时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" >
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0" 
              type="success" 
              size="small" 
              @click="approveRefund(row)">
              通过
            </el-button>
            <el-button 
              v-if="row.status === 0" 
              type="danger" 
              size="small" 
              @click="rejectRefund(row)">
              拒绝
            </el-button>
            <el-button type="primary" size="small" @click="viewDetail(row)">
              详情
            </el-button>
            <el-button 
              v-if="row.status === 2" 
              type="danger" 
              size="small" 
              @click="deleteRecord(row)">
              删除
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
      title="退款申请详情"
      width="600px"
      :close-on-click-modal="false"
      class="detail-dialog"
    >
      <div class="detail-content" v-if="currentDetail">
        <div class="detail-header">
          <div class="amount-display">
            <div class="amount-label">退款金额</div>
            <div class="amount-value">¥{{ currentDetail.refundAmount }}</div>
          </div>
          <el-tag :type="getStatusType(currentDetail.status)" size="large">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </div>
        
        <el-divider />
        
        <div class="detail-grid">
          <div class="detail-item">
            <div class="item-label">
              <el-icon><User /></el-icon>
              申请人
            </div>
            <div class="item-value">{{ currentDetail.userName || '未知' }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Wallet /></el-icon>
              会员卡号
            </div>
            <div class="item-value">{{ currentDetail.cardNumber }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Money /></el-icon>
              退款前余额
            </div>
            <div class="item-value">¥{{ currentDetail.balanceBefore }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Clock /></el-icon>
              申请时间
            </div>
            <div class="item-value">{{ currentDetail.createdAt }}</div>
          </div>
          
          <div class="detail-item" style="grid-column: 1 / -1;">
            <div class="item-label">
              <el-icon><Document /></el-icon>
              退款原因
            </div>
            <div class="item-value">{{ currentDetail.reason }}</div>
          </div>
          
          <div class="detail-item" v-if="currentDetail.processRemark" style="grid-column: 1 / -1;">
            <div class="item-label">
              <el-icon><Document /></el-icon>
              审核意见
            </div>
            <div class="item-value">{{ currentDetail.processRemark }}</div>
          </div>
          
          <div class="detail-item" v-if="currentDetail.processedAt" style="grid-column: 1 / -1;">
            <div class="item-label">
              <el-icon><Clock /></el-icon>
              处理时间
            </div>
            <div class="item-value">{{ currentDetail.processedAt }}</div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增退款申请对话框 -->
    <el-dialog
      v-model="addVisible"
      title="新增退款申请"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model="addForm.userId" placeholder="请输入用户ID" type="number" />
        </el-form-item>
        <el-form-item label="会员卡号" prop="cardNumber">
          <el-input v-model="addForm.cardNumber" placeholder="请输入会员卡号" />
        </el-form-item>
        <el-form-item label="退款金额" prop="refundAmount">
          <el-input-number 
            v-model="addForm.refundAmount" 
            :min="0.01" 
            :precision="2"
            :step="100"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="退款原因" prop="reason">
          <el-input 
            v-model="addForm.reason" 
            type="textarea" 
            :rows="3"
            placeholder="请输入退款原因"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddSubmit" :loading="addLoading">
          提交申请
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Download, Refresh, Clock, CircleCheck, CircleClose, Money, User, Wallet, Document, Delete, Plus } from '@element-plus/icons-vue'
import { getRefundApplications, auditRefundApplication, deleteRefundApplication, createRefundApplication, getRefundApplicationStatistics, exportRefundApplications } from '@/api/memberCard'
import { useRouter } from 'vue-router'

const router = useRouter()
const loading = ref(false)

// 新增退款申请
const addVisible = ref(false)
const addFormRef = ref(null)
const addLoading = ref(false)

const addForm = reactive({
  userId: '',
  cardNumber: '',
  refundAmount: 100,
  reason: ''
})

const addRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  cardNumber: [{ required: true, message: '请输入会员卡号', trigger: 'blur' }],
  refundAmount: [{ required: true, message: '请输入退款金额', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入退款原因', trigger: 'blur' }]
}

const handleAdd = () => {
  Object.assign(addForm, {
    userId: '',
    cardNumber: '',
    refundAmount: 100,
    reason: ''
  })
  addVisible.value = true
}

const handleAddSubmit = () => {
  addFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    addLoading.value = true
    try {
      await createRefundApplication(addForm)
      ElMessage.success('退款申请已提交')
      addVisible.value = false
      loadRecords()
    } catch (error) {
      ElMessage.error('提交失败: ' + (error.message || '未知错误'))
    } finally {
      addLoading.value = false
    }
  })
}
const records = ref([])
const queryForm = ref({
  userId: '',
  status: null
})

const pagination = ref({
  page: 1,
  size: 20,
  total: 0
})

const statistics = ref({
  totalCount: 0,
  pendingCount: 0,
  approvedCount: 0,
  rejectedCount: 0,
  totalAmount: 0
})

const detailVisible = ref(false)
const currentDetail = ref(null)

const loadRecords = async () => {
  loading.value = true
  try {
    console.log('🔍 开始加载退款申请数据..')
    console.log('📋 请求参数:', {
      page: pagination.value.page,
      size: pagination.value.size,
      status: queryForm.value.status,
      userId: queryForm.value.userId
    })
    
    const res = await getRefundApplications({
      page: pagination.value.page,
      size: pagination.value.size,
      status: queryForm.value.status,
      userId: queryForm.value.userId
    })
    
    console.log('📥 API响应:', res)
    console.log('📊 响应数据结构:', {
      hasRecords: !!res.records,
      recordsLength: res.records ? res.records.length : 0,
      total: res.total,
      dataKeys: Object.keys(res)
    })
    
    // request.js拦截器已经处理了code=200的情况，直接返回data
    // 所以res就是MyBatis-Plus的Page对象：{records: [...], total: 5, current: 1, ...}
    if (res && res.records !== undefined) {
      console.log('数据解析成功')
      console.log('📝 records:', res.records)
      console.log('🔢 total:', res.total)
      
      records.value = res.records || []
      pagination.value.total = res.total || 0
      loadStatistics()
      
      console.log('最终显示记录数:', records.value.length)
    } else {
      console.warn('⚠️ 响应格式不正确或无数据')
      records.value = []
      pagination.value.total = 0
    }
  } catch (error) {
    console.error('加载退款申请失败', error)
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
    status: null
  }
  search()
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '审核通过', 2: '审核拒绝', 3: '已退款' }
  return texts[status] || '未知'
}

const approveRefund = (row) => {
  ElMessageBox.confirm(
    `确认通过用户 ${row.userName || row.userId} 的退款申请吗？退款金额：¥${row.refundAmount}`,
    '审核通过',
    {
      type: 'warning',
      confirmButtonText: '确认通过',
      cancelButtonText: '取消'
    }
  ).then(async () => {
    try {
      // request.js拦截器已经处理了code=200的情况，成功时直接返回data
      await auditRefundApplication({
        id: row.id,
        status: 1,  // 1-通过
        processRemark: '审核通过'
      })
      
      ElMessage.success('审核通过，退款已处理')
      loadRecords()
    } catch (error) {
      console.error('审核失败:', error)
      let errorMsg = '审核失败'
      if (error.response?.data?.message) {
        errorMsg = error.response.data.message
      } else if (error.message) {
        errorMsg = error.message
      }
      ElMessage.error(errorMsg)
    }
  }).catch(() => {
    // 用户取消操作
  })
}

const rejectRefund = (row) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝退款申请', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入拒绝原因',
    inputType: 'textarea'
  }).then(async ({ value }) => {
    if (!value || !value.trim()) {
      ElMessage.warning('请输入拒绝原因')
      return
    }
    
    try {
      // request.js拦截器已经处理了code=200的情况，成功时直接返回data
      await auditRefundApplication({
        id: row.id,
        status: 2,  // 2-拒绝
        processRemark: value.trim()
      })
      
      ElMessage.success('已拒绝该退款申请')
      loadRecords()
    } catch (error) {
      console.error('拒绝失败:', error)
      // 提取后端返回的具体错误信息
      let errorMsg = '操作失败'
      if (error.response?.data?.message) {
        errorMsg = error.response.data.message
      } else if (error.message) {
        errorMsg = error.message
      }
      ElMessage.error(errorMsg)
    }
  }).catch(() => {
    // 用户取消操作
  })
}

const exportData = async () => {
  try {
    const response = await exportRefundApplications(queryForm.value)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `退款申请_${new Date().getTime()}.xlsx`)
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

const loadStatistics = async () => {
  try {
    const data = await getRefundApplicationStatistics()
    if (data) {
      statistics.value = {
        pendingCount: data.pendingCount || 0,
        approvedCount: data.approvedCount || 0,
        rejectedCount: data.rejectedCount || 0,
        totalAmount: data.totalRefundAmount || 0
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 查看详情 - 跳转到详情页
const viewDetail = (row) => {
  router.push(`/user/refund-applications/${row.id}`)
}

const deleteRecord = (row) => {
  ElMessageBox.confirm(
    `确认删除该退款申请记录吗？此操作不可恢复！`,
    '删除确认',
    {
      type: 'warning',
      confirmButtonText: '确认删除',
      cancelButtonText: '取消'
    }
  ).then(async () => {
    try {
      await deleteRefundApplication(row.id)
      ElMessage.success('删除成功')
      loadRecords()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败: ' + (error.message || '未知错误'))
    }
  }).catch(() => {
    // 用户取消
  })
}

onMounted(() => {
  loadStatistics()
  loadRecords()
})
</script>

<style scoped>
.refund-applications-container {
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
}

.table-card :deep(.el-table__header) {
  font-weight: 600;
}

.table-card :deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}

/* 金额样式 */
.amount {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
  color: #667eea;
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
