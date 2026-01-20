<template>
  <div class="member-card-refund-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">退款申请</h2>
      <p class="page-description">管理会员卡退款申请，支持审核、同意、拒绝等操作</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card pending-card">
          <div class="stats-content">
            <div class="stats-icon">📝</div>
            <div class="stats-info">
              <div class="stats-number">{{ stats.pending }}</div>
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
              <div class="stats-number">{{ stats.approved }}</div>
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
              <div class="stats-number">{{ stats.rejected }}</div>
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
              <div class="stats-number">¥{{ stats.totalAmount }}</div>
              <div class="stats-label">退款总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="卡号">
          <el-input v-model="searchForm.cardNo" placeholder="请输入卡号" clearable />
        </el-form-item>
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已同意" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" border stripe v-loading="loading" >
        <el-table-column prop="id" label="申请ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="cardNo" label="卡号" width="180" />
        <el-table-column prop="amount" label="退款金额" width="120" >
          <template #default="{ row }">
            <span class="refund-amount">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceBefore" label="退款前余额" width="120" >
          <template #default="{ row }">
            ¥{{ row.balanceBefore }}
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="退款原因" width="150" show-overflow-tooltip />
        <el-table-column prop="remark" label="说明" show-overflow-tooltip />
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="申请时间" width="180" />
        <el-table-column prop="processedAt" label="处理时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right" >
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0" 
              type="success" 
              size="small" 
              @click="handleApprove(row)"
            >
              同意
            </el-button>
            <el-button 
              v-if="row.status === 0" 
              type="danger" 
              size="small" 
              @click="handleReject(row)"
            >
              拒绝
            </el-button>
            <el-button 
              type="primary" 
              size="small" 
              @click="handleViewDetail(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <!-- 审核对话框 -->
    <el-dialog v-model="approveDialog" :title="approveForm.approve ? '同意退款' : '拒绝退款'" width="500px">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="退款金额">
          <span class="amount-text">¥{{ currentRow?.amount }}</span>
        </el-form-item>
        <el-form-item label="退款原因">
          <span>{{ currentRow?.reason }}</span>
        </el-form-item>
        <el-form-item label="用户说明">
          <span>{{ currentRow?.remark || '无' }}</span>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input
            v-model="approveForm.remark"
            type="textarea"
            :rows="3"
            :placeholder="approveForm.approve ? '请输入审核意见（选填）' : '请输入拒绝原因'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialog = false">取消</el-button>
        <el-button type="primary" @click="submitApprove">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

// 统计数据
const stats = reactive({
  pending: 0,
  approved: 0,
  rejected: 0,
  totalAmount: '0.00'
})

// 搜索表单
const searchForm = reactive({
  cardNo: '',
  userId: '',
  status: null
})

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 审核对话框
const approveDialog = ref(false)
const currentRow = ref(null)
const approveForm = reactive({
  remark: '',
  approve: true
})

// 加载统计数据
const loadStats = async () => {
  try {
    const response = await request.get('/api/member-card/refund-stats')
    Object.assign(stats, response)
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    
    const response = await request.get('/api/member-card/refund-list', { params })
    tableData.value = response.records || []
    pagination.total = response.total || 0
  } catch (error) {
    ElMessage.error('加载失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.cardNo = ''
  searchForm.userId = ''
  searchForm.status = null
  handleSearch()
}

// 同意
const handleApprove = (row) => {
  currentRow.value = row
  approveForm.approve = true
  approveForm.remark = ''
  approveDialog.value = true
}

// 拒绝
const handleReject = (row) => {
  currentRow.value = row
  approveForm.approve = false
  approveForm.remark = ''
  approveDialog.value = true
}

// 提交审核
const submitApprove = async () => {
  if (!approveForm.approve && !approveForm.remark) {
    ElMessage.warning('请输入拒绝原因')
    return
  }

  try {
    await request.post(`/api/member-card/refund-audit/${currentRow.value.id}`, {
      approve: approveForm.approve,
      remark: approveForm.remark
    })
    
    ElMessage.success(approveForm.approve ? '已同意退款' : '已拒绝退款')
    approveDialog.value = false
    loadData()
    loadStats()
  } catch (error) {
    ElMessage.error('操作失败: ' + (error.message || '未知错误'))
    console.error(error)
  }
}

// 查看详情
const handleViewDetail = (row) => {
  ElMessageBox.alert(`
    <div style="line-height: 2;">
      <p><strong>申请ID:</strong> ${row.id}</p>
      <p><strong>用户ID:</strong> ${row.userId}</p>
      <p><strong>卡号:</strong> ${row.cardNo}</p>
      <p><strong>退款金额：</strong> <span style="color: #f56c6c; font-weight: bold;">¥${row.amount}</span></p>
      <p><strong>退款前余额:</strong> ¥${row.balanceBefore}</p>
      <p><strong>退款原因：</strong> ${row.reason}</p>
      <p><strong>用户说明:</strong> ${row.remark || '无'}</p>
      <p><strong>申请时间:</strong> ${row.createdAt}</p>
      ${row.processedAt ? `<p><strong>处理时间:</strong> ${row.processedAt}</p>` : ''}
      ${row.processRemark ? `<p><strong>审核意见:</strong> ${row.processRemark}</p>` : ''}
      ${row.processBy ? `<p><strong>审核人ID:</strong> ${row.processBy}</p>` : ''}
    </div>
  `, '退款详情', {
    dangerouslyUseHTMLString: true,
    confirmButtonText: '关闭'
  })
}

// 状态文本
const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已同意', 2: '已拒绝' }
  return map[status] || '未知'
}

// 状态类型
const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

// 页面加载
onMounted(() => {
  loadData()
  loadStats()
})
</script>

<style scoped>
.member-card-refund-container {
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

.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stats-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.pending-card {
  border-left: 4px solid #e6a23c;
}

.approved-card {
  border-left: 4px solid #67c23a;
}

.rejected-card {
  border-left: 4px solid #f56c6c;
}

.amount-card {
  border-left: 4px solid #409eff;
}

.stats-content {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stats-icon {
  font-size: 48px;
  margin-right: 20px;
}

.stats-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.refund-amount {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}

.amount-text {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
}

.el-pagination {
  margin-top: 20px;
  text-align: right;
}
</style>
