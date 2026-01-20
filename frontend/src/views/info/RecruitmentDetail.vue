<template>
  <div class="recruitment-detail-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>招聘详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" :icon="ArrowLeft">返回列表</el-button>
      </div>
    </div>

    <!-- 详情内容 -->
    <el-card v-loading="loading" shadow="hover" class="detail-card">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="店铺名称">{{ detail.shopName }}</el-descriptions-item>
        <el-descriptions-item label="职位名称">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="工作类型">{{ detail.jobType }}</el-descriptions-item>
        <el-descriptions-item label="招聘人数">{{ detail.headcount }}人</el-descriptions-item>
        <el-descriptions-item label="薪资范围">
          <span v-if="detail.salaryMin && detail.salaryMax" class="salary-text">
            ¥{{ detail.salaryMin }} - {{ detail.salaryMax }}/{{ detail.salaryUnit }}
          </span>
          <span v-else>面议</span>
        </el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detail.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="工作地点">{{ detail.workAddress }}</el-descriptions-item>
        <el-descriptions-item label="职位描述" :span="2">
          <div class="description-text">{{ detail.description || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="任职要求" :span="2">
          <div class="description-text">{{ detail.requirements || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="福利待遇" :span="2">
          <div class="description-text">{{ detail.benefits || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ formatDateTime(detail.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="浏览次数">{{ detail.viewCount }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="getStatusType(detail.status)">{{ getStatusText(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核时间" v-if="detail.auditTime">{{ formatDateTime(detail.auditTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="detail.auditRemark" label="审核备注" :span="2">
          {{ detail.auditRemark }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 底部操作按钮 -->
    <div class="footer-actions" v-if="detail && detail.status === 0">
      <el-button type="success" size="large" @click="handleAudit(true)">
        <el-icon><CircleCheck /></el-icon>
        审核通过
      </el-button>
      <el-button type="danger" size="large" @click="handleAudit(false)">
        <el-icon><CircleClose /></el-icon>
        审核拒绝
      </el-button>
    </div>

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
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const detail = ref(null)

// 审核弹窗
const auditVisible = ref(false)
const auditApproved = ref(true)
const auditForm = reactive({
  remark: ''
})

// 加载详情
const loadDetail = async () => {
  loading.value = true
  try {
    const res = await request.get(`/api/admin/recruitment/${route.params.id}`)
    detail.value = res
  } catch (error) {
    ElMessage.error('加载详情失败')
  } finally {
    loading.value = false
  }
}

// 返回
const goBack = () => {
  router.push('/info/recruitment')
}

// 审核
const handleAudit = (approved) => {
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
    await request.post(`/api/admin/recruitment/${route.params.id}/audit`, {
      approved: auditApproved.value,
      remark: auditForm.remark
    })
    ElMessage.success(auditApproved.value ? '审核通过' : '已拒绝')
    auditVisible.value = false
    loadDetail()
  } catch (error) {
    ElMessage.error('操作失败')
  }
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

// 格式化日期时间
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.recruitment-detail-container {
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

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h2 {
  margin: 0;
  font-size: 24px;
  color: #2c3e50;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
}

.footer-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 24px;
  padding: 24px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.detail-card {
  border-radius: 12px;
  border: none;
}

.salary-text {
  color: #f56c6c;
  font-weight: 500;
}

.description-text {
  white-space: pre-wrap;
  line-height: 1.6;
}
</style>
