<template>
  <div class="rental-detail-container">
    <div class="page-header">
      <div class="header-left">
        <h2>招租详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" :icon="ArrowLeft">返回列表</el-button>
      </div>
    </div>

    <el-card v-loading="loading" shadow="hover" class="detail-card">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="标题" :span="2">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ detail.rentalType }}</el-descriptions-item>
        <el-descriptions-item label="楼层">{{ detail.floor || '-' }}</el-descriptions-item>
        <el-descriptions-item label="面积">{{ detail.area ? detail.area + '㎡' : '-' }}</el-descriptions-item>
        <el-descriptions-item label="租金">
          <span v-if="detail.price" class="price-text">¥{{ detail.price }}/{{ detail.priceUnit }}</span>
          <span v-else>面议</span>
        </el-descriptions-item>
        <el-descriptions-item label="具体位置" :span="2">{{ detail.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detail.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="配套设施" :span="2">{{ detail.facilities || '-' }}</el-descriptions-item>
        <el-descriptions-item label="详细描述" :span="2">
          <div class="description-text">{{ detail.description || '无' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="图片" :span="2">
          <div class="image-preview" v-if="images.length">
            <el-image v-for="(img, idx) in images" :key="idx" :src="img" :preview-src-list="images" fit="cover" class="preview-img" />
          </div>
          <span v-else class="empty-text">暂无图片</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status === 1 ? 'success' : 'info'">{{ detail.status === 1 ? '已上架' : '已下架' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="浏览次数">{{ detail.viewCount }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ formatDateTime(detail.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(detail.updatedAt) }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 底部操作按钮 -->
    <div class="footer-actions">
      <el-button type="primary" size="large" @click="handleEdit">
        <el-icon><Edit /></el-icon>
        编辑
      </el-button>
      <el-button v-if="detail && detail.status === 1" type="warning" size="large" @click="handleStatus(0)">
        <el-icon><Bottom /></el-icon>
        下架
      </el-button>
      <el-button v-if="detail && detail.status === 0" type="success" size="large" @click="handleStatus(1)">
        <el-icon><Top /></el-icon>
        上架
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, Top, Bottom } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)

const processedImages = ref([])

const images = computed(() => processedImages.value)

const loadDetail = async () => {
  loading.value = true
  try {
    detail.value = await request.get(`/api/admin/rental/${route.params.id}`)
    console.log('📋 招租详情数据:', detail.value)
    console.log('🖼️ images字段原始值:', detail.value.images)
    
    // ✅ 一次性处理图片URL，避免重复计算导致闪烁
    if (detail.value.images) {
      try {
        const imageList = JSON.parse(detail.value.images)
        processedImages.value = imageList.map(url => {
          if (url.startsWith('http://') || url.startsWith('https://')) {
            return url
          }
          return import.meta.env.VITE_API_BASE_URL.replace('/api', '') + url
        })
      } catch {
        processedImages.value = []
      }
    } else {
      processedImages.value = []
    }
    
    console.log('🖼️ 处理后的图片数组:', processedImages.value)
  } catch { ElMessage.error('加载详情失败') }
  finally { loading.value = false }
}

const goBack = () => router.push('/info/rental')
const handleEdit = () => router.push(`/info/rental/edit/${route.params.id}`)

const handleStatus = async (status) => {
  try {
    await request.put(`/api/admin/rental/${route.params.id}/status`, null, { params: { status } })
    ElMessage.success(status === 1 ? '上架成功' : '下架成功')
    loadDetail()
  } catch { ElMessage.error('操作失败') }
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

onMounted(() => loadDetail())
</script>

<style scoped>
.rental-detail-container {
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

.price-text {
  color: #f56c6c;
  font-weight: 500;
}

.description-text {
  white-space: pre-wrap;
  line-height: 1.6;
}

.image-preview {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.preview-img {
  width: 120px;
  height: 120px;
  border-radius: 4px;
}
</style>
