<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>拼团管理</h2>
      <p class="header-desc">管理拼团活动，设置拼团人数和优惠价格</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              📣
            </div>
            <div class="metric-info">
              <div class="metric-label">进行中活动</div>
              <div class="metric-value">{{ stats.totalActivities || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              👥
            </div>
            <div class="metric-info">
              <div class="metric-label">总参与人数</div>
              <div class="metric-value">{{ stats.totalPeople || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              ✅
            </div>
            <div class="metric-info">
              <div class="metric-label">成功订单</div>
              <div class="metric-value">{{ stats.successOrders || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              💰
            </div>
            <div class="metric-info">
              <div class="metric-label">拼团销额</div>
              <div class="metric-value">¥{{ formatMoney(stats.totalRevenue) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <div class="actions-section">
        <el-button type="primary" @click="handleAdd" icon="Plus">新建拼团</el-button>
        <el-button 
          type="warning" 
          @click="handleBatchEnd" 
          :disabled="selectedRows.length === 0"
          icon="Close"
        >
          批量结束({{ selectedRows.length }})
        </el-button>
        <el-button 
          type="danger" 
          @click="handleBatchDelete" 
          :disabled="selectedRows.length === 0"
          icon="Delete"
        >
          批量删除({{ selectedRows.length }})
        </el-button>
      </div>

      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input 
              v-model="searchForm.activityName" 
              placeholder="活动名称" 
              clearable 
              prefix-icon="Search"
            />
          </el-col>
          <el-col :span="6">
            <el-input 
              v-model="searchForm.productName" 
              placeholder="商品名称" 
              clearable 
              prefix-icon="Search"
            />
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.status" placeholder="状态" clearable>
              <el-option label="进行中" :value="1" />
              <el-option label="已结束" :value="0" />
            </el-select>
          </el-col>
          <el-col :span="8">
            <el-button type="primary" @click="handleSearch" icon="Search">搜索</el-button>
            <el-button @click="handleReset" icon="Refresh">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <el-table 
        v-loading="loading" 
        :data="tableData" 
        stripe
        @selection-change="handleSelectionChange" border
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品图片" width="100" >
          <template #default="{ row }">
            <el-image 
              v-if="row.productImage" 
              :src="row.productImage" 
              fit="cover" 
              style="width: 60px; height: 60px; border-radius: 4px;"
              :preview-src-list="[row.productImage]"
            />
          </template>
        </el-table-column>
        <el-table-column prop="activityName" label="活动名称" min-width="150" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column label="价格优惠" width="180" >
          <template #default="{ row }">
            <div style="line-height: 1.8;">
              <div>
                <span style="color: #f56c6c; font-size: 18px; font-weight: bold;">¥{{ row.groupPrice }}</span>
              </div>
              <div>
                <span style="text-decoration: line-through; color: #999; font-size: 12px;">原价：¥{{ row.originalPrice }}</span>
              </div>
              <el-tag v-if="row.originalPrice > row.groupPrice" size="small" type="danger">
                省¥{{ (row.originalPrice - row.groupPrice).toFixed(2) }}
              </el-tag>
              <el-tag v-if="row.originalPrice > row.groupPrice" size="small" style="margin-left: 5px;">
                {{ calcDiscount(row) }}折
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="成团人数" width="120" >
          <template #default="{ row }">
            <div style="text-align: center;">
              <div style="font-size: 24px; color: #409eff; font-weight: bold;">
                {{ row.minPeople }}
              </div>
              <div style="font-size: 12px; color: #999;">人成团</div>
              <div v-if="row.maxPeople > row.minPeople" style="font-size: 11px; color: #999; margin-top: 2px;">
                最多{{ row.maxPeople }}人
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="拼团进度" width="220" >
          <template #default="{ row }">
            <div class="progress-wrapper">
              <div class="progress-info">
                <span>{{ row.currentPeople || 0 }}人参与</span>
                <span>成功{{ row.successCount || 0 }}团</span>
              </div>
              <el-progress 
                :percentage="calculateProgress(row)" 
                :color="getProgressColor(row)"
                :stroke-width="8"
              />
              <div class="progress-detail">
                已售{{ row.totalSold || 0 }}件 / 库存{{ row.stock }}件
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '进行中' : '已结束' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right" >
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleViewGroups(row)" icon="View">
              查看拼团
            </el-button>
            <el-button type="primary" size="small" @click="handleEdit(row)" icon="Edit">编辑</el-button>
            <el-button v-if="row.status === 1" type="warning" size="small" @click="handleEnd(row)" icon="Close">结束</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)" icon="Delete">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑拼团' : '新建拼团'" width="600px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="120px">
        <el-divider content-position="left">基本信息</el-divider>
        
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="form.activityName" placeholder="例：Nike球鞋拼团特惠" maxlength="100" />
        </el-form-item>
        
        <el-form-item label="选择商品" prop="productId">
          <el-button @click="showProductSelector" icon="Search">选择商品</el-button>
          <div v-if="form.productId" style="margin-top: 10px; padding: 10px; border: 1px dashed #dcdfe6; border-radius: 4px;">
            <el-row :gutter="10">
              <el-col :span="4">
                <el-image 
                  v-if="form.productImage" 
                  :src="form.productImage" 
                  style="width: 80px; height: 80px; border-radius: 4px;"
                  fit="cover"
                />
              </el-col>
              <el-col :span="20">
                <div style="line-height: 1.8;">
                  <div style="font-weight: bold;">{{ form.productName }}</div>
                  <div style="color: #909399; font-size: 12px;">ID: {{ form.productId }}</div>
                  <el-button type="text" size="small" @click="clearProduct">清除</el-button>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-form-item>
        
        <el-divider content-position="left">价格设置</el-divider>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="form.originalPrice" :min="0.01" :step="1" :precision="2" style="width: 100%;" placeholder="请输入商品原价" />
        </el-form-item>
        
        <el-form-item label="拼团价格" prop="groupPrice">
          <el-input-number v-model="form.groupPrice" :min="0.01" :step="1" :precision="2" style="width: 100%;" placeholder="请输入拼团价" />
          <div v-if="form.originalPrice && form.groupPrice" style="margin-top: 10px;">
            <el-alert type="success" :closable="false" show-icon>
              <template #title>
                <span style="font-size: 14px;">
                  优惠：<span style="color: #f56c6c; font-weight: bold;">¥{{ (form.originalPrice - form.groupPrice).toFixed(2) }}</span>
                  （{{ calcFormDiscount() }}折）
                </span>
              </template>
            </el-alert>
          </div>
        </el-form-item>
        
        <el-divider content-position="left">拼团规则</el-divider>
        
        <el-form-item label="成团人数" prop="minPeople" required>
          <el-input-number v-model="form.minPeople" :min="2" :max="10" style="width: 100%;" />
          <div style="margin-top: 5px; color: #909399; font-size: 12px;">
            建议2-5人
          </div>
        </el-form-item>
        
        <el-form-item label="最多人数" prop="maxPeople">
          <el-input-number v-model="form.maxPeople" :min="form.minPeople" style="width: 100%;" />
          <div style="margin-top: 5px; color: #909399; font-size: 12px;">
            最大可参与人数
          </div>
        </el-form-item>
        
        <el-form-item label="库存" prop="stock" required>
          <el-input-number v-model="form.stock" :min="1" :step="1" style="width: 100%;" />
          <div style="margin-top: 5px; color: #909399; font-size: 12px;">
            件
          </div>
        </el-form-item>
        
        <el-divider content-position="left">活动时间</el-divider>
        <el-form-item label="活动时间">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="开始时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
            </el-col>
            <el-col :span="12">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="结束时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1" value="1">进行中</el-radio>
            <el-radio :value="0" value="0">已结束</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 拼团实例列表弹窗 -->
    <el-dialog 
      v-model="groupsDialogVisible" 
      title="拼团实例列表" 
      width="900px"
      :close-on-click-modal="false"
    >
      <div class="groups-header">
        <el-tag type="info">{{ currentActivity.activityName }}</el-tag>
        <el-tag type="success" style="margin-left: 10px;">{{ currentActivity.productName }}</el-tag>
      </div>

      <el-table :data="groupsList" stripe max-height="500" style="margin-top: 20px;" >
        <el-table-column prop="groupId" label="拼团编号" width="150" />
        <el-table-column label="团长" width="150" >
          <template #default="{ row }">
            <div class="leader-info">
              <span class="avatar-emoji">{{ row.leaderAvatar || '😀' }}</span>
              <span>{{ row.leaderNickname || '未知' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="人数" width="120" >
          <template #default="{ row }">
            <span>{{ row.currentMembers }}/{{ row.requiredMembers }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-tag 
              :type="row.status === 'success' ? 'success' : row.status === 'forming' ? 'warning' : 'info'"
            >
              {{ getGroupStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right" >
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small" 
              @click="handleViewMembers(row)"
              icon="User"
            >
              成员
            </el-button>
            <el-button 
              v-if="row.status === 'forming'"
              type="danger" 
              size="small" 
              @click="handleCancelGroup(row)"
              icon="Close"
            >
              关闭
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="groupsPagination.current"
          v-model:page-size="groupsPagination.size"
          :page-sizes="[10, 20, 50]"
          :total="groupsPagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadGroups"
          @current-change="loadGroups"
        />
      </div>
    </el-dialog>

    <!-- 成员列表弹窗 -->
    <el-dialog 
      v-model="membersDialogVisible" 
      title="拼团成员列表" 
      width="600px"
    >
      <el-table :data="membersList" stripe max-height="400" >
        <el-table-column label="头像" width="80" >
          <template #default="{ row }">
            <span class="avatar-emoji">{{ row.avatar || '😀' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="joinTime" label="加入时间" width="160" />
        <el-table-column label="订单" width="100" >
          <template #default="{ row }">
            <el-tag v-if="row.orderId" size="small">#{{ row.orderId }}</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 商品选择器弹窗 -->
    <el-dialog
      v-model="productSelectorVisible"
      title="选择商品"
      width="900px"
      :close-on-click-modal="false"
    >
      <div style="margin-bottom: 16px;">
        <el-input
          v-model="productSearchKeyword"
          placeholder="请输入商品名称"
          clearable
          @input="searchProducts"
          style="width: 300px;"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <el-table
        :data="productList"
        stripe
        max-height="450"
        @row-click="selectProduct"
        highlight-current-row
        style="cursor: pointer;" border
      >
        <el-table-column label="商品图片" width="100" >
          <template #default="{ row }">
            <el-image
              v-if="row.mainImage"
              :src="row.mainImage"
              style="width: 60px; height: 60px; border-radius: 4px;"
              fit="cover"
            />
            <div v-else style="width: 60px; height: 60px; background: #f5f7fa; display: flex; align-items: center; justify-content: center; border-radius: 4px;">
              无图
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="200" />
        <el-table-column prop="id" label="商品ID" width="80" />
        <el-table-column label="价格" width="100" >
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="状态" width="80" >
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination" style="margin-top: 16px;">
        <el-pagination
          v-model:current-page="productPagination.current"
          v-model:page-size="productPagination.size"
          :page-sizes="[10, 20, 50]"
          :total="productPagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadProducts"
          @current-change="loadProducts"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const groupsDialogVisible = ref(false)
const membersDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const selectedRows = ref([])

const stats = ref({
  totalActivities: 0,
  totalPeople: 0,
  successOrders: 0,
  totalRevenue: 0
})

const searchForm = reactive({
  activityName: '',
  productName: '',
  productId: null,
  status: null
})

const groupsPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const currentActivity = ref({})
const groupsList = ref([])
const membersList = ref([])

// 商品选择器相关
const productSelectorVisible = ref(false)
const productList = ref([])
const productSearchKeyword = ref('')
const productPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  activityName: '',
  productId: null,
  productName: '',
  productImage: '',
  originalPrice: 0,
  groupPrice: 0,
  stock: 0,
  totalSold: 0,
  minPeople: 2,
  maxPeople: 10,
  startTime: null,
  endTime: null,
  status: 1
})

const formRules = {
  activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  productId: [{ required: true, message: '请选择商品', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  groupPrice: [{ required: true, message: '请输入拼团价格', trigger: 'blur' }],
  minPeople: [{ required: true, message: '请输入成团人数', trigger: 'blur' }],
  maxPeople: [{ required: true, message: '请输入最多人数', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      productId: searchForm.productId || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined
    }
    const data = await request.get('/api/group-buying/list', { params })
    if (data) {
      tableData.value = data.records
      pagination.total = data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  Object.assign(searchForm, { activityName: '', productName: '', productId: null, status: null })
  handleSearch()
}

const loadStats = async () => {
  try {
    const data = await request.get('/api/group-buying/stats')
    stats.value = data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadGroups = async () => {
  if (!currentActivity.value.id) return
  
  try {
    const data = await request.get(`/api/group-buying/${currentActivity.value.id}/instances`, {
      params: {
        current: groupsPagination.current,
        size: groupsPagination.size
      }
    })
    groupsList.value = data.records || []
    groupsPagination.total = data.total || 0
  } catch (error) {
    ElMessage.error('加载拼团列表失败')
  }
}

const loadMembers = async (recordId) => {
  try {
    const data = await request.get(`/api/group-buying/instance/${recordId}/members`)
    membersList.value = data || []
    membersDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载成员列表失败')
  }
}

const handleViewGroups = (row) => {
  currentActivity.value = row
  groupsPagination.current = 1
  groupsDialogVisible.value = true
  loadGroups()
}

const handleViewMembers = (row) => {
  loadMembers(row.id)
}

const handleCancelGroup = async (row) => {
  try {
    await ElMessageBox.confirm('确认关闭该拼团实例吗？', '提示', { type: 'warning' })
    await request.put(`/api/group-buying/instance/${row.id}/cancel`)
    ElMessage.success('关闭成功')
    loadGroups()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('关闭失败')
  }
}

const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

const handleBatchEnd = async () => {
  try {
    await ElMessageBox.confirm(`确定结束选中的 ${selectedRows.value.length} 个活动吗？`, '提示', { type: 'warning' })
    const ids = selectedRows.value.map(row => row.id)
    await request.put('/api/group-buying/batch-end', ids)
    ElMessage.success('批量结束成功')
    loadData()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('批量结束失败')
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selectedRows.value.length} 个活动吗？`, '提示', { type: 'warning' })
    const ids = selectedRows.value.map(row => row.id)
    await request.delete('/api/group-buying/batch-delete', { data: ids })
    ElMessage.success('批量删除成功')
    loadData()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('批量删除失败')
  }
}

const calculateProgress = (row) => {
  if (!row.stock || row.stock === 0) return 0
  return Math.min(100, Math.round((row.totalSold / row.stock) * 100))
}

const getProgressColor = (row) => {
  const progress = calculateProgress(row)
  if (progress >= 80) return '#f56c6c' // 销售火爆
  if (progress >= 50) return '#e6a23c' // 销售良好
  return '#67c23a' // 销售正常
}

const getGroupStatusText = (status) => {
  const statusMap = {
    'forming': '拼团中',
    'success': '已成团',
    'failed': '已失败'
  }
  return statusMap[status] || status
}

const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 计算折扣：列表展示
const calcDiscount = (row) => {
  if (!row.originalPrice || !row.groupPrice || row.originalPrice <= row.groupPrice) {
    return '10.0'
  }
  const discount = (row.groupPrice / row.originalPrice) * 10
  return discount.toFixed(1)
}

// 计算折扣：表单预览
const calcFormDiscount = () => {
  if (!form.originalPrice || !form.groupPrice || form.originalPrice <= form.groupPrice) {
    return '10.0'
  }
  const discount = (form.groupPrice / form.originalPrice) * 10
  return discount.toFixed(1)
}

// 显示商品选择器弹窗
const showProductSelector = () => {
  productSelectorVisible.value = true
  productPagination.current = 1
  productSearchKeyword.value = ''
  loadProducts()
}

// 加载商品列表
const loadProducts = async () => {
  try {
    const data = await request.get('/api/product/list', {
      params: {
        current: productPagination.current,
        size: productPagination.size,
        keyword: productSearchKeyword.value || undefined,
        status: 1 // 只显示上架商品
      }
    })
    
    if (data) {
      productList.value = data.records
      productPagination.total = data.total
    }
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载商品列表失败')
  }
}

// 搜索商品（防抖处理）
let searchTimer = null
const searchProducts = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    productPagination.current = 1
    loadProducts()
  }, 500)
}

// 选择商品
const selectProduct = (row) => {
  form.productId = row.id
  form.productName = row.productName
  form.productImage = row.mainImage || ''
  form.originalPrice = row.price || 0
  
  ElMessage.success('商品选择成功')
  productSelectorVisible.value = false
}

// 清除已选商品
const clearProduct = () => {
  form.productId = null
  form.productName = ''
  form.productImage = ''
  form.originalPrice = 0
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    activityName: '',
    productId: null,
    productName: '',
    productImage: '',
    originalPrice: 0,
    groupPrice: 0,
    stock: 0,
    totalSold: 0,
    minPeople: 2,
    maxPeople: 10,
    startTime: null,
    endTime: null,
    status: 1
  })
  dialogVisible.value = true
  if (formRef.value) formRef.value.clearValidate()
}

const handleEdit = async (row) => {
  try {
    const data = await request.get(`/api/group-buying/${row.id}`)
    if (data) {
      isEdit.value = true
      Object.assign(form, data)
      dialogVisible.value = true
      if (formRef.value) formRef.value.clearValidate()
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
}

const handleEnd = async (row) => {
  try {
    await ElMessageBox.confirm('确认结束该拼团活动吗？', '提示', { type: 'warning' })
    await request.put(`/api/group-buying/${row.id}/end`)
    ElMessage.success('操作成功')
    loadData()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该拼团活动吗？', '提示', { type: 'warning' })
    await request.delete(`/api/group-buying/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
    loadStats()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await request.put('/api/group-buying', form)
        ElMessage.success('更新成功')
      } else {
        await request.post('/api/group-buying', form)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadData()
      loadStats()
    } catch (error) {
      ElMessage.error('保存失败')
    }
  })
}

onMounted(() => {
  loadData()
  loadStats()
})
</script>

<style scoped>
.group-buying-page {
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

.search-section {
  margin-bottom: var(--spacing-lg, 20px);
  padding: var(--spacing-lg, 20px);
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: var(--radius-lg, 12px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
}

.actions-section {
  margin-bottom: var(--spacing-lg, 20px);
  display: flex;
  gap: var(--spacing-sm, 12px);
}

.pagination {
  margin-top: var(--spacing-lg, 20px);
  display: flex;
  justify-content: flex-end;
}

.el-table {
  margin-top: var(--spacing-md, 16px);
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
  font-size: 32px;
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

/* 进度条 */
.progress-wrapper {
  padding: 8px 0;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #666;
  margin-bottom: 4px;
}

.progress-detail {
  margin-top: 4px;
  font-size: 11px;
  color: #999;
  text-align: right;
}

/* 团长信息 */
.leader-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.avatar-emoji {
  font-size: 24px;
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.groups-header {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}
</style>
