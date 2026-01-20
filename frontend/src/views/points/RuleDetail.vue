<template>
  <div class="rule-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Medal /></el-icon>
        <h2 class="page-title">{{ isEdit ? (isCreate ? '新增积分规则' : '编辑积分规则') : '积分规则详情' }}</h2>
      </div>
      <div class="header-right">
                <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="rule || isEdit">
        <el-row :gutter="24">
          <!-- 左侧：基本信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">基本信息</span>
              </template>
              
              <template v-if="isEdit">
                <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
                  <el-form-item label="规则名称" prop="ruleName">
                    <el-input v-model="form.ruleName" placeholder="请输入规则名称" />
                  </el-form-item>

                  <el-form-item label="规则类型" prop="ruleType">
                    <el-select v-model="form.ruleType" placeholder="请选择规则类型" style="width: 100%">
                      <el-option label="签到积分" value="SIGN_IN" />
                      <el-option label="订单消费积分" value="ORDER_CONSUME" />
                      <el-option label="消费积分" value="CONSUME" />
                      <el-option label="分享积分" value="SHARE" />
                      <el-option label="评价积分" value="REVIEW" />
                      <el-option label="邀请积分" value="INVITE" />
                      <el-option label="生日积分" value="BIRTHDAY" />
                      <el-option label="注册积分" value="REGISTER" />
                      <el-option label="开卡积分" value="OPEN_CARD" />
                      <el-option label="完善基础信息" value="PROFILE_BASIC" />
                      <el-option label="完善生日信息" value="PROFILE_BIRTHDAY" />
                      <el-option label="完善地区信息" value="PROFILE_LOCATION" />
                      <el-option label="完善兴趣标签" value="PROFILE_INTERESTS" />
                      <el-option label="授权位置信息" value="PROFILE_GPS" />
                    </el-select>
                  </el-form-item>

                  <el-form-item label="积分数量" prop="points">
                    <el-input-number v-model="form.points" :min="1" style="width: 100%" />
                  </el-form-item>

                  <el-form-item label="有效期(天)" prop="validDays">
                    <el-input-number v-model="form.validDays" :min="0" style="width: 100%" />
                    <div class="form-tip">0表示永久有效</div>
                  </el-form-item>

                  <el-form-item label="规则说明" prop="description">
                    <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入规则说明" />
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">规则名称</label>
                      <div class="info-value">{{ rule.ruleName || '-' }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">规则类型</label>
                      <div class="info-value">
                        <el-tag>{{ getRuleTypeText(rule.ruleType) }}</el-tag>
                      </div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">积分数量</label>
                      <div class="info-value points">+{{ rule.points || 0 }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">有效期</label>
                      <div class="info-value">{{ rule.validDays === 0 ? '永久' : rule.validDays + '天' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="24">
                    <div class="info-item">
                      <label class="info-label">规则说明</label>
                      <div class="info-value description">{{ rule.description || '暂无说明' }}</div>
                    </div>
                  </el-col>
                </el-row>

                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">创建时间</label>
                      <div class="info-value">{{ formatDateTime(rule.createTime) }}</div>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="info-item">
                      <label class="info-label">更新时间</label>
                      <div class="info-value">{{ formatDateTime(rule.updateTime) }}</div>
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
                <span class="card-title">状态设置</span>
              </template>
              
              <template v-if="isEdit">
                <el-form :model="form" label-width="80px">
                  <el-form-item label="启用状态">
                    <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
                  </el-form-item>
                </el-form>
              </template>
              <template v-else>
                <div class="info-item">
                  <label class="info-label">启用状态</label>
                  <div class="info-value">
                    <el-tag :type="rule.status === 1 ? 'success' : 'danger'">{{ rule.status === 1 ? '启用' : '停用' }}</el-tag>
                  </div>
                </div>
              </template>
            </el-card>

            <el-card v-if="!isEdit && rule && (rule.ruleType === 'ORDER_CONSUME' || rule.ruleType === 'CONSUME')" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">积分换算</span>
              </template>
              
              <div class="info-item">
                <label class="info-label">换算规则</label>
                <div class="info-value">
                  <el-tag type="success">1元 = {{ rule.points }}积分</el-tag>
                </div>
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

      <el-empty v-else-if="!loading" description="积分规则不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Edit, Medal } from '@element-plus/icons-vue'
import { getPointsRuleDetail, createPointsRule, updatePointsRule } from '@/api/points'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const rule = ref(null)
const formRef = ref(null)

const isEdit = computed(() => route.path.includes('/edit'))
const isCreate = computed(() => !route.params.id)

const form = reactive({
  ruleName: '',
  ruleType: '',
  points: 10,
  validDays: 0,
  description: '',
  status: 1
})

const rules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  ruleType: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  points: [{ required: true, message: '请输入积分数量', trigger: 'blur' }]
}

const goBack = () => {
  router.push('/points/rules')
}

const handleEdit = () => {
  router.push(`/points/rules/edit/${rule.value.id}`)
}

const getRuleTypeText = (type) => {
  const typeMap = {
    SIGN_IN: '签到积分',
    ORDER_CONSUME: '订单消费积分',
    CONSUME: '消费积分',
    SHARE: '分享积分',
    REVIEW: '评价积分',
    INVITE: '邀请积分',
    BIRTHDAY: '生日积分',
    REGISTER: '注册积分',
    OPEN_CARD: '开卡积分',
    PROFILE_BASIC: '完善基础信息',
    PROFILE_BIRTHDAY: '完善生日信息',
    PROFILE_LOCATION: '完善地区信息',
    PROFILE_INTERESTS: '完善兴趣标签',
    PROFILE_GPS: '授权位置信息'
  }
  return typeMap[type] || type
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  // 处理ISO格式时间，移除T并格式化
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadRule = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getPointsRuleDetail(id)
    if (res) {
      rule.value = res
      if (isEdit.value) {
        Object.assign(form, res)
      }
    } else {
      ElMessage.error('积分规则不存在')
    }
  } catch (error) {
    console.error('加载积分规则失败:', error)
    ElMessage.error('加载积分规则失败')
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
      await createPointsRule(data)
      ElMessage.success('积分规则创建成功')
    } else {
      await updatePointsRule(route.params.id, data)
      ElMessage.success('积分规则更新成功')
    }
    
    goBack()
  } catch (error) {
    console.error('保存积分规则失败:', error)
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  if (route.params.id) {
    await loadRule()
  }
})
</script>

<style scoped lang="scss">
.rule-detail-page {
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
    
    &.points {
      font-size: 20px;
      font-weight: 600;
      color: #67c23a;
    }
    
    &.description {
      white-space: pre-wrap;
      background: #f8f9fa;
      padding: 12px;
      border-radius: 6px;
    }
  }
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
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
