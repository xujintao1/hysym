<template>
  <div class="rental-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>商户报修管理</h2>
      <p class="header-desc">管理商户提交的维修申请，支持查看详情、处理和状态更新</p>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Tools /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总报修数</div>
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
              <div class="metric-label">待处理</div>
              <div class="metric-value warning">{{ statistics.pending || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><Loading /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">处理中</div>
              <div class="metric-value info">{{ statistics.processing || 0 }}</div>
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
              <div class="metric-label">已完成</div>
              <div class="metric-value success">{{ statistics.completed || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选区域 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable>
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.repairType" placeholder="全部类型" clearable>
            <el-option label="设备故障" :value="1" />
            <el-option label="环境问题" :value="2" />
            <el-option label="安全隐患" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索标题/店铺" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadRepairs">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card class="table-card">
      <el-table :data="repairs" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="shopName" label="店铺名称" width="150" />
        <el-table-column prop="floor" label="楼层" width="80" align="center">
          <template #default="{ row }">
            {{ row.floor || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="店铺位置" width="120" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.shopAddress || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="repairType" label="报修类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.repairType)" size="small">
              {{ getTypeText(row.repairType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="问题标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="viewDetail(row)">查看</el-button>
            <el-button type="success" size="small" link @click="openHandleDialog(row)" v-if="row.status !== 2">处理</el-button>
            <el-button type="danger" size="small" link @click="deleteRepair(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadRepairs"
        @current-change="loadRepairs"
        class="pagination"
      />
    </el-card>

    <!-- 处理弹窗 -->
    <el-dialog v-model="handleVisible" title="处理报修" width="500px">
      <el-form :model="handleForm" label-width="80px">
        <el-form-item label="问题描述">
          <div class="feedback-preview">{{ currentRepair?.content }}</div>
        </el-form-item>
        <el-form-item label="处理状态" required>
          <el-radio-group v-model="handleForm.status">
            <el-radio :label="1">处理中</el-radio>
            <el-radio :label="2">已完成</el-radio>
            <el-radio :label="3">已关闭</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="回复内容" required>
          <el-input 
            v-model="handleForm.replyContent" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入处理结果或回复内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { Tools, Clock, Loading, CircleCheck } from '@element-plus/icons-vue'
import { getRepairList, handleRepair, deleteRepair as deleteRepairApi } from '@/api/merchant'

const router = useRouter()
const loading = ref(false)
const repairs = ref([])
const total = ref(0)
const handleVisible = ref(false)
const submitting = ref(false)
const currentRepair = ref(null)

const queryParams = reactive({
  page: 1,
  size: 20,
  status: null,
  repairType: null,
  keyword: ''
})

const handleForm = reactive({
  id: null,
  status: 1,
  replyContent: ''
})

// 统计数据
const statistics = computed(() => {
  return {
    total: repairs.value.length,
    pending: repairs.value.filter(r => r.status === 0).length,
    processing: repairs.value.filter(r => r.status === 1).length,
    completed: repairs.value.filter(r => r.status === 2).length
  }
})

// 加载报修列表
const loadRepairs = async () => {
  loading.value = true
  try {
    const res = await getRepairList(queryParams)
    repairs.value = res.list || []
    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('获取报修列表失败')
  } finally {
    loading.value = false
  }
}

// 重置查询
const resetQuery = () => {
  queryParams.status = null
  queryParams.repairType = null
  queryParams.keyword = ''
  loadRepairs()
}

// 查看详情
const viewDetail = (row) => {
  router.push(`/system/merchant-repair/detail/${row.id}`)
}

// 打开处理对话框
const openHandleDialog = (row) => {
  currentRepair.value = row
  handleForm.id = row.id
  handleForm.status = row.status === 0 ? 1 : row.status
  handleForm.replyContent = ''
  handleVisible.value = true
}

// 提交处理
const submitHandle = async () => {
  if (!handleForm.replyContent) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submitting.value = true
  try {
    await handleRepair(handleForm)
    ElMessage.success('处理成功')
    handleVisible.value = false
    loadRepairs()
  } catch (error) {
    ElMessage.error(error.message || '处理失败')
  } finally {
    submitting.value = false
  }
}

// 删除报修
const deleteRepair = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条报修记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteRepairApi(row.id)
    ElMessage.success('删除成功')
    loadRepairs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 获取类型文本
const getTypeText = (type) => {
  const map = { 1: '设备故障', 2: '环境问题', 3: '安全隐患', 4: '其他' }
  return map[type] || '未知'
}

// 获取类型标签类型
const getTypeTagType = (type) => {
  const map = { 1: 'danger', 2: 'warning', 3: 'danger', 4: '' }
  return map[type] || ''
}

// 获取状态文本
const getStatusText = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已关闭' }
  return map[status] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const map = { 0: 'warning', 1: '', 2: 'success', 3: 'info' }
  return map[status] || ''
}

// 时间格式化
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  loadRepairs()
})
</script>

<style scoped>
.rental-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 120px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.metric-value.success { color: #67c23a; }
.metric-value.info { color: #409eff; }
.metric-value.warning { color: #e6a23c; }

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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.feedback-preview {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
  color: #606266;
  line-height: 1.5;
  max-height: 100px;
  overflow-y: auto;
}
</style>
