<template>
  <div class="announcement-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Bell /></el-icon>
        <h2 class="page-title">{{ pageTitle }}</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="announcement || isEdit">
        <el-row :gutter="24">
          <!-- 左侧：公告信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">公告信息</span>
              </template>
              
              <template v-if="isEdit">
                <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
                  <el-form-item label="公告标题" prop="title">
                    <el-input v-model="form.title" placeholder="请输入公告标题" />
                  </el-form-item>

                  <el-form-item label="公告类型" prop="type">
                    <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
                      <el-option label="系统公告" value="SYSTEM" />
                      <el-option label="活动公告" value="ACTIVITY" />
                      <el-option label="通知" value="NOTICE" />
                    </el-select>
                  </el-form-item>

                  <el-form-item label="目标用户" prop="targetType">
                    <el-select v-model="form.targetType" placeholder="请选择目标用户" style="width: 100%">
                      <el-option label="用户端" value="USER" />
                      <el-option label="商户端" value="MERCHANT" />
                      <el-option label="全部" value="ALL" />
                    </el-select>
                  </el-form-item>

                  <el-form-item label="公告内容" prop="content">
                    <el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入公告内容" />
                  </el-form-item>

                  <el-form-item label="排序">
                    <el-input-number v-model="form.sortOrder" :min="0" :max="9999" style="width: 100%" />
                  </el-form-item>

                  <el-form-item label="状态">
                    <el-radio-group v-model="form.status">
                      <el-radio :value="1">发布</el-radio>
                      <el-radio :value="0">草稿</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <el-row :gutter="20">
                  <el-col :span="24">
                    <div class="info-item">
                      <label class="info-label">公告标题</label>
                      <div class="info-value title-text">{{ announcement.title || '-' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">公告类型</label>
                      <div class="info-value">
                        <el-tag v-if="announcement.type === 'SYSTEM'" type="danger">系统公告</el-tag>
                        <el-tag v-else-if="announcement.type === 'ACTIVITY'" type="warning">活动公告</el-tag>
                        <el-tag v-else type="info">通知</el-tag>
                      </div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">发布时间</label>
                      <div class="info-value">{{ formatDateTime(announcement.createTime) }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="24">
                    <div class="info-item">
                      <label class="info-label">公告内容</label>
                      <div class="info-value content-text">{{ announcement.content || '-' }}</div>
                    </div>
                  </el-col>
                </el-row>
              </template>
            </el-card>
          </el-col>

          <!-- 右侧：状态 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">发布状态</span>
              </template>
              
              <div class="status-display">
                <el-tag :type="(announcement?.status || form.status) === 1 ? 'success' : 'info'" size="large">
                  {{ (announcement?.status || form.status) === 1 ? '已发布' : '草稿' }}
                </el-tag>
              </div>
            </el-card>

            <el-card v-if="announcement" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">统计信息</span>
              </template>
              
              <div class="info-item">
                <label class="info-label">阅读次数</label>
                <div class="info-value">{{ announcement.viewCount || 0 }} 次</div>
              </div>
              <div class="info-item">
                <label class="info-label">更新时间</label>
                <div class="info-value">{{ formatDateTime(announcement.updateTime) }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 编辑模式下的操作按钮 -->
        <div v-if="isEdit" class="action-footer">
          <el-button @click="goBack">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
        </div>
      </template>

      <el-empty v-else-if="!loading" description="公告不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Bell } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const announcement = ref(null)
const formRef = ref(null)

const isEdit = computed(() => route.path.includes('/edit') || route.path.includes('/add'))
const isCreate = computed(() => route.path.includes('/add'))
const pageTitle = computed(() => {
  if (isCreate.value) return '新增公告'
  if (isEdit.value) return '编辑公告'
  return '公告详情'
})

const form = reactive({
  id: null,
  title: '',
  type: 'SYSTEM',
  targetType: 'USER',
  content: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择公告类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const goBack = () => {
  router.push('/system/announcement')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadAnnouncement = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request.get(`/api/announcement/${id}`)
    if (res) {
      announcement.value = res
      if (isEdit.value) {
        Object.assign(form, res)
      }
    } else {
      ElMessage.error('公告不存在')
    }
  } catch (error) {
    console.error('加载公告详情失败:', error)
    ElMessage.error('加载公告详情失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (formRef.value) {
    try {
      await formRef.value.validate()
    } catch {
      ElMessage.warning('请完善必填信息')
      return
    }
  }

  submitting.value = true
  try {
    const data = { ...form }
    
    if (isCreate.value) {
      await request({
        url: '/api/announcement',
        method: 'post',
        data
      })
      ElMessage.success('公告创建成功')
    } else {
      await request({
        url: `/api/announcement/${route.params.id}`,
        method: 'put',
        data
      })
      ElMessage.success('公告更新成功')
    }
    
    goBack()
  } catch (error) {
    console.error('保存公告失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  if (route.params.id) {
    await loadAnnouncement()
  }
})
</script>

<style scoped lang="scss">
.announcement-detail-page {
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
    
    &.title-text {
      font-size: 16px;
      font-weight: 600;
    }
    
    &.content-text {
      white-space: pre-wrap;
      background: #f8f9fa;
      padding: 12px;
      border-radius: 6px;
      min-height: 100px;
    }
  }
}

.status-display {
  text-align: center;
  padding: 20px 0;
}

.action-footer {
  margin-top: 16px;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}
</style>
