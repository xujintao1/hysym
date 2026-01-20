<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>活动报名记录</h2>
      <p class="header-desc">查看用户活动报名情况，包括报名详情和核销状态</p>
    </div>

    <!-- 统计面板 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ stats.totalSignups || 0 }}</div>
          <div class="stat-label">累计报名</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-pending">
          <div class="stat-value">{{ stats.pendingVerify || 0 }}</div>
          <div class="stat-label">待核销</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-verified">
          <div class="stat-value">{{ stats.verified || 0 }}</div>
          <div class="stat-label">已核销</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-today">
          <div class="stat-value">{{ stats.todaySignups || 0 }}</div>
          <div class="stat-label">今日报名</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-select v-model="searchForm.activityId" placeholder="选择活动" clearable style="width: 100%">
              <el-option
                v-for="item in activityList"
                :key="item.id"
                :label="item.title"
                :value="item.id"
              />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.checkStatus" placeholder="核销状态" clearable>
              <el-option label="待核销" :value="0" />
              <el-option label="已核销" :value="1" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-input v-model="searchForm.keyword" placeholder="用户名/手机号" clearable />
          </el-col>
          <el-col :span="5">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 100%"
            />
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="handleSearch" icon="Search">搜索</el-button>
            <el-button @click="handleReset" icon="Refresh">重置</el-button>
            <el-button type="success" @click="handleExport" icon="Download">导出</el-button>
          </el-col>
        </el-row>
      </div>

      <!-- Tab标签 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all">
          <template #label>
            全部 <el-badge :value="stats.totalSignups" :max="999" class="tab-badge" />
          </template>
        </el-tab-pane>
        <el-tab-pane label="待核销" name="pending">
          <template #label>
            待核销 <el-badge :value="stats.pendingVerify" :max="999" class="tab-badge" type="warning" />
          </template>
        </el-tab-pane>
        <el-tab-pane label="已核销" name="verified">
          <template #label>
            已核销 <el-badge :value="stats.verified" :max="999" class="tab-badge" type="success" />
          </template>
        </el-tab-pane>
      </el-tabs>

      <!-- 数据表格 -->
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="activityTitle" label="活动名称" min-width="150" show-overflow-tooltip />
        <el-table-column label="用户信息" min-width="150">
          <template #default="{ row }">
            <div class="user-info">
              <div class="user-name">{{ row.userName || '用户' + row.userId }}</div>
              <div class="user-phone">{{ row.userPhone || '-' }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="voucherCode" label="券码" width="140">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.voucherCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="核销状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isCheckedIn" type="success">已核销</el-tag>
            <el-tag v-else type="warning">待核销</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="核销时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.checkInTime) }}</template>
        </el-table-column>
        <el-table-column label="核销员" width="100">
          <template #default="{ row }">{{ row.verifierName || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">详情</el-button>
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
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="报名详情" width="600px">
      <el-descriptions :column="2" border v-if="currentSignup">
        <el-descriptions-item label="活动名称" :span="2">
          {{ currentSignup.activityTitle }}
        </el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentSignup.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户昵称">{{ currentSignup.userName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户手机">{{ currentSignup.userPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="券码">
          <el-tag>{{ currentSignup.voucherCode }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="报名时间" :span="2">
          {{ formatDateTime(currentSignup.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="核销状态">
          <el-tag v-if="currentSignup.isCheckedIn" type="success">已核销</el-tag>
          <el-tag v-else type="warning">待核销</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="核销时间">
          {{ formatDateTime(currentSignup.checkInTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="核销员" :span="2">
          {{ currentSignup.verifierName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentSignup.remark || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const activityList = ref([])
const activeTab = ref('all')
const detailVisible = ref(false)
const currentSignup = ref(null)

const stats = reactive({
  totalSignups: 0,
  pendingVerify: 0,
  verified: 0,
  todaySignups: 0
})

const searchForm = reactive({
  activityId: null,
  checkStatus: null,
  keyword: '',
  dateRange: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 加载活动列表
const loadActivityList = async () => {
  try {
    const data = await request.get('/api/promotion/list', {
      params: { current: 1, size: 100, status: 1 }
    })
    if (data && data.records) {
      activityList.value = data.records
    }
  } catch (error) {
    console.error('加载活动列表失败:', error)
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const data = await request.get('/api/activity-signup/stats')
    if (data) {
      Object.assign(stats, data)
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      activityId: searchForm.activityId || undefined,
      keyword: searchForm.keyword || undefined
    }
    
    // Tab筛选
    if (activeTab.value === 'pending') {
      params.isCheckedIn = 0
    } else if (activeTab.value === 'verified') {
      params.isCheckedIn = 1
    } else if (searchForm.checkStatus !== null) {
      params.isCheckedIn = searchForm.checkStatus
    }
    
    // 日期范围
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0].toISOString().split('T')[0]
      params.endDate = searchForm.dateRange[1].toISOString().split('T')[0]
    }
    
    const data = await request.get('/api/activity-signup/list', { params })
    if (data) {
      tableData.value = data.records || []
      pagination.total = data.total || 0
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
  Object.assign(searchForm, {
    activityId: null,
    checkStatus: null,
    keyword: '',
    dateRange: null
  })
  activeTab.value = 'all'
  handleSearch()
}

const handleTabChange = () => {
  pagination.current = 1
  loadData()
}

const handleViewDetail = (row) => {
  currentSignup.value = row
  detailVisible.value = true
}

const handleExport = async () => {
  try {
    ElMessage.info('正在导出数据...')
    
    // 构建查询参数（获取所有数据，不分页）
    const params = {
      current: 1,
      size: 9999, // 获取所有数据
      activityId: searchForm.activityId || undefined,
      keyword: searchForm.keyword || undefined
    }
    
    // Tab筛选
    if (activeTab.value === 'pending') {
      params.isCheckedIn = 0
    } else if (activeTab.value === 'verified') {
      params.isCheckedIn = 1
    } else if (searchForm.checkStatus !== null) {
      params.isCheckedIn = searchForm.checkStatus
    }
    
    // 日期范围
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0].toISOString().split('T')[0]
      params.endDate = searchForm.dateRange[1].toISOString().split('T')[0]
    }
    
    // 获取数据
    const data = await request.get('/api/activity-signup/list', { params })
    const records = data.records || []
    
    if (records.length === 0) {
      ElMessage.warning('没有可导出的数据')
      return
    }
    
    // 动态导入 xlsx
    const XLSX = await import('xlsx')
    
    // 构建Excel数据
    const excelData = records.map((item, index) => ({
      '序号': index + 1,
      '活动名称': item.activityTitle || '',
      '用户名': item.userName || '',
      '手机号': item.userPhone || '',
      '核销码': item.voucherCode || '',
      '报名时间': formatDateTime(item.createdAt) || '',
      '核销状态': item.isCheckedIn ? '已核销' : '待核销',
      '核销时间': formatDateTime(item.checkInTime) || '',
      '核销员': item.verifierName || ''
    }))
    
    // 创建工作簿
    const worksheet = XLSX.utils.json_to_sheet(excelData)
    const workbook = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(workbook, worksheet, '报名记录')
    
    // 导出文件
    const fileName = `活动报名记录_${new Date().toLocaleDateString().replace(/\//g, '-')}.xlsx`
    XLSX.writeFile(workbook, fileName)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  loadActivityList()
  loadStats()
  loadData()
})
</script>

<style scoped>
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
}

.stat-card :deep(.el-card__body) {
  padding: 20px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 8px;
}

.stat-pending {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-verified {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-today {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.search-section {
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: 12px;
  border: 1px solid #e4e7ed;
}

.user-info {
  line-height: 1.5;
}

.user-name {
  font-weight: 500;
  color: #303133;
}

.user-phone {
  font-size: 12px;
  color: #909399;
}

.tab-badge {
  margin-left: 5px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
