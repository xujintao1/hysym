<template>
  <div class="member-card-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">会员卡管/h2>
      <p class="page-description">管理会员卡信息，支持新增、编辑、冻结、解冻等操作</p>
    </div>

    <!-- 搜索-->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="卡号">
          <el-input v-model="searchForm.cardNo" placeholder="请输入卡 clearable />
        </el-form-item>
        <el-form-item label="状>
          <el-select v-model="searchForm.status" placeholder="请选择状 clearable>
            <el-option label="正常" :value="1" />
            <el-option label="冻结" :value="2" />
            <el-option label="已注销" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增会员
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <div class="table-header">
        <el-button 
          type="danger" 
          :disabled="selectedIds.length === 0"
          @click="handleBatchDelete"
        >
          批量删除 ({{ selectedIds.length }})
        </el-button>
      </div>
      <el-table 
        :data="tableData" 
        border 
        stripe 
        v-loading="loading"
        @selection-change="handleSelectionChange" border
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="cardNo" label="卡号" width="180" />
        <el-table-column label="卡类 width="100" >
          <template #default="{ row }">
            <el-tag :type="row.cardType === 1 ? 'success' : 'info'">
              {{ row.cardType === 1 ? '电子 : '实体 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状 width="100" >
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="余额" width="120" >
          <template #default="{ row }">
            <span class="balance">¥{{ row.balance }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalRecharge" label="累计充 width="120" />
        <el-table-column prop="totalConsumption" label="累计消费" width="120" />
        <el-table-column prop="openedAt" label="开卡时 width="180" />
        <el-table-column label="操作" width="350" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="info" size="small" link @click="handleViewTransactions(row)">
              <el-icon><Document /></el-icon>
              交易记录
            </el-button>
            <el-button 
              v-if="row.status === 1" 
              type="warning" 
              size="small"
              link
              @click="handleFreeze(row)"
            >
              <el-icon><Lock /></el-icon>
              冻结
            </el-button>
            <el-button 
              v-if="row.status === 2" 
              type="success" 
              size="small"
              link
              @click="handleUnfreeze(row)"
            >
              <el-icon><Unlock /></el-icon>
              解冻
            </el-button>
            <el-button 
              type="danger" 
              size="small"
              link
              @click="handleDelete(row)"
            >
              <el-icon><Delete /></el-icon>
              删除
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
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <!-- 交易记录弹窗 -->
    <el-dialog v-model="transactionDialog" title="交易记录" width="80%">
      <el-table :data="transactionData" >
        <el-table-column prop="transactionNo" label="流水 width="200" />
        <el-table-column label="交易类型" width="100" >
          <template #default="{ row }">
            {{ getTransactionType(row.transactionType) }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" >
          <template #default="{ row }">
            <span :class="row.transactionType === 1 || row.transactionType === 3 ? 'income' : 'outcome'">
              {{ row.transactionType === 1 || row.transactionType === 3 ? '+' : '-' }}¥{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceBefore" label="交易前余 width="120" >
          <template #default="{ row }">
            ¥{{ row.balanceBefore }}
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="交易后余 width="120" >
          <template #default="{ row }">
            ¥{{ row.balanceAfter }}
          </template>
        </el-table-column>
        <el-table-column label="订单ID" width="120" >
          <template #default="{ row }">
            <span v-if="row.orderId">{{ row.orderId }}</span>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="支付方式" width="120" >
          <template #default="{ row }">
            <el-tag v-if="row.paymentMethod === 'WECHAT'" type="success" size="small">微信支付</el-tag>
            <el-tag v-else-if="row.paymentMethod === 'CARD'" type="warning" size="small">会员/el-tag>
            <el-tag v-else-if="row.paymentMethod === 'ALIPAY'" type="primary" size="small">支付/el-tag>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="200" >
          <template #default="{ row }">
            <span v-if="row.remark">{{ row.remark }}</span>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="交易时间" width="180" />
      </el-table>
    </el-dialog>

    <!-- 新增/编辑会员卡对话框 -->
    <el-dialog 
      v-model="formDialog" 
      :title="formMode === 'add' ? '新增会员 : '编辑会员" 
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input 
            v-model="formData.userId" 
            placeholder="请输入用户ID" 
            :disabled="formMode === 'edit'"
          />
          <span class="form-tip">会员卡将绑定到该用户</span>
        </el-form-item>
        
        <el-form-item label="卡号" prop="cardNo">
          <el-input 
            v-model="formData.cardNo" 
            placeholder="留空自动生成"
            :disabled="formMode === 'edit'"
          />
          <span class="form-tip">留空将自动生成唯一卡号</span>
        </el-form-item>
        
        <el-form-item label="卡类 prop="cardType">
          <el-radio-group v-model="formData.cardType">
            <el-radio :label="1">电子/el-radio>
            <el-radio :label="2">实体/el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="初始余额" prop="balance" v-if="formMode === 'add'">
          <el-input-number 
            v-model="formData.balance" 
            :min="0" 
            :precision="2"
            :step="100"
          />
          <span class="form-tip">单位：元</span>
        </el-form-item>
        
        <el-form-item label="卡状 prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="2">冻结</el-radio>
            <el-radio :label="0">已注销</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="formData.remark" 
            type="textarea" 
            :rows="3"
            placeholder="请输入备注信
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="formDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Search, 
  Refresh, 
  Plus, 
  Edit, 
  Delete, 
  Document, 
  Lock, 
  Unlock 
} from '@element-plus/icons-vue'
import request from '../utils/request'

// 搜索表单
const searchForm = reactive({
  userId: '',
  cardNo: '',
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

// 交易记录弹窗
const transactionDialog = ref(false)
const transactionData = ref([])

// 选中的ID
const selectedIds = ref([])

// 表单对话
const formDialog = ref(false)
const formMode = ref('add') // 'add' | 'edit'
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  userId: '',
  cardNo: '',
  cardType: 1,
  balance: 0,
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' },
    { type: 'number', message: '用户ID必须是数, trigger: 'blur', transform: (value) => Number(value) }
  ],
  cardType: [
    { required: true, message: '请选择卡类, trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择卡状, trigger: 'change' }
  ]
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
    
    const response = await request.get('/api/member-card/list', { params })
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
  searchForm.userId = ''
  searchForm.cardNo = ''
  searchForm.status = null
  handleSearch()
}

// 分页改变
const handleSizeChange = () => {
  loadData()
}

const handleCurrentChange = () => {
  loadData()
}

// 查看交易记录
const handleViewTransactions = async (row) => {
  try {
    const response = await request.get(`/api/member-card/admin/transactions?userId=${row.userId}&size=100`)
    transactionData.value = response.records || []
    transactionDialog.value = true
  } catch (error) {
    ElMessage.error('加载交易记录失败')
    console.error(error)
  }
}

// 冻结
const handleFreeze = (row) => {
  ElMessageBox.confirm('确定要冻结该会员卡吗, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.put(`/api/member-card/${row.id}/freeze`)
      ElMessage.success('冻结成功')
      loadData()
    } catch (error) {
      ElMessage.error('冻结失败')
    }
  })
}

// 解冻
const handleUnfreeze = (row) => {
  ElMessageBox.confirm('确定要解冻该会员卡吗, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await request.put(`/api/member-card/${row.id}/unfreeze`)
      ElMessage.success('解冻成功')
      loadData()
    } catch (error) {
      ElMessage.error('解冻失败')
    }
  })
}

// 状态文
const getStatusText = (status) => {
  const map = { 0: '已注销', 1: '正常', 2: '冻结' }
  return map[status] || '未知'
}

// 状态类
const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}

// 交易类型
const getTransactionType = (type) => {
  const map = { 1: '充, 2: '消费', 3: '退, 4: '冻结', 5: '解冻', 6: '过期' }
  return map[type] || '未知'
}

// 选择改变
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

// 删除单个会员
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除卡号为 ${row.cardNo} 的会员卡吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await request.delete(`/api/member-card/${row.id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败 + (error.response?.data?.message || error.message))
    }
  })
}

// 批量删除会员
const handleBatchDelete = () => {
  ElMessageBox.confirm(
    `确定要删除选中${selectedIds.value.length} 个会员卡吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await request.delete('/api/member-card/batch', {
        data: { ids: selectedIds.value }
      })
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      loadData()
    } catch (error) {
      ElMessage.error('批量删除失败 + (error.response?.data?.message || error.message))
    }
  })
}

