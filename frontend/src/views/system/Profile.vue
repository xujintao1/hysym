<template>
  <div class="profile-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><User /></el-icon>
        <h2 class="page-title">个人中心</h2>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <el-row :gutter="24">
        <!-- 左侧：个人信息 -->
        <el-col :span="16">
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">基本信息</span>
            </template>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <div class="info-item">
                  <label class="info-label">用户名</label>
                  <div class="info-value">{{ adminInfo.username || '-' }}</div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="info-item">
                  <label class="info-label">真实姓名</label>
                  <div class="info-value">{{ adminInfo.realName || '-' }}</div>
                </div>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <div class="info-item">
                  <label class="info-label">手机号</label>
                  <div class="info-value">{{ adminInfo.phone || '未绑定' }}</div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="info-item">
                  <label class="info-label">邮箱</label>
                  <div class="info-value">{{ adminInfo.email || '未绑定' }}</div>
                </div>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <div class="info-item">
                  <label class="info-label">角色</label>
                  <div class="info-value">
                    <el-tag v-if="adminInfo.role === 'SUPER_ADMIN'" type="danger">超级管理员</el-tag>
                    <el-tag v-else-if="adminInfo.role === 'ADMIN'" type="primary">管理员</el-tag>
                    <el-tag v-else type="info">{{ adminInfo.role || '普通管理员' }}</el-tag>
                  </div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="info-item">
                  <label class="info-label">账号状态</label>
                  <div class="info-value">
                    <el-tag :type="adminInfo.status === 1 ? 'success' : 'danger'">
                      {{ adminInfo.status === 1 ? '正常' : '禁用' }}
                    </el-tag>
                  </div>
                </div>
              </el-col>
            </el-row>
          </el-card>

          <!-- 修改密码 -->
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">修改密码</span>
            </template>
            
            <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px" style="max-width: 400px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>

        <!-- 右侧：登录信息 -->
        <el-col :span="8">
          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">头像</span>
            </template>
            
            <div class="avatar-section">
              <el-avatar :size="100" class="user-avatar">
                {{ adminInfo.realName?.charAt(0) || adminInfo.username?.charAt(0) || '管' }}
              </el-avatar>
              <div class="avatar-name">{{ adminInfo.realName || adminInfo.username }}</div>
            </div>
          </el-card>

          <el-card class="form-card" shadow="never">
            <template #header>
              <span class="card-title">登录信息</span>
            </template>
            
            <div class="info-item">
              <label class="info-label">最后登录时间</label>
              <div class="info-value">{{ formatDateTime(adminInfo.lastLoginTime) }}</div>
            </div>
            <div class="info-item">
              <label class="info-label">最后登录IP</label>
              <div class="info-value">{{ adminInfo.lastLoginIp || '-' }}</div>
            </div>
            <div class="info-item">
              <label class="info-label">账号创建时间</label>
              <div class="info-value">{{ formatDateTime(adminInfo.createTime) }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const loading = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref(null)

const adminInfo = reactive({
  id: null,
  username: '',
  realName: '',
  phone: '',
  email: '',
  role: '',
  status: 1,
  lastLoginTime: '',
  lastLoginIp: '',
  createTime: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadAdminInfo = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/sys-admin/info')
    if (res) {
      Object.assign(adminInfo, res)
    }
  } catch (error) {
    console.error('加载个人信息失败:', error)
    // 从localStorage获取基本信息
    const username = localStorage.getItem('username')
    if (username) {
      adminInfo.username = username
      adminInfo.realName = username
    }
  } finally {
    loading.value = false
  }
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
  } catch {
    return
  }
  
  passwordLoading.value = true
  try {
    await request.post(`/api/sys-admin/${adminInfo.id}/change-password`, null, {
      params: {
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      }
    })
    
    ElMessage.success('密码修改成功，请重新登录')
    
    setTimeout(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      router.push('/login')
    }, 1500)
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error(error.message || '修改密码失败')
  } finally {
    passwordLoading.value = false
  }
}

onMounted(async () => {
  await loadAdminInfo()
})
</script>

<style scoped lang="scss">
.profile-page {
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

.avatar-section {
  text-align: center;
  padding: 20px 0;
  
  .user-avatar {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    font-size: 36px;
    color: #fff;
  }
  
  .avatar-name {
    margin-top: 12px;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}
</style>
