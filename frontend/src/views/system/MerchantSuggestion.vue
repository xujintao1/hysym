<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>商户建议管理</h2>
      <p class="header-desc">管理商户提交的意见建议，支持查看详情、回复和状态更新</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ statistics.total || 0 }}</div>
          <div class="stat-label">总建议数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card warning">
          <div class="stat-value">{{ statistics.pending || 0 }}</div>
          <div class="stat-label">待处理</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card info">
          <div class="stat-value">{{ statistics.viewed || 0 }}</div>
          <div class="stat-label">已查阅</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card success">
          <div class="stat-value">{{ statistics.adopted || 0 }}</div>
          <div class="stat-label">已采纳</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选区域 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable>
            <el-option label="待处理" :value="0" />
            <el-option label="已查阅" :value="1" />
            <el-option label="已采纳" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.suggestionType" placeholder="全部类型" clearable>
            <el-option label="功能建议" :value="1" />
            <el-option label="服务改进" :value="2" />
            <el-option label="活动建议" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索标题/店铺" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadSuggestions">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card class="table-card">
      <el-table :data="suggestions" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="shopName" label="店铺名称" width="150" />
        <el-table-column prop="suggestionType" label="建议类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.suggestionType)" size="small">
              {{ getTypeText(row.suggestionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="建议标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="contactInfo" label="联系方式" width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="viewDetail(row)">查看</el-button>
            <el-button type="success" size="small" link @click="openHandleDialog(row)" v-if="row.status !== 2">处理</el-button>
            <el-button type="danger" size="small" link @click="deleteSuggestion(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadSuggestions"
        @current-change="loadSuggestions"
        class="pagination"
      />
    </el-card>

    <!-- 处理弹窗 -->
    <el-dialog v-model="handleVisible" title="处理建议" width="500px">
      <el-form :model="handleForm" label-width="80px">
        <el-form-item label="建议内容">
          <div class="feedback-preview">{{ currentSuggestion?.content }}</div>
        </el-form-item>
        <el-form-item label="处理状态" required>
          <el-radio-group v-model="handleForm.status">
            <el-radio :label="1">已查阅</el-radio>
            <el-radio :label="2">已采纳</el-radio>
            <el-radio :label="3">已关闭</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="回复内容" required>
          <el-input 
            v-model="handleForm.replyContent" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入处理意见或回复内容"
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
import { getSuggestionList, handleSuggestion, deleteSuggestion as deleteSuggestionApi } from '@/api/merchant'

const router = useRouter()
const loading = ref(false)
const suggestions = ref([])
const total = ref(0)
const handleVisible = ref(false)
const submitting = ref(false)
const currentSuggestion = ref(null)

const queryParams = reactive({
  page: 1,
  size: 20,
  status: null,
  suggestionType: null,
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
    total: suggestions.value.length,
    pending: suggestions.value.filter(s => s.status === 0).length,
    viewed: suggestions.value.filter(s => s.status === 1).length,
    adopted: suggestions.value.filter(s => s.status === 2).length
  }
})

// 加载建议列表
const loadSuggestions = async () => {
  loading.value = true
  try {
    const res = await getSuggestionList(queryParams)
    suggestions.value = res.list || []
    total.value = res.total || 0
  } catch (error) {
    ElMessage.error('获取建议列表失败')
  } finally {
    loading.value = false
  }
}

// 重置查询
const resetQuery = () => {
  queryParams.status = null
  queryParams.suggestionType = null
  queryParams.keyword = ''
  loadSuggestions()
}

// 查看详情
const viewDetail = (row) => {
  router.push(`/system/merchant-suggestion/detail/${row.id}`)
}

// 打开处理对话框
const openHandleDialog = (row) => {
  currentSuggestion.value = row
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
    await handleSuggestion(handleForm)
    ElMessage.success('处理成功')
    handleVisible.value = false
    loadSuggestions()
  } catch (error) {
    ElMessage.error(error.message || '处理失败')
  } finally {
    submitting.value = false
  }
}

// 删除建议
const deleteSuggestion = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条建议记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteSuggestionApi(row.id)
    ElMessage.success('删除成功')
    loadSuggestions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 获取类型文本
const getTypeText = (type) => {
  const map = { 1: '功能建议', 2: '服务改进', 3: '活动建议', 4: '其他' }
  return map[type] || '未知'
}

// 获取类型标签类型
const getTypeTagType = (type) => {
  const map = { 1: 'primary', 2: 'success', 3: 'warning', 4: '' }
  return map[type] || ''
}

// 获取状态文本
const getStatusText = (status) => {
  const map = { 0: '待处理', 1: '已查阅', 2: '已采纳', 3: '已关闭' }
  return map[status] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const map = { 0: 'warning', 1: '', 2: 'success', 3: 'info' }
  return map[status] || ''
}

onMounted(() => {
  loadSuggestions()
})
</script>

<style scoped>
.admin-page-container {
  padding: 24px;
}

.admin-page-header {
  margin-bottom: 24px;
}

.admin-page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.header-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.stat-card.warning .stat-value {
  color: #e6a23c;
}

.stat-card.info .stat-value {
  color: #409eff;
}

.stat-card.success .stat-value {
  color: #67c23a;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.filter-card {
  margin-bottom: 16px;
}

.pagination {
  margin-top: 16px;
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
