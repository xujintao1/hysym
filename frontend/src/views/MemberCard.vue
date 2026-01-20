<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>会员卡管理</h2>
      <p class="header-desc">管理会员卡信息，支持新增、编辑、冻结、解冻等操作</p>
    </div>

    <!-- 统计面板 -->
    <el-row :gutter="20" class="admin-metrics-row">
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-purple">
              <el-icon><CreditCard /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">会员卡总数</div>
              <div class="admin-metric-value">{{ statistics.totalCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-green">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">正常卡数</div>
              <div class="admin-metric-value metric-value-success">{{ statistics.normalCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-orange">
              <el-icon><Lock /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">冻结卡数</div>
              <div class="admin-metric-value metric-value-warning">{{ statistics.frozenCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-pink">
              <el-icon><Money /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">总余额</div>
              <div class="admin-metric-value">¥{{ statistics.totalBalance || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="卡号">
          <el-input v-model="searchForm.cardNo" placeholder="请输入卡号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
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
          <el-button type="info" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="hover">
      <div class="table-header">
        <div class="table-title">
          <el-icon><List /></el-icon>
          <span>会员卡列表</span>
        </div>
        <div class="table-actions">
          <el-button 
            type="success" 
            :disabled="selectedIds.length === 0"
            @click="handleBatchRechargeOpen"
          >
            <el-icon><Money /></el-icon>
            批量充值 ({{ selectedIds.length }})
          </el-button>
          <el-button 
            type="danger" 
            :disabled="selectedIds.length === 0"
            @click="handleBatchDelete"
          >
            <el-icon><Delete /></el-icon>
            批量删除 ({{ selectedIds.length }})
          </el-button>
        </div>
      </div>
      
      <el-table 
        :data="tableData" 
        border 
        stripe 
        v-loading="loading"
        @selection-change="handleSelectionChange"
        row-key="id"
        class="data-table"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="userId" label="用户ID" width="80" align="center" />
        <el-table-column prop="nickname" label="用户名" width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.nickname || row.userName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" align="center">
          <template #default="{ row }">
            <span>{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="cardNo" label="卡号" width="180" >
          <template #default="{ row }">
            <div class="card-no">
              <el-icon><CreditCard /></el-icon>
              <span>{{ row.cardNo }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="卡类型" width="100" align="center" >
          <template #default="{ row }">
            <el-tag :type="row.cardType === 1 ? 'success' : 'info'" effect="plain">
              {{ row.cardType === 1 ? '电子卡' : '实体卡' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center" >
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="dark">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="130" align="right" >
          <template #default="{ row }">
            <span class="balance">¥{{ row.balance?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="累计充值" width="130" align="right" >
          <template #default="{ row }">
            <span class="recharge">¥{{ row.totalRecharge?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="累计消费" width="130" align="right" >
          <template #default="{ row }">
            <span class="consume">¥{{ row.totalConsumption?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="openedAt" label="开卡时间" min-width="170" align="center">
          <template #default="{ row }">
            {{ formatDateTime(row.openedAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center" class-name="action-column">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button type="info" size="small" plain @click="handleViewTransactions(row)">
                <el-icon><Document /></el-icon>
                流水
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 交易记录弹窗 -->
    <el-dialog v-model="transactionDialog" title="交易流水记录" width="900px" class="transaction-dialog">
      <div class="transaction-header" v-if="currentCard">
        <div class="card-info-summary">
          <div class="info-item">
            <span class="label">卡号：</span>
            <span class="value">{{ currentCard.cardNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">当前余额：</span>
            <span class="value balance">¥{{ currentCard.balance?.toFixed(2) }}</span>
          </div>
        </div>
      </div>
      <el-table :data="transactionData" border stripe max-height="400" >
        <el-table-column prop="transactionNo" label="流水号" width="200" />
        <el-table-column label="交易类型" width="100" align="center" >
          <template #default="{ row }">
            <el-tag :type="getTransactionTypeColor(row.transactionType)" size="small">
              {{ getTransactionType(row.transactionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120" align="right" >
          <template #default="{ row }">
            <span :class="row.transactionType === 1 || row.transactionType === 3 ? 'income' : 'outcome'">
              {{ row.transactionType === 1 || row.transactionType === 3 ? '+' : '-' }}¥{{ row.amount?.toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="交易前余额" width="120" align="right" >
          <template #default="{ row }">
            ¥{{ row.balanceBefore?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="交易后余额" width="120" align="right" >
          <template #default="{ row }">
            ¥{{ row.balanceAfter?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="交易时间" width="170" align="center" />
      </el-table>
    </el-dialog>

    <!-- 新增/编辑会员卡对话框 -->
    <el-dialog 
      v-model="formDialog" 
      :title="formMode === 'add' ? '新增会员卡' : '编辑会员卡'" 
      width="600px"
      :close-on-click-modal="false"
      class="form-dialog"
    >
      <!-- 编辑模式显示卡片信息 -->
      <div v-if="formMode === 'edit' && editCardInfo" class="edit-card-info">
        <div class="info-grid">
          <div class="info-cell">
            <span class="label">卡号</span>
            <span class="value card-no">{{ editCardInfo.cardNo }}</span>
          </div>
          <div class="info-cell">
            <span class="label">当前余额</span>
            <span class="value balance">¥{{ editCardInfo.balance?.toFixed(2) || '0.00' }}</span>
          </div>
          <div class="info-cell">
            <span class="label">累计充值：</span>
            <span class="value">¥{{ editCardInfo.totalRecharge?.toFixed(2) || '0.00' }}</span>
          </div>
          <div class="info-cell">
            <span class="label">累计消费</span>
            <span class="value consume">¥{{ editCardInfo.totalConsumption?.toFixed(2) || '0.00' }}</span>
          </div>
        </div>
      </div>
      
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户ID" prop="userId">
              <el-input 
                v-model="formData.userId" 
                placeholder="请输入用户ID" 
                :disabled="formMode === 'edit'"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="formMode === 'add'">
            <el-form-item label="卡号" prop="cardNo">
              <el-input 
                v-model="formData.cardNo" 
                placeholder="留空自动生成"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="卡类型" prop="cardType">
              <el-select v-model="formData.cardType" style="width: 100%">
                <el-option label="电子卡" :value="1" />
                <el-option label="实体卡" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="卡状态" prop="status">
              <el-select v-model="formData.status" style="width: 100%">
                <el-option label="正常" :value="1" />
                <el-option label="冻结" :value="2" />
                <el-option label="已注销" :value="0" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="初始余额" prop="balance" v-if="formMode === 'add'">
          <el-input-number 
            v-model="formData.balance" 
            :min="0" 
            :precision="2"
            :step="100"
            style="width: 100%"
          />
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
        <el-button @click="formDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 充值对话框 -->
    <el-dialog 
      v-model="rechargeDialog" 
      title="会员卡充值"
      width="500px"
      :close-on-click-modal="false"
      class="recharge-dialog"
    >
      <div class="recharge-card-info" v-if="currentCard">
        <div class="info-row">
          <span class="label">卡号：</span>
          <span class="value">{{ currentCard.cardNo }}</span>
        </div>
        <div class="info-row">
          <span class="label">当前余额：</span>
          <span class="value balance">¥{{ currentCard.balance?.toFixed(2) }}</span>
        </div>
      </div>
      
      <el-divider />
      
      <el-form :model="rechargeForm" :rules="rechargeRules" ref="rechargeFormRef" label-width="100px">
        <el-form-item label="充值金额" prop="amount">
          <el-input-number 
            v-model="rechargeForm.amount" 
            :min="0.01" 
            :precision="2"
            :step="100"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="快捷金额">
          <div class="quick-amounts">
            <el-button 
              v-for="amt in [50, 100, 200, 500, 1000]" 
              :key="amt"
              :type="rechargeForm.amount === amt ? 'primary' : 'default'"
              @click="rechargeForm.amount = amt"
            >
              ¥{{ amt }}
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-select v-model="rechargeForm.paymentMethod" style="width: 100%">
            <el-option label="现金" value="现金" />
            <el-option label="微信支付" value="微信支付" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="银行转账" value="银行转账" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="备注" prop="remark">
          <el-input 
            v-model="rechargeForm.remark" 
            type="textarea" 
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="rechargeDialog = false">取消</el-button>
        <el-button type="primary" @click="handleRechargeSubmit" :loading="rechargeLoading">
          确认充值
        </el-button>
      </template>
    </el-dialog>

    <!-- 批量充值对话框 -->
    <el-dialog 
      v-model="batchRechargeDialog" 
      title="批量充值"
      width="600px"
      :close-on-click-modal="false"
      class="batch-recharge-dialog"
    >
      <el-alert 
        title="批量充值说明" 
        type="info" 
        description="将为选中的用户批量充值到会员卡余额，适用于中奖奖励、活动奖励等场景。如果用户未开通会员卡，将自动为其开通。"
        show-icon 
        :closable="false"
        style="margin-bottom: 20px;"
      />
      
      <div class="selected-users-info">
        <el-tag type="primary" size="large">
          已选择 {{ selectedRows.length }} 个用户
        </el-tag>
        <div class="selected-users-list" v-if="selectedRows.length > 0 && selectedRows.length <= 10">
          <span v-for="(row, idx) in selectedRows" :key="row.id" class="user-item">
            {{ row.nickname || row.userName || `用户${row.userId}` }}{{ idx < selectedRows.length - 1 ? '、' : '' }}
          </span>
        </div>
        <div class="selected-users-list" v-else-if="selectedRows.length > 10">
          <span>{{ selectedRows.slice(0, 5).map(r => r.nickname || r.userName || `用户${r.userId}`).join('、') }}...等{{ selectedRows.length }}人</span>
        </div>
      </div>
      
      <el-divider />
      
      <el-form :model="batchRechargeForm" :rules="batchRechargeRules" ref="batchRechargeFormRef" label-width="100px">
        <el-form-item label="充值金额" prop="amount">
          <el-input-number 
            v-model="batchRechargeForm.amount" 
            :min="0.01" 
            :max="10000"
            :precision="2"
            :step="10"
            style="width: 200px"
          />
          <span class="form-tip">元/人</span>
        </el-form-item>
        
        <el-form-item label="快捷金额">
          <div class="quick-amounts">
            <el-button 
              v-for="amt in [5, 10, 20, 50, 100, 200]" 
              :key="amt"
              :type="batchRechargeForm.amount === amt ? 'primary' : 'default'"
              size="small"
              @click="batchRechargeForm.amount = amt"
            >
              ¥{{ amt }}
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="充值类型" prop="type">
          <el-select v-model="batchRechargeForm.type" style="width: 200px">
            <el-option label="抽奖奖励" value="LOTTERY" />
            <el-option label="活动奖励" value="ACTIVITY" />
            <el-option label="客服补偿" value="COMPENSATION" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="充值备注" prop="remark">
          <el-input 
            v-model="batchRechargeForm.remark" 
            type="textarea" 
            :rows="2"
            placeholder="请输入充值原因，如：2024年新春抽奖活动奖励"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <div class="summary-info">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="充值人数">{{ selectedRows.length }} 人</el-descriptions-item>
          <el-descriptions-item label="单人金额">¥{{ batchRechargeForm.amount?.toFixed(2) || '0.00' }}</el-descriptions-item>
          <el-descriptions-item label="充值类型">{{ getTypeLabel(batchRechargeForm.type) }}</el-descriptions-item>
          <el-descriptions-item label="总金额">
            <span class="total-amount">¥{{ (selectedRows.length * (batchRechargeForm.amount || 0)).toFixed(2) }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      
      <template #footer>
        <el-button @click="batchRechargeDialog = false">取消</el-button>
        <el-button type="primary" @click="handleBatchRechargeSubmit" :loading="batchRechargeLoading">
          确认批量充值
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Search, Refresh, Plus, Edit, Delete, Document, Lock, Unlock,
  CreditCard, CircleCheck, Money, Download, List
} from '@element-plus/icons-vue'
import request from '../utils/request'
import { getMemberCardStatistics, batchPlatformRecharge } from '@/api/memberCard'

// 日期时间格式化
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  // 将ISO格式的T替换为空格，并截取到秒
  return dateStr.replace('T', ' ').substring(0, 19)
}

// 搜索表单
const searchForm = reactive({
  userId: '',
  cardNo: '',
  phone: '',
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

// 统计数据
const statistics = reactive({
  totalCount: 0,
  normalCount: 0,
  frozenCount: 0,
  totalBalance: 0
})

// 交易记录弹窗
const transactionDialog = ref(false)
const transactionData = ref([])
const currentCard = ref(null)

// 选中的ID
const selectedIds = ref([])

// 表单对话框
const formDialog = ref(false)
const formMode = ref('add')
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
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ],
  cardType: [
    { required: true, message: '请选择卡类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择卡状态', trigger: 'change' }
  ]
}

// 充值对话框
const rechargeDialog = ref(false)
const rechargeFormRef = ref(null)
const rechargeLoading = ref(false)

const rechargeForm = reactive({
  amount: 100,
  paymentMethod: '现金',
  remark: ''
})

const rechargeRules = {
  amount: [
    { required: true, message: '请输入充值金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '金额必须大于0', trigger: 'blur' }
  ],
  paymentMethod: [
    { required: true, message: '请选择支付方式', trigger: 'change' }
  ]
}

// 批量充值对话框
const batchRechargeDialog = ref(false)
const batchRechargeFormRef = ref(null)
const batchRechargeLoading = ref(false)
const selectedRows = ref([])

const batchRechargeForm = reactive({
  amount: 10,
  type: 'LOTTERY',
  remark: ''
})

const batchRechargeRules = {
  amount: [
    { required: true, message: '请输入充值金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '金额必须大于0', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择充值类型', trigger: 'change' }
  ]
}

// 充值类型标签
const getTypeLabel = (type) => {
  const map = {
    'LOTTERY': '抽奖奖励',
    'ACTIVITY': '活动奖励',
    'COMPENSATION': '客服补偿',
    'OTHER': '其他'
  }
  return map[type] || '平台充值'
}

// 打开批量充值对话框
const handleBatchRechargeOpen = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要充值的用户')
    return
  }
  Object.assign(batchRechargeForm, { amount: 10, type: 'LOTTERY', remark: '' })
  batchRechargeDialog.value = true
}

// 提交批量充值
const handleBatchRechargeSubmit = () => {
  batchRechargeFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    ElMessageBox.confirm(
      `确定要为选中的 ${selectedRows.value.length} 个用户每人充值 ¥${batchRechargeForm.amount} 吗？\n总金额：¥${(selectedRows.value.length * batchRechargeForm.amount).toFixed(2)}`,
      '确认批量充值',
      { confirmButtonText: '确定充值', cancelButtonText: '取消', type: 'warning' }
    ).then(async () => {
      batchRechargeLoading.value = true
      try {
        const userIds = selectedRows.value.map(row => row.userId)
        const result = await batchPlatformRecharge({
          userIds,
          amount: batchRechargeForm.amount,
          type: batchRechargeForm.type,
          remark: batchRechargeForm.remark || `批量充值-${getTypeLabel(batchRechargeForm.type)}`
        })
        
        if (result.success) {
          ElMessage.success(result.message || `批量充值成功：${result.successCount}人`)
          batchRechargeDialog.value = false
          selectedIds.value = []
          selectedRows.value = []
          loadData()
          loadStatistics()
        } else {
          ElMessage.error(result.message || '批量充值失败')
        }
      } catch (error) {
        ElMessage.error('批量充值失败：' + (error.response?.data?.message || error.message))
      } finally {
        batchRechargeLoading.value = false
      }
    })
  })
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

// 加载统计数据
const loadStatistics = async () => {
  try {
    const data = await getMemberCardStatistics()
    if (data) {
      statistics.totalCount = data.totalCount || 0
      statistics.normalCount = data.normalCount || 0
      statistics.frozenCount = data.frozenCount || 0
      statistics.totalBalance = data.totalBalance || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    userId: '',
    cardNo: '',
    phone: '',
    status: null
  })
  handleSearch()
}

// 分页改变
const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

// 查看交易记录
const handleViewTransactions = async (row) => {
  currentCard.value = row
  try {
    const response = await request.get(`/api/member-card/admin/transactions?userId=${row.userId}&size=100`)
    transactionData.value = response.records || []
    transactionDialog.value = true
  } catch (error) {
    ElMessage.error('加载交易记录失败')
  }
}

// 冻结
const handleFreeze = (row) => {
  ElMessageBox.confirm('确定要冻结该会员卡吗？冻结后将无法进行消费和充值', '提示', {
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
  ElMessageBox.confirm('确定要解冻该会员卡吗？', '提示', {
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

// 状态文本和类型
const getStatusText = (status) => {
  const map = { 0: '已注销', 1: '正常', 2: '冻结' }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}

// 交易类型
const getTransactionType = (type) => {
  const map = { 1: '充值', 2: '消费', 3: '退款', 4: '冻结', 5: '解冻', 6: '过期' }
  return map[type] || '未知'
}

const getTransactionTypeColor = (type) => {
  const map = { 1: 'success', 2: 'warning', 3: 'info', 4: 'danger', 5: 'success', 6: 'info' }
  return map[type] || 'info'
}

// 选择改变
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
  selectedRows.value = selection  // 保存完整的行数据用于批量充值
}

// 删除单个
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除卡号为 ${row.cardNo} 的会员卡吗？此操作不可恢复！`,
    '警告',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await request.delete(`/api/member-card/${row.id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败: ' + (error.response?.data?.message || error.message))
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  ElMessageBox.confirm(
    `确定要删除选中${selectedIds.value.length} 个会员卡吗？此操作不可恢复！`,
    '警告',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await request.delete('/api/member-card/batch', { data: { ids: selectedIds.value } })
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      loadData()
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

// 新增
const handleAdd = () => {
  formMode.value = 'add'
  Object.assign(formData, {
    id: null, userId: '', cardNo: '', cardType: 1, balance: 0, status: 1, remark: ''
  })
  formDialog.value = true
}

// 编辑时保存的卡片完整信息
const editCardInfo = ref(null)

// 编辑
const handleEdit = (row) => {
  formMode.value = 'edit'
  // 编辑时保存的卡片完整信息用于显示
  editCardInfo.value = { ...row }
  Object.assign(formData, {
    id: row.id, userId: row.userId, cardNo: row.cardNo, 
    cardType: row.cardType, status: row.status, remark: row.remark || ''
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
      ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
    } finally {
      submitLoading.value = false
    }
  })
}

// 充值
const handleRecharge = (row) => {
  currentCard.value = row
  Object.assign(rechargeForm, { amount: 100, paymentMethod: '现金', remark: '' })
  rechargeDialog.value = true
}

// 提交充值
const handleRechargeSubmit = () => {
  rechargeFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    rechargeLoading.value = true
    try {
      await request.post('/api/member-card/admin/recharge', {
        userId: currentCard.value.userId,
        cardNumber: currentCard.value.cardNo,
        amount: rechargeForm.amount,
        paymentMethod: rechargeForm.paymentMethod,
        remark: rechargeForm.remark || '管理员手动充值'
      })
      ElMessage.success('充值成功')
      rechargeDialog.value = false
      loadData()
    } catch (error) {
      ElMessage.error('充值失败：' + (error.response?.data?.message || error.message))
    } finally {
      rechargeLoading.value = false
    }
  })
}

// 导出
const handleExport = async () => {
  try {
    const response = await request.get('/api/member-card/admin/export', {
      responseType: 'blob',
      params: searchForm
    })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `会员卡列表_${new Date().getTime()}.xlsx`)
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

onMounted(() => {
  loadStatistics()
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

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  transition: all 0.3s;
  cursor: pointer;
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

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

/* 表格卡片 */
.table-card {
  border-radius: 12px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.table-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.data-table {
  border-radius: 8px;
}

.card-no {
  display: flex;
  align-items: center;
  gap: 6px;
  font-family: 'Monaco', 'Menlo', monospace;
  color: #409eff;
}

.balance {
  color: #67c23a;
  font-weight: bold;
  font-size: 15px;
}

.recharge {
  color: #409eff;
  font-weight: 500;
}

.consume {
  color: #f56c6c;
  font-weight: 500;
}

.income {
  color: #67c23a;
  font-weight: bold;
}

.outcome {
  color: #f56c6c;
  font-weight: bold;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 交易记录弹窗 */
.transaction-header {
  margin-bottom: 15px;
}

.card-info-summary {
  display: flex;
  gap: 30px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.info-item .label {
  color: #909399;
  margin-right: 8px;
}

.info-item .value {
  font-weight: 500;
}

/* 充值对话框 */
.recharge-card-info {
  padding: 15px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: white;
}

.recharge-card-info .info-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.recharge-card-info .info-row:last-child {
  margin-bottom: 0;
}

.recharge-card-info .label {
  opacity: 0.9;
  margin-right: 8px;
}

.recharge-card-info .value {
  font-weight: bold;
}

.recharge-card-info .value.balance {
  font-size: 24px;
  color: #fff;
}

.quick-amounts {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 编辑卡片信息区域 */
.edit-card-info {
  margin-bottom: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
}

.edit-card-info .info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.edit-card-info .info-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.edit-card-info .info-cell .label {
  font-size: 12px;
  opacity: 0.8;
}

.edit-card-info .info-cell .value {
  font-size: 16px;
  font-weight: 600;
}

.edit-card-info .info-cell .value.card-no {
  font-family: 'Monaco', 'Menlo', monospace;
  color: #fff;
}

.edit-card-info .info-cell .value.balance {
  font-size: 20px;
  color: #7fff7f;
}

.edit-card-info .info-cell .value.consume {
  color: #ffb3b3;
}

/* 操作列按钮样式 */
.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  justify-content: center;
}

.action-buttons .el-button {
  margin: 0;
  padding: 5px 10px;
  font-size: 12px;
  border-width: 1px;
  transition: all 0.2s;
  font-weight: 500;
}

/* primary按钮 - 蓝色 */
.action-buttons .el-button.el-button--primary.is-plain {
  color: #409eff;
  background: #ecf5ff;
  border-color: #409eff;
}

.action-buttons .el-button.el-button--primary.is-plain:hover {
  background: #409eff;
  color: white;
  border-color: #409eff;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

/* success按钮 - 绿色 */
.action-buttons .el-button.el-button--success.is-plain {
  color: #67c23a;
  background: #f0f9ff;
  border-color: #67c23a;
}

.action-buttons .el-button.el-button--success.is-plain:hover {
  background: #67c23a;
  color: white;
  border-color: #67c23a;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.3);
}

/* info按钮 - 灰色 */
.action-buttons .el-button.el-button--info.is-plain {
  color: #606266;
  background: #f4f4f5;
  border-color: #909399;
}

.action-buttons .el-button.el-button--info.is-plain:hover {
  background: #909399;
  color: white;
  border-color: #909399;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(144, 147, 153, 0.3);
}

/* warning按钮 - 橙色 */
.action-buttons .el-button.el-button--warning.is-plain {
  color: #e6a23c;
  background: #fdf6ec;
  border-color: #e6a23c;
}

.action-buttons .el-button.el-button--warning.is-plain:hover {
  background: #e6a23c;
  color: white;
  border-color: #e6a23c;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(230, 162, 60, 0.3);
}

/* danger按钮 - 红色 */
.action-buttons .el-button.el-button--danger.is-plain {
  color: #f56c6c;
  background: #fef0f0;
  border-color: #f56c6c;
}

.action-buttons .el-button.el-button--danger.is-plain:hover {
  background: #f56c6c;
  color: white;
  border-color: #f56c6c;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(245, 108, 108, 0.3);
}

/* 批量充值对话框 */
.batch-recharge-dialog .selected-users-info {
  margin-bottom: 15px;
}

.batch-recharge-dialog .selected-users-list {
  margin-top: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 6px;
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.batch-recharge-dialog .form-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 13px;
}

.batch-recharge-dialog .summary-info {
  margin-top: 20px;
  padding: 15px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
}

.batch-recharge-dialog .summary-info :deep(.el-descriptions__label) {
  color: rgba(255, 255, 255, 0.8);
  background: transparent !important;
}

.batch-recharge-dialog .summary-info :deep(.el-descriptions__content) {
  color: #fff;
  font-weight: 500;
  background: transparent !important;
}

.batch-recharge-dialog .total-amount {
  font-size: 20px;
  font-weight: bold;
  color: #7fff7f !important;
}

/* 响应式 */
@media (max-width: 768px) {
  .stats-row .el-col {
    margin-bottom: 15px;
  }
}
</style>
