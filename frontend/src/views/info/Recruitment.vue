<template>
  <div class="recruitment-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>招聘审核</h2>
      <p class="header-desc">审核商户发布的店员招聘信息</p>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Document /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总招聘数</div>
              <div class="metric-value">{{ statistics.total || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">待审核</div>
              <div class="metric-value warning">{{ statistics.pending || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%)">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已通过</div>
              <div class="metric-value success">{{ statistics.approved || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%)">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已拒绝</div>
              <div class="metric-value danger">{{ statistics.rejected || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选区域 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已下架" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="职位/店铺名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="shopName" label="店铺" min-width="120" show-overflow-tooltip />
        <el-table-column prop="title" label="职位" min-width="120" show-overflow-tooltip />
        <el-table-column prop="jobType" label="类型" width="80" />
        <el-table-column label="薪资" min-width="140">
          <template #default="{ row }">
            <span v-if="row.salaryMin && row.salaryMax" class="salary-text">
              ¥{{ row.salaryMin }}-{{ row.salaryMax }}/{{ row.salaryUnit }}
            </span>
            <span v-else>面议</span>
          </template>
        </el-table-column>
        <el-table-column prop="headcount" label="人数" width="70" align="center" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="70" align="center" />
        <el-table-column label="发布时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 0" type="success" size="small" link @click="handleAudit(row, true)">通过</el-button>
            <el-button v-if="row.status === 0" type="danger" size="small" link @click="handleAudit(row, false)">拒绝</el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
    </el-card>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" :title="auditApproved ? '审核通过' : '审核拒绝'" width="400px">
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="审核备注">
          <el-input v-model="auditForm.remark" type="textarea" :rows="3" :placeholder="auditApproved ? '可选填写备注' : '请填写拒绝原因'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button :type="auditApproved ? 'success' : 'danger'" @click="submitAudit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Clock, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

// 搜索表单
const searchForm = reactive({
  status: null,
  keyword: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const statistics = ref({})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 审核弹窗
const auditVisible = ref(false)
const auditApproved = ref(true)
const currentRow = ref(null)
const auditForm = reactive({
  remark: ''
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    const res = await request.get('/api/admin/recruitment', { params })
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

// 加载统计
const loadStatistics = async () => {
  try {
    const res = await request.get('/api/admin/recruitment/statistics')
    if (res) {
      statistics.value = res
    }
  } catch (error) {
    // 统计接口可选，失败不影响主流程
    statistics.value = { total: 0, pending: 0, approved: 0, rejected: 0 }
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadData()
}

// 重置
const resetSearch = () => {
  searchForm.status = null
  searchForm.keyword = ''
  handleSearch()
}

// 查看详情 - 跳转到详情页
const handleView = (row) => {
  router.push(`/info/recruitment/detail/${row.id}`)
}

// 审核
const handleAudit = (row, approved) => {
  currentRow.value = row
  auditApproved.value = approved
  auditForm.remark = ''
  auditVisible.value = true
}

// 提交审核
const submitAudit = async () => {
  if (!auditApproved.value && !auditForm.remark) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  
  try {
    await request.post(`/api/admin/recruitment/${currentRow.value.id}/audit`, {
      approved: auditApproved.value,
      remark: auditForm.remark
    })
    ElMessage.success(auditApproved.value ? '审核通过' : '已拒绝')
    auditVisible.value = false
    loadData()
    loadStatistics()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该招聘信息吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/api/admin/recruitment/${row.id}`)
      ElMessage.success('删除成功')
      loadData()
      loadStatistics()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 状态样式
const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已下架' }
  return map[status] || '未知'
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  loadData()
  loadStatistics()
})
</script>

<style scoped>
.recruitment-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 120px);
}

.page-header {
  margin-bottom: 24px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #2c3e50;
  font-weight: 600;
}

.header-desc {
  margin: 0;
  font-size: 14px;
  color: #6c757d;
}

/* 指标卡片 */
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

.metric-value.warning { color: #e6a23c; }
.metric-value.success { color: #67c23a; }
.metric-value.danger { color: #f56c6c; }

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
}

/* 表格卡片 */
.table-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
}

.salary-text {
  color: #f56c6c;
  font-weight: 500;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
