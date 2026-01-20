<template>
  <div class="admin-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><User /></el-icon>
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
      <template v-if="admin || isEdit">
        <el-row :gutter="24">
          <!-- 左侧：管理员信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">管理员信息</span>
              </template>
              
              <template v-if="isEdit">
                <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
                  <el-form-item label="用户名" prop="username">
                    <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!isCreate" />
                  </el-form-item>

                  <el-form-item label="昵称" prop="realName">
                    <el-input v-model="form.realName" placeholder="请输入昵称" />
                  </el-form-item>

                  <el-form-item v-if="isCreate" label="密码" prop="password">
                    <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
                  </el-form-item>

                  <el-form-item label="邮箱">
                    <el-input v-model="form.email" placeholder="请输入邮箱" />
                  </el-form-item>

                  <el-form-item label="手机号">
                    <el-input v-model="form.phone" placeholder="请输入手机号" />
                  </el-form-item>

                  <el-form-item label="角色" prop="role">
                    <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
                      <el-option label="超级管理员" value="SUPER_ADMIN" />
                      <el-option label="管理员" value="ADMIN" />
                      <el-option label="运营" value="OPERATOR" />
                    </el-select>
                  </el-form-item>

                  <el-form-item label="状态">
                    <el-radio-group v-model="form.status">
                      <el-radio :value="1">启用</el-radio>
                      <el-radio :value="0">禁用</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">用户名</label>
                      <div class="info-value">{{ admin.username || '-' }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">昵称</label>
                      <div class="info-value">{{ admin.realName || '-' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">邮箱</label>
                      <div class="info-value">{{ admin.email || '-' }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">手机号</label>
                      <div class="info-value">{{ admin.phone || '-' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">角色</label>
                      <div class="info-value">
                        <el-tag v-if="admin.role === 'SUPER_ADMIN'" type="danger">超级管理员</el-tag>
                        <el-tag v-else-if="admin.role === 'ADMIN'" type="primary">管理员</el-tag>
                        <el-tag v-else type="info">运营</el-tag>
                      </div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">创建时间</label>
                      <div class="info-value">{{ formatDateTime(admin.createTime) }}</div>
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
                <span class="card-title">账号状态</span>
              </template>
              
              <div class="status-display">
                <el-tag :type="(admin?.status || form.status) === 1 ? 'success' : 'danger'" size="large">
                  {{ (admin?.status || form.status) === 1 ? '启用' : '禁用' }}
                </el-tag>
              </div>
            </el-card>

            <el-card v-if="admin?.lastLoginTime" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">登录信息</span>
              </template>
              
              <div class="info-item">
                <label class="info-label">最后登录时间</label>
                <div class="info-value">{{ formatDateTime(admin.lastLoginTime) }}</div>
              </div>
              <div v-if="admin.lastLoginIp" class="info-item">
                <label class="info-label">最后登录IP</label>
                <div class="info-value">{{ admin.lastLoginIp }}</div>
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

      <el-empty v-else-if="!loading" description="管理员不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, User } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const admin = ref(null)
const formRef = ref(null)

const isEdit = computed(() => route.path.includes('/edit') || route.path.includes('/add'))
const isCreate = computed(() => route.path.includes('/add'))
const pageTitle = computed(() => {
  if (isCreate.value) return '新增管理员'
  if (isEdit.value) return '编辑管理员'
  return '管理员详情'
})

const form = reactive({
  username: '',
  realName: '',
  password: '',
  email: '',
  phone: '',
  role: 'ADMIN',
  status: 1
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const goBack = () => {
  router.push('/system/admin')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadAdmin = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request({
      url: `/api/sys-admin/${id}`,
      method: 'get'
    })
    if (res) {
      admin.value = res
      if (isEdit.value) {
        Object.assign(form, res)
      }
    } else {
      ElMessage.error('管理员不存在')
    }
  } catch (error) {
    console.error('加载管理员详情失败:', error)
    ElMessage.error('加载管理员详情失败')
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
        url: '/api/sys-admin',
        method: 'post',
        data
      })
      ElMessage.success('管理员创建成功')
    } else {
      await request({
        url: '/api/sys-admin',
        method: 'put',
        data: { id: route.params.id, ...data }
      })
      ElMessage.success('管理员更新成功')
    }
    
    goBack()
  } catch (error) {
    console.error('保存管理员失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  if (route.params.id) {
    await loadAdmin()
  }
})
</script>

<style scoped lang="scss">
.admin-detail-page {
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
