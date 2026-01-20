<template>
  <div class="feedback-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><ChatDotRound /></el-icon>
        <h2 class="page-title">反馈详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="feedback">
        <el-row :gutter="24">
          <!-- 左侧：反馈信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">反馈信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">反馈类型</label>
                    <div class="info-value">
                      <el-tag v-if="feedback.feedbackType === 1" type="primary">功能建议</el-tag>
                      <el-tag v-else-if="feedback.feedbackType === 2" type="danger">问题反馈</el-tag>
                      <el-tag v-else-if="feedback.feedbackType === 3" type="warning">投诉</el-tag>
                      <el-tag v-else type="info">其他</el-tag>
                    </div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">提交时间</label>
                    <div class="info-value">{{ formatDateTime(feedback.createTime) }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">用户ID</label>
                    <div class="info-value">{{ feedback.userId || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">联系方式</label>
                    <div class="info-value">{{ feedback.contactInfo || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">反馈内容</label>
                    <div class="info-value content-text">{{ feedback.content || '-' }}</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 反馈图片 -->
            <el-card v-if="imageList.length > 0" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">反馈图片</span>
              </template>
              
              <div class="images-section">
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
            </el-card>

            <!-- 回复信息 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">回复处理</span>
              </template>
              
              <template v-if="feedback.status === 2">
                <div class="info-item">
                  <label class="info-label">回复内容</label>
                  <div class="info-value content-text">{{ feedback.replyContent || '-' }}</div>
                </div>
                <div class="info-item">
                  <label class="info-label">回复时间</label>
                  <div class="info-value">{{ formatDateTime(feedback.replyTime) }}</div>
                </div>
              </template>
              <template v-else>
                <el-form :model="replyForm" label-width="80px">
                  <el-form-item label="回复内容">
                    <el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="submitting" @click="handleReply">提交回复</el-button>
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
                <el-tag v-if="feedback.status === 0" type="warning" size="large">待处理</el-tag>
                <el-tag v-else-if="feedback.status === 1" type="primary" size="large">处理中</el-tag>
                <el-tag v-else-if="feedback.status === 2" type="success" size="large">已回复</el-tag>
                <el-tag v-else type="info" size="large">已关闭</el-tag>
              </div>
            </el-card>

            <!-- 用户信息 -->
            <el-card v-if="feedback.userName" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">用户信息</span>
              </template>
              
              <div class="info-item">
                <label class="info-label">用户名</label>
                <div class="info-value">{{ feedback.userName }}</div>
              </div>
              <div v-if="feedback.userPhone" class="info-item">
                <label class="info-label">手机号</label>
                <div class="info-value">{{ feedback.userPhone }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </template>

      <el-empty v-else-if="!loading" description="反馈不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, ChatDotRound } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const feedback = ref(null)

// 将图片字符串转换为数组
const imageList = computed(() => {
  if (!feedback.value?.images) return []
  if (Array.isArray(feedback.value.images)) return feedback.value.images
  return feedback.value.images.split(',').filter(img => img.trim())
})

const replyForm = reactive({
  reply: ''
})

const goBack = () => {
  router.push('/system/feedback')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadFeedback = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request.get(`/api/feedback/admin/${id}`)
    if (res) {
      feedback.value = res
    } else {
      ElMessage.error('反馈不存在')
    }
  } catch (error) {
    console.error('加载反馈详情失败:', error)
    ElMessage.error('加载反馈详情失败')
  } finally {
    loading.value = false
  }
}

const handleReply = async () => {
  if (!replyForm.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submitting.value = true
  try {
    await request.post(`/api/feedback/reply/${feedback.value.id}`, { replyContent: replyForm.reply })
    ElMessage.success('回复成功')
    await loadFeedback()
  } catch (error) {
    console.error('回复失败:', error)
    ElMessage.error('回复失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadFeedback()
})
</script>

<style scoped lang="scss">
.feedback-detail-page {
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

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
}

.detail-content {
  min-height: 400px;
}

.form-card {
  border-radius: 12px;
  margin-bottom: 16px;
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
  }
}

.info-item {
  margin-bottom: 16px;
  
  .info-label {
    display: block;
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
  }
  
  .info-value {
    font-size: 14px;
    color: #303133;
    line-height: 1.6;
    
    &.content-text {
      white-space: pre-wrap;
      background: #f8f9fa;
      padding: 12px;
      border-radius: 6px;
      min-height: 60px;
    }
  }
}

.images-section {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  
  .feedback-image {
    width: 120px;
    height: 120px;
    border-radius: 8px;
    cursor: pointer;
  }
}

.status-display {
  text-align: center;
  padding: 20px 0;
}
</style>
