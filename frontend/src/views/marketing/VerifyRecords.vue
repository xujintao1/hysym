<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>核销记录</h2>
      <p class="header-desc">查看活动核销统计和详细记录</p>
    </div>

    <!-- 统计面板 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-today">
          <div class="stat-value">{{ stats.todayVerified || 0 }}</div>
          <div class="stat-label">今日核销</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-week">
          <div class="stat-value">{{ stats.weekVerified || 0 }}</div>
          <div class="stat-label">本周核销</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-month">
          <div class="stat-value">{{ stats.monthVerified || 0 }}</div>
          <div class="stat-label">本月核销</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-total">
          <div class="stat-value">{{ stats.totalVerified || 0 }}</div>
          <div class="stat-label">累计核销</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-select v-model="searchForm.verifierId" placeholder="核销员" clearable style="width: 100%">
              <el-option
                v-for="item in verifierList"
                :key="item.id"
                :label="item.nickname || item.phone"
                :value="item.id"
              />
            </el-select>
          </el-col>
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
          <el-col :span="5">
            <el-input v-model="searchForm.voucherCode" placeholder="券码" clearable />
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
          <el-col :span="4">
            <el-button type="primary" @click="handleSearch" icon="Search">搜索</el-button>
            <el-button @click="handleReset" icon="Refresh">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 操作按钮 -->
      <div class="actions-section">
        <el-button type="success" @click="handleExport" icon="Download">导出报表</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="voucherCode" label="券码" width="140">
          <template #default="{ row }">
            <el-tag size="small">{{ row.voucherCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="activityTitle" label="活动名称" min-width="150" show-overflow-tooltip />
        <el-table-column label="用户" min-width="130">
          <template #default="{ row }">
            <div>{{ row.userName || '用户' + row.userId }}</div>
            <div class="sub-text">{{ row.userPhone || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="核销员" min-width="130">
          <template #default="{ row }">
            <div>{{ row.verifierName || '-' }}</div>
            <div class="sub-text">ID: {{ row.checkedBy || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="报名时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="核销时间" width="160">
          <template #default="{ row }">
            <span class="verify-time">{{ formatDateTime(row.checkInTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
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

    <!-- 核销员绩效排行 -->
    <el-card class="admin-table-card rank-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>核销员绩效排行（本月）</span>
          <el-button type="text" @click="loadRankData">刷新</el-button>
        </div>
      </template>
      <el-table :data="rankData" stripe>
        <el-table-column label="排名" width="80" align="center">
          <template #default="{ $index }">
            <span :class="['rank-num', $index < 3 ? 'top-rank' : '']">{{ $index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="verifierName" label="核销员" />
        <el-table-column prop="todayCount" label="今日" width="100" align="center" />
        <el-table-column prop="weekCount" label="本周" width="100" align="center" />
        <el-table-column prop="monthCount" label="本月" width="100" align="center" />
        <el-table-column prop="totalCount" label="累计" width="100" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const activityList = ref([])
const verifierList = ref([])
const rankData = ref([])

const stats = reactive({
  todayVerified: 0,
  weekVerified: 0,
  monthVerified: 0,
  totalVerified: 0
})

const searchForm = reactive({
  verifierId: null,
  activityId: null,
  voucherCode: '',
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

// 加载核销员列表
const loadVerifierList = async () => {
  try {
    const data = await request.get('/api/user/page', {
      params: { current: 1, size: 100, role: 'verifier' }
    })
    if (data && data.records) {
      verifierList.value = data.records
    }
  } catch (error) {
    console.error('加载核销员列表失败:', error)
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const data = await request.get('/api/activity-signup/verify-stats')
    if (data) {
      Object.assign(stats, data)
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 加载核销记录
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      verifierId: searchForm.verifierId || undefined,
      activityId: searchForm.activityId || undefined,
      voucherCode: searchForm.voucherCode || undefined,
      isCheckedIn: 1  // 只查询已核销的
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

// 加载排行数据
const loadRankData = async () => {
  try {
    const data = await request.get('/api/activity-signup/verifier-rank')
    if (data) {
      rankData.value = data
    }
  } catch (error) {
    console.error('加载排行失败:', error)
    // 显示模拟数据
    rankData.value = []
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  Object.assign(searchForm, {
    verifierId: null,
    activityId: null,
    voucherCode: '',
    dateRange: null
  })
  handleSearch()
}

const handleExport = async () => {
  try {
    ElMessage.info('正在导出数据...')
    
    // 构建查询参数（获取所有数据，不分页）
    const params = {
      current: 1,
      size: 9999, // 获取所有数据
      verifierId: searchForm.verifierId || undefined,
      activityId: searchForm.activityId || undefined,
      voucherCode: searchForm.voucherCode || undefined,
      isCheckedIn: 1  // 只查询已核销的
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
      '核销员': item.verifierName || '',
      '活动名称': item.activityTitle || '',
      '用户名': item.userName || '',
      '手机号': item.userPhone || '',
      '核销码': item.voucherCode || '',
      '核销时间': formatDateTime(item.checkInTime) || '',
      '报名时间': formatDateTime(item.createdAt) || ''
    }))
    
    // 创建工作簿
    const worksheet = XLSX.utils.json_to_sheet(excelData)
    const workbook = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(workbook, worksheet, '核销记录')
    
    // 导出文件
    const fileName = `活动核销记录_${new Date().toLocaleDateString().replace(/\//g, '-')}.xlsx`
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
  loadVerifierList()
  loadStats()
  loadData()
  loadRankData()
})
</script>

<style scoped>
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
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

.stat-today {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-week {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-month {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-total {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.search-section {
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: 12px;
  border: 1px solid #e4e7ed;
}

.actions-section {
  margin-bottom: 16px;
}

.sub-text {
  font-size: 12px;
  color: #909399;
}

.verify-time {
  color: #67c23a;
  font-weight: 500;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.rank-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rank-num {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  border-radius: 50%;
  background: #f0f2f5;
  color: #606266;
  font-weight: 500;
}

.top-rank {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}
</style>
