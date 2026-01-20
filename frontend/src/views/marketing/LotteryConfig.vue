<template>
  <div class="lottery-config-page">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">抽奖活动配置</h2>
      </div>
      <div class="header-right">
        <el-button icon="ArrowLeft" @click="goBack">返回</el-button>
      </div>
    </div>
    
    <div class="form-container">
      <el-form :model="form" label-width="120px" :rules="rules" ref="formRef">
        <el-tabs type="border-card">
          <el-tab-pane label="基本信息">
            <el-form-item label="活动名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入活动名称" maxlength="50" />
            </el-form-item>
            
            <el-form-item label="活动描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入活动描述" maxlength="200" />
            </el-form-item>
            
            <el-form-item label="活动状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" 
                         active-text="启用" inactive-text="停用" />
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="抽奖设置">
            <el-form-item label="消耗积分" prop="costPoints">
              <el-input-number v-model="form.costPoints" :min="1" :max="1000" />
              <div class="form-tip">每次抽奖消耗的积分数量</div>
            </el-form-item>
            
            <el-form-item label="每日限制" prop="dailyLimit">
              <el-input-number v-model="form.dailyLimit" :min="1" :max="100" />
              <div class="form-tip">每人每天最多抽奖次数</div>
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="活动规则">
            <el-form-item label="活动规则" prop="rules">
              <el-input v-model="form.rules" type="textarea" :rows="8" placeholder="请输入活动规则说明，每行一条规则" />
              <div class="form-tip">活动规则会显示给用户，建议每行一条规则，如：1、每日限制3次</div>
            </el-form-item>
          </el-tab-pane>
        </el-tabs>
        
        <div class="form-actions">
          <el-button type="primary" size="large" @click="handleSave" :loading="saving">保存配置</el-button>
          <el-button size="large" @click="goBack">取消</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const formRef = ref(null)
const saving = ref(false)

const form = reactive({
  id: null,
  name: '',
  description: '',
  costPoints: 10,
  dailyLimit: 3,
  rules: '',
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  costPoints: [{ required: true, message: '请设置消耗积分', trigger: 'change' }],
  dailyLimit: [{ required: true, message: '请设置每日限制', trigger: 'change' }]
}

onMounted(() => {
  loadConfig()
})

async function loadConfig() {
  try {
    const res = await request.get('/api/lottery/admin/config')
    if (res) {
      Object.assign(form, res)
    }
  } catch (e) {
    console.error('加载配置失败:', e)
  }
}

async function handleSave() {
  try {
    await formRef.value.validate()
    saving.value = true
    await request.post('/api/lottery/admin/config', form)
    ElMessage.success('保存成功')
    goBack()
  } catch (e) {
    if (e !== false) {
      ElMessage.error('保存失败')
    }
  } finally {
    saving.value = false
  }
}

function goBack() {
  router.push('/marketing/lottery')
}
</script>

<style scoped>
.lottery-config-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e4e7ed;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.form-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.form-tip {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.form-actions {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 2px solid #e4e7ed;
  text-align: center;
  display: flex;
  justify-content: center;
  gap: 16px;
}

.form-actions .el-button {
  min-width: 140px;
  height: 44px;
  font-size: 16px;
  font-weight: 600;
}

.form-actions .el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.form-actions .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
}
</style>
