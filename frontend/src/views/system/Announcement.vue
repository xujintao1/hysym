<template>
  <div class="rental-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>公告管理</h2>
      <p class="header-desc">管理系统公告、活动公告和通知，支持发布、编辑、置顶和上下架</p>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Bell /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总公告数</div>
              <div class="metric-value">{{ statistics.total || 0 }}</div>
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
              <div class="metric-label">已上架</div>
              <div class="metric-value success">{{ statistics.online || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #bdc3c7 0%, #2c3e50 100%)">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已下架</div>
              <div class="metric-value info">{{ statistics.offline || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><View /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总浏览量</div>
              <div class="metric-value warning">{{ statistics.views || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 操作栏 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="目标用户">
          <el-select v-model="queryParams.targetType" placeholder="全部" clearable>
            <el-option label="用户端" value="USER" />
            <el-option label="商户端" value="MERCHANT" />
            <el-option label="全部" value="ALL" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.category" placeholder="全部分类" clearable>
            <el-option label="系统公告" value="SYSTEM" />
            <el-option label="活动公告" value="ACTIVITY" />
            <el-option label="通知" value="NOTICE" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable>
            <el-option label="已上架" :value="1" />
            <el-option label="已下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="搜索标题" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadAnnouncements">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="success" @click="openCreateDialog">发布公告</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card class="table-card">
      <el-table :data="announcements" v-loading="loading" stripe >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="targetType" label="目标用户" width="100" >
          <template #default="{ row }">
            <el-tag :type="getTargetTypeTagType(row.targetType)" size="small">
              {{ getTargetTypeText(row.targetType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100" >
          <template #default="{ row }">
            <el-tag :type="getCategoryTagType(row.category)" size="small">
              {{ getCategoryText(row.category) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="置顶" width="80" >
          <template #default="{ row }">
            <el-tag v-if="row.isTop" type="danger" size="small">置顶</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" >
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="阅读量" width="100" />
        <el-table-column prop="publishTime" label="发布时间" width="170" />
        <el-table-column label="操作" width="260" fixed="right" >
          <template #default="{ row }">
            <el-button type="info" size="small" link @click="viewAnnouncement(row)">查看</el-button>
            <el-button type="primary" size="small" link @click="editAnnouncement(row)">编辑</el-button>
            <el-button :type="row.isTop ? 'warning' : 'success'" size="small" link @click="toggleTop(row)">
              {{ row.isTop ? '取消置顶' : '置顶' }}
            </el-button>
            <el-button :type="row.status === 1 ? 'warning' : 'success'" size="small" link @click="toggleStatus(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button type="danger" size="small" link @click="deleteAnnouncement(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadAnnouncements"
        @current-change="loadAnnouncements"
        class="pagination"
      />
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="700px">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="系统公告" value="SYSTEM" />
            <el-option label="活动公告" value="ACTIVITY" />
            <el-option label="通知" value="NOTICE" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标用户" prop="targetType">
          <el-select v-model="form.targetType" placeholder="请选择目标用户">
            <el-option label="用户端" value="USER" />
            <el-option label="商户端" value="MERCHANT" />
            <el-option label="全部" value="ALL" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
        </el-form-item>
        <el-form-item label="封面图片">
          <el-input v-model="form.coverImage" placeholder="图片URL（可选）" />
        </el-form-item>
        <el-form-item label="发布时间">
          <el-date-picker 
            v-model="form.publishTime" 
            type="datetime" 
            placeholder="选择发布时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, CircleCheck, CircleClose, View } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const announcements = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  targetType: null,
  category: null,
  status: null,
  keyword: ''
})

const form = reactive({
  id: null,
  title: '',
  category: 'SYSTEM',
  targetType: 'USER',
  content: '',
  coverImage: '',
  publishTime: null,
  sortOrder: 0,
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

// 统计数据
const statistics = ref({
  total: 0,
  online: 0,
  offline: 0,
  views: 0
})

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await request.get('/api/announcement/admin/statistics')
    if (res) {
      statistics.value = res
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载列表
const loadAnnouncements = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/announcement/admin/list', { params: queryParams })
    if (res && res.records) {
      announcements.value = res.records
      total.value = res.total
    }
  } catch (error) {
    console.error('加载公告列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 重置查询
const resetQuery = () => {
  queryParams.targetType = null
  queryParams.category = null
  queryParams.status = null
  queryParams.keyword = ''
  queryParams.page = 1
  loadAnnouncements()
}

// 查看详情
const viewAnnouncement = (row) => {
  router.push(`/system/announcement/detail/${row.id}`)
}

// 打开创建弹窗
const openCreateDialog = () => {
  router.push('/system/announcement/add')
}

// 编辑
const editAnnouncement = (row) => {
  router.push(`/system/announcement/edit/${row.id}`)
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true

    if (isEdit.value) {
      await request.put(`/api/announcement/${form.id}`, form)
    } else {
      await request.post('/api/announcement', form)
    }

    ElMessage.success(isEdit.value ? '更新成功' : '发布成功')
    dialogVisible.value = false
    loadAnnouncements()
  } catch (error) {
    // 错误已被拦截器处理
  } finally {
    submitting.value = false
  }
}

// 切换置顶
const toggleTop = async (row) => {
  try {
    const res = await request.put(`/api/announcement/${row.id}/top`)
    ElMessage.success(res || '操作成功')
    loadAnnouncements()
  } catch (error) {
    // 错误已被拦截器处理
  }
}

// 切换状态
const toggleStatus = async (row) => {
  try {
    const res = await request.put(`/api/announcement/${row.id}/status`)
    ElMessage.success(res || '操作成功')
    loadAnnouncements()
    loadStatistics()
  } catch (error) {
    // 错误已被拦截器处理
  }
}

// 删除
const deleteAnnouncement = (row) => {
  console.log('=== 删除按钮被点击 ===', row.id)
  ElMessageBox.confirm('确定要删除这条公告吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    console.log('=== 用户确认删除 ===', row.id)
    try {
      console.log('=== 发送DELETE请求 ===', `/api/announcement/${row.id}`)
      const res = await request.delete(`/api/announcement/${row.id}`)
      console.log('=== 删除响应 ===', res)
      ElMessage.success('删除成功')
      loadAnnouncements()
      loadStatistics()
    } catch (error) {
      console.error('=== 删除失败 ===', error)
    }
  }).catch((err) => {
    console.log('=== 用户取消删除 ===', err)
  })
}

// 辅助函数
const getCategoryText = (category) => {
  const map = { SYSTEM: '系统公告', ACTIVITY: '活动公告', NOTICE: '通知' }
  return map[category] || category
}

const getCategoryTagType = (category) => {
  const map = { SYSTEM: 'info', ACTIVITY: 'warning', NOTICE: 'primary' }
  return map[category] || 'info'
}

const getTargetTypeText = (targetType) => {
  const map = { USER: '用户端', MERCHANT: '商户端', ALL: '全部' }
  return map[targetType] || targetType
}

const getTargetTypeTagType = (targetType) => {
  const map = { USER: 'success', MERCHANT: 'warning', ALL: 'primary' }
  return map[targetType] || 'info'
}

onMounted(() => {
  loadAnnouncements()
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
.metric-value.info { color: #909399; }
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
</style>
