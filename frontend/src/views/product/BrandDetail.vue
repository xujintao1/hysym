<template>
  <div class="brand-detail-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Ticket /></el-icon>
        <h2 class="page-title">品牌详情</h2>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="handleEdit">
          <el-icon><Edit /></el-icon>
          编辑品牌
        </el-button>
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="brand">
        <el-card class="main-card" shadow="never">
          <!-- 品牌头部信息 -->
          <div class="brand-header">
            <div class="brand-logo">
              <el-image
                v-if="brand.logo"
                :src="brand.logo"
                fit="cover"
                class="logo-image"
              />
              <div v-else class="no-logo">
                <el-icon :size="48"><Picture /></el-icon>
                <span>暂无Logo</span>
              </div>
            </div>
            <div class="brand-basic">
              <h1 class="brand-name">{{ brand.name }}</h1>
              <div class="brand-tags">
                <el-tag :type="brand.status === 1 ? 'success' : 'danger'" size="small">
                  {{ brand.status === 1 ? '已启用' : '已禁用' }}
                </el-tag>
              </div>
            </div>
          </div>

          <el-divider />

          <!-- 详细信息 -->
          <el-descriptions title="基本信息" :column="2" border>
            <el-descriptions-item label="品牌ID">{{ brand.id }}</el-descriptions-item>
            <el-descriptions-item label="品牌名称">{{ brand.name }}</el-descriptions-item>
            <el-descriptions-item label="排序值">{{ brand.sortOrder }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="brand.status === 1 ? 'success' : 'danger'" size="small">
                {{ brand.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDateTime(brand.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatDateTime(brand.updateTime) }}</el-descriptions-item>
          </el-descriptions>

          <!-- 品牌描述 -->
          <div class="section-block">
            <h3 class="section-title">品牌描述</h3>
            <p class="description-text">{{ brand.description || '暂无描述' }}</p>
          </div>
        </el-card>
      </template>

      <el-empty v-else-if="!loading" description="品牌不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Edit, Picture, Ticket } from '@element-plus/icons-vue'
import { getBrandById } from '@/api/brand'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const brand = ref(null)

// 返回列表
const goBack = () => {
  router.push('/product/brand')
}

// 编辑品牌
const handleEdit = () => {
  router.push(`/product/brand/edit/${brand.value.id}`)
}

// 时间格式化（去掉T字符）
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  // 替换T为空格，处理ISO格式
  return dateStr.replace('T', ' ').replace(/\.\d+$/, '')
}

// 加载品牌详情
const loadBrand = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('品牌ID不存在')
    return
  }

  loading.value = true
  try {
    const res = await getBrandById(id)
    if (res) {
      brand.value = res
    } else {
      ElMessage.error('品牌不存在')
    }
  } catch (error) {
    console.error('加载品牌详情失败:', error)
    ElMessage.error('加载品牌详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadBrand()
})
</script>

<style scoped lang="scss">
.brand-detail-page {
  padding: 20px 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 100px);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  color: #667eea;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
}

.detail-content {
  min-height: 400px;
}

.main-card {
  border-radius: 12px;
}

.brand-header {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.brand-logo {
  flex-shrink: 0;
  .logo-image {
    width: 120px;
    height: 120px;
    border-radius: 12px;
    border: 1px solid #ebeef5;
  }
  .no-logo {
    width: 120px;
    height: 120px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: #f5f7fa;
    border-radius: 12px;
    color: #909399;
    gap: 8px;
    span {
      font-size: 12px;
    }
  }
}

.brand-basic {
  flex: 1;
  .brand-name {
    font-size: 24px;
    font-weight: 600;
    color: #1a1d2c;
    margin: 0 0 12px;
  }
  .brand-tags {
    display: flex;
    gap: 8px;
  }
}

.section-block {
  margin-top: 24px;
  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: #1a1d2c;
    margin: 0 0 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid #ebeef5;
  }
}

.description-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin: 0;
  white-space: pre-wrap;
}
</style>