// 新增会员
const handleAdd = () => {
  formMode.value = 'add'
  // 重置表单
  Object.assign(formData, {
    id: null,
    userId: '',
    cardNo: '',
    cardType: 1,
    balance: 0,
    status: 1,
    remark: ''
  })
  formDialog.value = true
}

// 编辑会员
const handleEdit = (row) => {
  formMode.value = 'edit'
  // 填充表单数据
  Object.assign(formData, {
    id: row.id,
    userId: row.userId,
    cardNo: row.cardNo,
    cardType: row.cardType,
    status: row.status,
    remark: row.remark || ''
  })
  formDialog.value = true
}

// 提交表单
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      if (formMode.value === 'add') {
        await request.post('/api/member-card', formData)
        ElMessage.success('新增成功')
      } else {
        await request.put(`/api/member-card/${formData.id}`, formData)
        ElMessage.success('编辑成功')
      }
      formDialog.value = false
      loadData()
    } catch (error) {
      ElMessage.error('操作失败 + (error.response?.data?.message || error.message))
    } finally {
      submitLoading.value = false
    }
  })
}

// 页面加载
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.member-card-container {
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

.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.table-header {
  margin-bottom: 15px;
}

.balance {
  color: #f56c6c;
  font-weight: bold;
}

.income {
  color: #67c23a;
  font-weight: bold;
}

.outcome {
  color: #f56c6c;
  font-weight: bold;
}

.el-pagination {
  margin-top: 20px;
  text-align: right;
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
</style>
