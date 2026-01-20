<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>活动报名管理</h2>
      <p class="header-desc">管理用户报名活动，包括活动发布、报名审核、名额管理等</p>
    </div>

    <el-card class="admin-table-card" shadow="hover">
      <div class="actions-section">
        <el-button type="primary" @click="handleAdd" icon="Plus">新建活动</el-button>
      </div>

      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input v-model="searchForm.title" placeholder="活动名称" clearable />
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.status" placeholder="活动状态" clearable>
              <el-option label="未开始" value="preview" />
              <el-option label="进行中" value="ongoing" />
              <el-option label="已结束" value="past" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-date-picker 
              v-model="searchForm.dateRange" 
              type="daterange" 
              range-separator="至" 
              start-placeholder="开始日期" 
              end-placeholder="结束日期"
              style="width: 100%;"
            />
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="handleSearch" icon="Search">搜索</el-button>
            <el-button @click="handleReset" icon="Refresh">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <el-table v-loading="loading" :data="tableData" stripe >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="活动名称" min-width="150" />
        <el-table-column label="活动类型" width="100" >
          <template #default="{ row }">
            <el-tag v-if="row.type === 'signup'" type="primary">报名活动</el-tag>
            <el-tag v-else-if="row.type === 'group_buy'" type="success">拼团</el-tag>
            <el-tag v-else-if="row.type === 'flash_sale'" type="danger">秒杀</el-tag>
            <el-tag v-else-if="row.type === 'discount'" type="warning">折扣</el-tag>
            <el-tag v-else>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="活动状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="getActivityStatus(row) === 'preview'" type="info">未开始</el-tag>
            <el-tag v-else-if="getActivityStatus(row) === 'ongoing'" type="success">进行中</el-tag>
            <el-tag v-else-if="getActivityStatus(row) === 'past'" type="danger">已结束</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.signupStartTime) }} 至 {{ formatDateTime(row.signupEndTime) }}
          </template>
        </el-table-column>
        <el-table-column label="开始时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="当前报名人数" width="120">
          <template #default="{ row }">{{ row.signupCount || 0 }}/{{ row.maxParticipants || 0 }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="() => handleToggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleShowQrCode(row)">二维码</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 活动二维码弹窗 -->
    <el-dialog v-model="qrCodeDialogVisible" title="活动报名二维码" width="400px" center>
      <div class="qrcode-container">
        <div class="qrcode-title">{{ currentActivity?.title }}</div>
        <div class="qrcode-box" ref="qrcodeRef">
          <canvas ref="qrcodeCanvas" width="200" height="200"></canvas>
        </div>
        <div class="qrcode-content">activity:{{ currentActivity?.id }}</div>
        <div class="qrcode-tips">
          <p>用户扫描此二维码可直接进入活动详情页进行报名</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="qrCodeDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="downloadQrCode">下载二维码</el-button>
      </template>
    </el-dialog>

    </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import QRCode from 'qrcode'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])

// 二维码相关
const qrCodeDialogVisible = ref(false)
const currentActivity = ref(null)
const qrcodeCanvas = ref(null)

const searchForm = reactive({
  title: '',
  type: null,
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      title: searchForm.title || undefined,
      type: searchForm.type || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined
    }
    const data = await request.get('/api/promotion/list', { params })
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
  Object.assign(searchForm, { title: '', status: null, dateRange: null })
  handleSearch()
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 16)
}

// 获取活动状态
const getActivityStatus = (activity) => {
  const now = new Date()
  const startTime = new Date(activity.startTime)
  const endTime = new Date(activity.endTime)
  
  if (now < startTime) {
    return 'preview'
  } else if (now > endTime) {
    return 'past'
  } else {
    return 'ongoing'
  }
}

const handleAdd = () => {
  // 跳转到新建活动页面
  router.push('/marketing/activity/add')
}

const handleEdit = (row) => {
  // 跳转到编辑活动页面
  router.push(`/marketing/activity/${row.id}?mode=edit`)
}

// 查看活动详情
const handleView = (row) => {
  // 跳转到查看活动页面
  router.push(`/marketing/activity/${row.id}?mode=view`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该活动吗？', '提示', { type: 'warning' })
    await request.delete(`/api/promotion/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const handleToggleStatus = async (row) => {
  try {
    await request.put('/api/promotion', row)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

// 显示活动二维码
const handleShowQrCode = async (row) => {
  currentActivity.value = row
  qrCodeDialogVisible.value = true
  
  // 等待DOM更新后生成二维码
  await nextTick()
  generateQrCode(`activity:${row.id}`)
}

// 生成二维码
const generateQrCode = (content) => {
  if (!qrcodeCanvas.value) return
  
  QRCode.toCanvas(qrcodeCanvas.value, content, {
    width: 200,
    margin: 2,
    color: {
      dark: '#000000',
      light: '#ffffff'
    }
  }, (error) => {
    if (error) {
      console.error('生成二维码失败:', error)
      ElMessage.error('生成二维码失败')
    }
  })
}

// 下载二维码
const downloadQrCode = () => {
  if (!qrcodeCanvas.value || !currentActivity.value) return
  
  const link = document.createElement('a')
  link.download = `活动二维码_${currentActivity.value.title}_${currentActivity.value.id}.png`
  link.href = qrcodeCanvas.value.toDataURL('image/png')
  link.click()
  
  ElMessage.success('二维码已下载')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.activity-page {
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

/* 二维码弹窗样式 */
.qrcode-container {
  text-align: center;
  padding: 20px 0;
}

.qrcode-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.qrcode-box {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.qrcode-content {
  font-family: monospace;
  font-size: 14px;
  color: #606266;
  background: #f5f7fa;
  padding: 8px 16px;
  border-radius: 4px;
  display: inline-block;
  margin-bottom: 16px;
}

.qrcode-tips {
  color: #909399;
  font-size: 13px;
}

.qrcode-tips p {
  margin: 0;
}
</style>
