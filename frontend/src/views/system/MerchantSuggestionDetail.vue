<template>
  <div class="feedback-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Sunrise /></el-icon>
        <h2 class="page-title">建议详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="suggestion">
        <el-row :gutter="24">
          <!-- 左侧：建议信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">建议信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">建议类型</label>
                    <div class="info-value">
                      <el-tag v-if="suggestion.suggestionType === 1" type="primary">功能建议</el-tag>
                      <el-tag v-else-if="suggestion.suggestionType === 2" type="success">服务改进</el-tag>
                      <el-tag v-else-if="suggestion.suggestionType === 3" type="warning">活动建议</el-tag>
                      <el-tag v-else type="info">其他</el-tag>
                    </div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">提交时间</label>
                    <div class="info-value">{{ suggestion.createTime }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">店铺名称</label>
                    <div class="info-value">{{ suggestion.shopName || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">联系方式</label>
                    <div class="info-value">{{ suggestion.contactInfo || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">建议标题</label>
                    <div class="info-value">{{ suggestion.title || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">建议内容</label>
                    <div class="info-value content-text">{{ suggestion.content || '-' }}</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 建议图片 -->
            <el-card v-if="suggestion.images" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">相关图片</span>
              </template>
              
              <div v-if="hasValidImages" class="images-section">
                <el-image
                  v-for="(img, index) in imageList"
                  :key="index"
                  :src="img"
                  :preview-src-list="imageList"
                  :initial-index="index"
                  fit="cover"
                  class="feedback-image"
                />
              </div>
              <div v-else class="no-images-tip">
                <el-icon><InfoFilled /></el-icon>
                <span>图片为微信临时文件，无法在后台显示</span>
              </div>
            </el-card>

            <!-- 处理信息 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">处理回复</span>
              </template>
              
              <template v-if="suggestion.status === 2 || suggestion.status === 3">
                <div class="info-item">
                  <label class="info-label">回复内容</label>
                  <div class="info-value content-text">{{ suggestion.replyContent || '-' }}</div>
                </div>
                <div class="info-item" v-if="suggestion.handlerName">
                  <label class="info-label">处理人</label>
                  <div class="info-value">{{ suggestion.handlerName }}</div>
                </div>
                <div class="info-item" v-if="suggestion.handleTime">
                  <label class="info-label">处理时间</label>
                  <div class="info-value">{{ suggestion.handleTime }}</div>
                </div>
              </template>
              <template v-else>
                <el-form :model="handleForm" label-width="80px">
                  <el-form-item label="处理状态">
                    <el-radio-group v-model="handleForm.status">
                      <el-radio :label="1">已查阅</el-radio>
                      <el-radio :label="2">已采纳</el-radio>
                      <el-radio :label="3">已关闭</el-radio>
                    </el-radio-group>
                  </el-form-item>
                  <el-form-item label="回复内容">
                    <el-input v-model="handleForm.replyContent" type="textarea" :rows="4" placeholder="请输入处理意见或回复内容" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="submitting" @click="handleSubmit">提交处理</el-button>
                  </el-form-item>
                </el-form>
              </template>
            </el-card>
          </el-col>

          <!-- 右侧：状态 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">处理状态</span>
              </template>
              
              <div class="status-display">
                <el-tag v-if="suggestion.status === 0" type="warning" size="large">待处理</el-tag>
                <el-tag v-else-if="suggestion.status === 1" type="primary" size="large">已查阅</el-tag>
                <el-tag v-else-if="suggestion.status === 2" type="success" size="large">已采纳</el-tag>
                <el-tag v-else type="info" size="large">已关闭</el-tag>
              </div>
            </el-card>

            <!-- 商户信息 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">商户信息</span>
              </template>
              
              <div class="info-item" v-if="suggestion.shopName">
                <label class="info-label">店铺名称</label>
                <div class="info-value">{{ suggestion.shopName }}</div>
              </div>
              <div class="info-item" v-if="suggestion.contactInfo">
                <label class="info-label">联系方式</label>
                <div class="info-value">{{ suggestion.contactInfo }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Sunrise, Back, InfoFilled } from '@element-plus/icons-vue'
import { getSuggestionDetail, handleSuggestion } from '@/api/merchant'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const suggestion = ref(null)
const submitting = ref(false)

const handleForm = ref({
  id: null,
  status: 1,
  replyContent: ''
})

const imageList = computed(() => {
  if (!suggestion.value?.images) return []
  // 过滤掉微信临时文件路径
  return suggestion.value.images.split(',')
    .filter(img => img.trim())
    .filter(img => !img.includes('/tmp/') && !img.startsWith('http://tmp/'))
})

const hasValidImages = computed(() => imageList.value.length > 0)

const loadSuggestionDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    suggestion.value = await getSuggestionDetail(id)
    
    // 格式化时间，去掉T
    if (suggestion.value.createTime) {
      suggestion.value.createTime = suggestion.value.createTime.replace('T', ' ')
    }
    if (suggestion.value.handleTime) {
      suggestion.value.handleTime = suggestion.value.handleTime.replace('T', ' ')
    }
    
    handleForm.value.id = suggestion.value.id
    handleForm.value.status = suggestion.value.status === 0 ? 1 : suggestion.value.status
  } catch (error) {
    ElMessage.error('获取建议详情失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!handleForm.value.replyContent) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submitting.value = true
  try {
    await handleSuggestion(handleForm.value)
    ElMessage.success('处理成功')
    loadSuggestionDetail()
  } catch (error) {
    ElMessage.error(error.message || '处理失败')
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  router.push('/system/merchant-suggestion')
}

onMounted(() => {
  loadSuggestionDetail()
})
</script>

<style scoped>
.feedback-detail-page {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px 24px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  color: #409eff;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.detail-content {
  min-height: 400px;
}

.form-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.form-card :deep(.el-card__header) {
  padding: 16px 20px;
  background: #fafafa;
  border-bottom: 1px solid #ebeef5;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.info-item {
  margin-bottom: 16px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-label {
  display: block;
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.info-value {
  font-size: 14px;
  color: #303133;
}

.content-text {
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.images-section {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.feedback-image {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s;
}

.feedback-image:hover {
  transform: scale(1.05);
}

.no-images-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: #f0f9ff;
  border: 1px dashed #91caff;
  border-radius: 8px;
  color: #1677ff;
  font-size: 14px;
}

.status-display {
  text-align: center;
  padding: 20px 0;
}

.status-display .el-tag {
  font-size: 16px;
  padding: 12px 24px;
}
</style>
