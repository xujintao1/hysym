<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header-flex">
      <h2>{{ pageTitle }}</h2>
      <div class="header-actions">
        <el-button @click="goBack">
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>
    
    <el-card class="admin-form-card" shadow="hover">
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
              <el-input-number v-model="form.costPoints" :min="0" :max="1000" />
              <div class="form-tip">每次抽奖消耗的积分数量，设为0表示免费抽奖</div>
            </el-form-item>
            
            <el-form-item label="总次数限制" prop="totalLimit">
              <el-input-number v-model="form.totalLimit" :min="0" :max="100" />
              <div class="form-tip">每人总共可抽奖次数，0表示不限制，设置为1即“每人只能抽一次”</div>
            </el-form-item>
            
            <el-form-item label="每日限制" prop="dailyLimit">
              <el-input-number v-model="form.dailyLimit" :min="0" :max="100" />
              <div class="form-tip">每人每天最多抽奖次数，0表示不限制（如果设置了总次数，可设为0）</div>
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
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Back, TrophyBase } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const saving = ref(false)

// 是否为编辑模式
const isEdit = computed(() => !!route.query.id)
const pageTitle = computed(() => isEdit.value ? '编辑抽奖活动' : '创建抽奖活动')

const form = reactive({
  id: null,
  name: '',
  description: '',
  costPoints: 0,  // 默认免费
  totalLimit: 1,  // 默认每人只能抽1次
  dailyLimit: 0,  // 不限制每日次数
  rules: '',
  status: 0  // 新建活动默认不启用
})

const rules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  costPoints: [{ required: true, message: '请设置消耗积分', trigger: 'change' }]
}

onMounted(() => {
  if (route.query.id) {
    loadConfig(route.query.id)
  }
})

async function loadConfig(id) {
  try {
    const res = await request.get('/api/lottery/admin/config', { params: { id } })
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
.form-tip {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.form-actions {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #e4e7ed;
  text-align: center;
  display: flex;
  justify-content: center;
  gap: 16px;
}

.form-actions .el-button {
  min-width: 120px;
}
</style>
