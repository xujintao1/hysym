<template>
  <div class="rental-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>意见反馈</h2>
      <p class="header-desc">管理用户反馈，支持查看详情、回复和处理状态更新</p>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总反馈数</div>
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
              <div class="metric-label">已回复</div>
              <div class="metric-value success">{{ statistics.replied || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选区域 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable>
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已回复" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.feedbackType" placeholder="全部类型" clearable>
            <el-option label="功能建议" :value="1" />
            <el-option label="问题反馈" :value="2" />
            <el-option label="投诉" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索内容/用户" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadFeedbacks">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card class="table-card">
      <el-table :data="feedbacks" v-loading="loading" stripe >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userNickname" label="用户" width="120" />
        <el-table-column prop="feedbackType" label="类型" width="100" >
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.feedbackType)" size="small">
              {{ getTypeText(row.feedbackType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="反馈内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" >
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
        <el-table-column label="操作" width="180" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="viewDetail(row)">查看</el-button>
            <el-button type="success" size="small" link @click="openReplyDialog(row)" v-if="row.status !== 2">回复</el-button>
            <el-button type="danger" size="small" link @click="deleteFeedback(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadFeedbacks"
        @current-change="loadFeedbacks"
        class="pagination"
      />
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="反馈详情" width="600px">
      <el-descriptions :column="2" border v-if="currentFeedback">
        <el-descriptions-item label="用户">{{ currentFeedback.userNickname }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentFeedback.userPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ getTypeText(currentFeedback.feedbackType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(currentFeedback.status) }}</el-descriptions-item>
        <el-descriptions-item label="提交时间" :span="2">{{ currentFeedback.createTime }}</el-descriptions-item>
        <el-descriptions-item label="联系方式" :span="2">{{ currentFeedback.contactInfo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="反馈内容" :span="2">{{ currentFeedback.content }}</el-descriptions-item>
        <el-descriptions-item label="图片" :span="2" v-if="currentFeedback.images">
          <div class="image-preview">
            <el-image 
              v-for="(img, idx) in currentFeedback.images.split(',')" 
              :key="idx"
              :src="img" 
              :preview-src-list="currentFeedback.images.split(',')"
              fit="cover"
              class="preview-img"
            />
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="回复内容" :span="2" v-if="currentFeedback.replyContent">
          {{ currentFeedback.replyContent }}
        </el-descriptions-item>
        <el-descriptions-item label="回复时间" :span="2" v-if="currentFeedback.replyTime">
          {{ currentFeedback.replyTime }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="回复反馈" width="500px">
      <el-form :model="replyForm" label-width="80px">
        <el-form-item label="反馈内容">
          <div class="feedback-preview">{{ currentFeedback?.content }}</div>
        </el-form-item>
        <el-form-item label="回复内容" required>
          <el-input 
            v-model="replyForm.replyContent" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入回复内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply" :loading="submitting">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Clock, Loading, CircleCheck } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const feedbacks = ref([])
const total = ref(0)
const statistics = ref({})
const detailVisible = ref(false)
const replyVisible = ref(false)
const currentFeedback = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  status: null,
  feedbackType: null,
  keyword: ''
})

const replyForm = reactive({
  replyContent: ''
})

// 加载反馈列表
const loadFeedbacks = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/feedback/list', { params: queryParams })
    // request拦截器已处理，直接返回data
    if (res && res.records) {
      feedbacks.value = res.records
      total.value = res.total
    }
  } catch (error) {
    console.error('加载反馈列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载统计
const loadStatistics = async () => {
  try {
    const res = await request.get('/api/feedback/statistics')
    if (res) {
      statistics.value = res
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 重置查询
const resetQuery = () => {
  queryParams.status = null
  queryParams.feedbackType = null
  queryParams.keyword = ''
  queryParams.page = 1
  loadFeedbacks()
}

// 查看详情
const viewDetail = (row) => {
  router.push(`/system/feedback/detail/${row.id}`)
}

// 打开回复弹窗
const openReplyDialog = (row) => {
  currentFeedback.value = row
  replyForm.replyContent = ''
  replyVisible.value = true
}

// 提交回复
const submitReply = async () => {
  if (!replyForm.replyContent.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submitting.value = true
  try {
    await request.post(`/api/feedback/reply/${currentFeedback.value.id}`, {
      replyContent: replyForm.replyContent
    })
    ElMessage.success('回复成功')
    replyVisible.value = false
    loadFeedbacks()
    loadStatistics()
  } catch (error) {
    // 错误已被拦截器处理
  } finally {
    submitting.value = false
  }
}

// 删除反馈
const deleteFeedback = (row) => {
  console.log('=== 删除反馈按钮被点击 ===', row.id)
  ElMessageBox.confirm('确定要删除这条反馈吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    console.log('=== 用户确认删除反馈 ===', row.id)
    try {
      console.log('=== 发送DELETE请求 ===', `/api/feedback/${row.id}`)
      const res = await request.delete(`/api/feedback/${row.id}`)
      console.log('=== 删除响应 ===', res)
      ElMessage.success('删除成功')
      loadFeedbacks()
      loadStatistics()
    } catch (error) {
      console.error('=== 删除失败 ===', error)
    }
  }).catch((err) => {
    console.log('=== 用户取消删除 ===', err)
  })
}

// 辅助函数
const getTypeText = (type) => {
  const map = { 1: '功能建议', 2: '问题反馈', 3: '投诉', 4: '其他' }
  return map[type] || '其他'
}

const getTypeTagType = (type) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger', 4: 'info' }
  return map[type] || 'info'
}

// 时间格式化
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').substring(0, 19)
}

const getStatusText = (status) => {
  const map = { 0: '待处理', 1: '处理中', 2: '已回复', 3: '已关闭' }
  return map[status] || '未知'
}

const getStatusTagType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

onMounted(() => {
  loadFeedbacks()
  loadStatistics()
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

.image-preview {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.preview-img {
  width: 80px;
  height: 80px;
  border-radius: 4px;
}

.feedback-preview {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  color: #606266;
  line-height: 1.6;
}
</style>
