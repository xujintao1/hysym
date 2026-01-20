<template>
  <div class="recharge-records-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">充值记录</h2>
      <p class="page-description">查看会员卡充值记录，支持手动充值和记录管理</p>
    </div>

    <!-- 统计面板 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总充值次数</div>
              <div class="metric-value">{{ statistics.totalCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><Money /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总充值金额</div>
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
              <div class="metric-label">今日充值</div>
              <div class="metric-value">¥{{ statistics.todayAmount || 0 }}</div>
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
              <div class="metric-label">充值用户</div>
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
        <el-form-item label="充值状态">
          <el-select v-model="queryForm.status" placeholder="请选择" clearable>
            <el-option label="待支付" :value="0" />
            <el-option label="支付成功" :value="1" />
            <el-option label="支付失败" :value="2" />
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
            手动充值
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

    <!-- 充值记录列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table 
        :data="records" 
        v-loading="loading"
        style="width: 100%" >
        <el-table-column prop="id" label="记录ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="userName" label="用户名" min-width="120" />
        <el-table-column prop="cardNumber" label="会员卡号" width="150" />
        <el-table-column prop="amount" label="充值金额" width="120" >
          <template #default="{ row }">
            <span class="amount">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="120" />
        <el-table-column label="充值状态" width="120" >
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="充值时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button type="warning" link size="small" @click="handleEditRemark(row)">
              <el-icon><Edit /></el-icon>
              备注
            </el-button>
            <el-button type="danger" link size="small" @click="deleteRecord(row)">
              <el-icon><Delete /></el-icon>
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
      title="充值记录详情"
      width="600px"
      :close-on-click-modal="false"
      class="detail-dialog"
    >
      <div class="detail-content" v-if="currentDetail">
        <div class="detail-header">
          <div class="amount-display">
            <div class="amount-label">充值金额</div>
            <div class="amount-value">¥{{ currentDetail.amount }}</div>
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
              用户信息
            </div>
            <div class="item-value">{{ currentDetail.userName || '-' }}</div>
          </div>
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><View /></el-icon>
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
          
          <div class="detail-item">
            <div class="item-label">
              <el-icon><Clock /></el-icon>
              充值时间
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
      v-model="addVisible"
      title="手动充值"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input 
            v-model="formData.userId" 
            placeholder="请输入用户ID" 
            type="number"
          />
          <span class="form-tip">请输入需要充值的用户ID</span>
        </el-form-item>
        
        <el-form-item label="会员卡号" prop="cardNumber">
          <el-input 
            v-model="formData.cardNumber" 
            placeholder="请输入会员卡号"
          />
          <span class="form-tip">对应用户的会员卡号</span>
        </el-form-item>
        
        <el-form-item label="充值金额" prop="amount">
          <el-input-number 
            v-model="formData.amount" 
            :min="0.01" 
            :precision="2"
            :step="100"
            controls-position="right"
            style="width: 100%"
          />
          <span class="form-tip">单位：元，最小0.01</span>
        </el-form-item>
        
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-select v-model="formData.paymentMethod" placeholder="请选择" style="width: 100%">
            <el-option label="微信支付" value="微信支付" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="现金" value="现金" />
            <el-option label="银行转账" value="银行转账" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="formData.remark" 
            type="textarea" 
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确认充值
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Download, Refresh, Wallet, Money, TrendCharts, User, View, Delete, Document, Clock, Plus, Edit } from '@element-plus/icons-vue'
import { getRechargeRecords, deleteRechargeRecord, updateRechargeRemark, getRechargeStatistics, exportRechargeRecords } from '@/api/transaction'
import request from '@/utils/request'

const loading = ref(false)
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
  totalAmount: 0,
  todayAmount: 0,
  userCount: 0
})

const detailVisible = ref(false)
const currentDetail = ref(null)

// 手动充值表单
const addVisible = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

const formData = reactive({
  userId: '',
  cardNumber: '',
  amount: 100,
  paymentMethod: '现金',
  remark: ''
})

const formRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ],
  cardNumber: [
    { required: true, message: '请输入会员卡号', trigger: 'blur' }
  ],
  amount: [
    { required: true, message: '请输入充值金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '金额必须大于0.01', trigger: 'blur' }
  ],
  paymentMethod: [
    { required: true, message: '请选择支付方式', trigger: 'change' }
  ]
}

const loadRecords = async () => {
  loading.value = true
  try {
    const res = await getRechargeRecords({
      page: pagination.value.page,
      size: pagination.value.size,
      userId: queryForm.value.userId,
      status: queryForm.value.status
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
    console.error('加载充值记录失败', error)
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
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待支付', 1: '支付成功', 2: '支付失败' }
  return texts[status] || '未知'
}

const viewDetail = (row) => {
  currentDetail.value = row
  detailVisible.value = true
}

const deleteRecord = (row) => {
  ElMessageBox.confirm(
    `确认删除这条充值记录吗？此操作不可恢复！`,
    '删除确认',
    {
      type: 'warning',
      confirmButtonText: '确认删除',
      cancelButtonText: '取消'
    }
  ).then(async () => {
    try {
      await deleteRechargeRecord(row.id)
      ElMessage.success('删除成功')
      loadRecords()
    } catch (error) {
      ElMessage.error('删除失败: ' + (error.message || '未知错误'))
    }
  }).catch(() => {
    // 用户取消
  })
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
      await updateRechargeRemark(row.id, value || '')
      ElMessage.success('备注更新成功')
      loadRecords()
    } catch (error) {
      ElMessage.error('更新失败: ' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

const exportData = async () => {
  try {
    const response = await exportRechargeRecords(queryForm.value)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `充值记录_${new Date().getTime()}.xlsx`)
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
    const data = await getRechargeStatistics(queryForm.value)
    if (data) {
      statistics.value = {
        totalCount: data.totalCount || 0,
        totalAmount: data.totalAmount || 0,
        todayAmount: data.todayAmount || 0,
        userCount: data.userCount || 0
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 打开手动充值对话框
const handleAdd = () => {
  // 重置表单
  Object.assign(formData, {
    userId: '',
    cardNumber: '',
    amount: 100,
    paymentMethod: '现金',
    remark: ''
  })
  addVisible.value = true
}

// 提交充值
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      await request.post('/api/member-card/admin/recharge', formData)
      ElMessage.success('充值成功')
      addVisible.value = false
      loadRecords()
    } catch (error) {
      ElMessage.error('充值失败：' + (error.response?.data?.message || error.message))
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  loadStatistics()
  loadRecords()
})
</script>

<style scoped>
.recharge-records-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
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

.filter-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.amount {
  color: #67c23a;
  font-weight: bold;
  font-size: 16px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.detail-content {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #409eff;
  border-radius: 8px;
  color: white;
  margin-bottom: 20px;
}

.amount-display {
  flex: 1;
}

.amount-label {
  font-size: 14px;
  margin-bottom: 8px;
}

.amount-value {
  font-size: 36px;
  font-weight: bold;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.detail-item {
  padding: 15px;
  background: #f8f9fa;
  border-radius: 4px;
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
}

.item-value {
  font-size: 15px;
  color: #212529;
  font-weight: 500;
}

.form-tip {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

:deep(.el-table) {
  width: 100%;
}

@media (max-width: 768px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
