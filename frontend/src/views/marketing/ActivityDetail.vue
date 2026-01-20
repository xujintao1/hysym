<template>
  <div class="activity-detail-page">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">{{ isEdit ? '编辑活动' : (isView ? '活动详情' : '新建活动') }}</h2>
      </div>
      <div class="header-right">
        <el-button icon="ArrowLeft" @click="goBack">返回</el-button>
      </div>
    </div>

    <div class="form-container">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="120px">
        <el-tabs type="border-card">
          <el-tab-pane label="基本信息">
            <el-form-item label="活动名称" prop="title">
              <el-input v-model="form.title" placeholder="请输入活动名称" :disabled="isView" />
            </el-form-item>
            <el-form-item label="活动类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择活动类型" :disabled="isView">
                <el-option label="报名活动" value="signup" />
                <el-option label="拼团活动" value="group_buy" />
                <el-option label="秒杀活动" value="flash_sale" />
                <el-option label="折扣活动" value="discount" />
              </el-select>
            </el-form-item>
            <el-form-item label="活动描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入活动描述" :disabled="isView" />
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="报名设置">
            <el-form-item label="最大参与人数" prop="maxParticipants">
              <el-input-number v-model="form.maxParticipants" :min="1" :max="10000" placeholder="最大人数" :disabled="isView" />
            </el-form-item>
            <el-form-item label="报名所需积分" prop="signupPoints">
              <el-input-number v-model="form.signupPoints" :min="0" :max="10000" placeholder="所需积分" :disabled="isView" />
            </el-form-item>
            <el-form-item label="每人限报次数" prop="signupLimit">
              <el-input-number v-model="form.signupLimit" :min="1" :max="10" placeholder="限报次数" :disabled="isView" />
            </el-form-item>
            <el-form-item label="会员限制" prop="memberOnly">
              <el-select v-model="form.memberOnly" placeholder="请选择会员限制" :disabled="isView" clearable style="width: 100%;">
                <el-option label="不限（所有用户可参与）" value="" />
                <el-option 
                  v-for="level in memberLevels" 
                  :key="level.id" 
                  :label="level.name + '及以上'" 
                  :value="level.level.toString()" 
                />
              </el-select>
              <div class="form-tip">选择"不限"则所有用户可参与，选择具体等级则需达到该等级才能参与</div>
            </el-form-item>
            <el-form-item label="性别限制" prop="genderLimit">
              <el-radio-group v-model="form.genderLimit" :disabled="isView">
                <el-radio value="">不限</el-radio>
                <el-radio value="male">仅男性</el-radio>
                <el-radio value="female">仅女性</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="活动规则" prop="rules">
              <el-input v-model="form.rules" type="textarea" :rows="4" placeholder="活动规则详细说明" :disabled="isView" />
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="时间设置">
            <el-form-item label="报名开始时间">
              <el-date-picker v-model="form.signupStartTime" type="datetime" placeholder="报名开始时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" :disabled="isView" />
            </el-form-item>
            <el-form-item label="报名结束时间">
              <el-date-picker v-model="form.signupEndTime" type="datetime" placeholder="报名结束时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" :disabled="isView" />
            </el-form-item>
            <el-form-item label="活动开始时间">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="活动开始时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" :disabled="isView" />
            </el-form-item>
            <el-form-item label="活动结束时间">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="活动结束时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" :disabled="isView" />
            </el-form-item>
            <el-form-item label="使用时间说明">
              <el-input v-model="form.usageTime" placeholder="例如：12月31日 9:30-22:00" :disabled="isView" />
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="场次设置">
            <el-form-item label="活动详情标题" prop="detailTitle">
              <el-input v-model="form.detailTitle" placeholder="如：16积分兑跨年氦气气球" :disabled="isView" />
            </el-form-item>
            <el-form-item label="场次管理">
              <div class="session-list">
                <div v-for="(session, index) in sessionList" :key="index" class="session-item">
                  <el-row :gutter="10">
                    <el-col :span="4">
                      <el-input v-model="session.name" placeholder="场次名称" size="small" :disabled="isView" />
                    </el-col>
                    <el-col :span="4">
                      <el-input-number v-model="session.quota" :min="1" placeholder="名额" size="small" style="width: 100%;" :disabled="isView" />
                    </el-col>
                    <el-col :span="7">
                      <el-date-picker v-model="session.startTime" type="datetime" placeholder="开始时间" size="small" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" style="width: 100%;" :disabled="isView" />
                    </el-col>
                    <el-col :span="7">
                      <el-date-picker v-model="session.endTime" type="datetime" placeholder="结束时间" size="small" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm" style="width: 100%;" :disabled="isView" />
                    </el-col>
                    <el-col :span="2">
                      <el-button v-if="!isView" type="danger" size="small" icon="Delete" circle @click="removeSession(index)" />
                    </el-col>
                  </el-row>
                </div>
                <div>
                  <el-button v-if="!isView" type="primary" size="small" icon="Plus" @click="addSession">添加场次</el-button>
                  <el-button v-if="!isView" type="success" size="small" @click="autoGenerateSession">自动生成</el-button>
                </div>
              </div>
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="其他信息">
            <el-form-item label="活动地点" prop="location">
              <el-input v-model="form.location" placeholder="活动/兑换地点说明" :disabled="isView" />
            </el-form-item>
            <el-form-item label="温馨提醒" prop="reminder">
              <el-input v-model="form.reminder" placeholder="如：每人限报一次" :disabled="isView" />
            </el-form-item>
            <el-form-item label="注意事项">
              <el-input v-model="notesText" type="textarea" :rows="4" placeholder="每行一条注意事项" :disabled="isView" />
              <div class="form-tip">每行一条注意事项，保存时自动转换格式</div>
            </el-form-item>
            <el-form-item label="兑换地点">
              <el-input v-model="exchangeLocation" placeholder="如：1楼服务台" :disabled="isView" />
            </el-form-item>
          </el-tab-pane>
          
          <el-tab-pane label="图片设置">
            <el-form-item label="列表图片" prop="image">
              <ImageUpload v-model="form.image" tip="建议尺寸：750x340px（宽横幅）" :disabled="isView" :width="225" :height="102" />
            </el-form-item>
            <el-form-item label="横幅图片" prop="bannerImage">
              <ImageUpload v-model="form.bannerImage" tip="建议尺寸：1500x1000px（详情页横幅，2倍图）" :disabled="isView" :width="225" :height="150" />
            </el-form-item>
          </el-tab-pane>
        </el-tabs>
        
        <el-form-item label="状态" prop="status" style="margin-top: 20px;">
          <el-radio-group v-model="form.status" :disabled="isView">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <!-- 底部操作栏 -->
      <div v-if="!isView" class="form-actions">
        <el-button @click="goBack" size="large">取消</el-button>
        <el-button type="primary" @click="handleSubmit" size="large" :loading="submitLoading">
          {{ isEdit ? '保存修改' : '创建活动' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)

const isEdit = ref(false)
const isView = ref(false)
const activityId = ref(null)
const submitLoading = ref(false)

const sessionList = ref([])
const notesText = ref('')
const tagsText = ref('')
const exchangePoints = ref('')
const exchangeLocation = ref('')
const memberLevels = ref([])  // 会员等级列表

const form = reactive({
  id: null,
  title: '',
  bannerTitle: '',
  subtitle: '',
  type: 'signup',
  image: '',
  bannerImage: '',
  startTime: null,
  endTime: null,
  signupStartTime: null,
  signupEndTime: null,
  maxParticipants: null,
  signupPoints: 0,
  signupLimit: 1,
  memberOnly: '',
  genderLimit: null,
  rules: '',
  reminder: '',
  usageTime: '',
  location: '',
  notes: '',
  exchangeInfo: '',
  tags: '',
  detailTitle: '',
  sessions: '',
  description: '',
  status: 1
})

const formRules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }]
}

// 监听活动时间变化，自动填充使用时间说明
watch(
  () => [form.startTime, form.endTime],
  ([newStartTime, newEndTime]) => {
    if (newStartTime && newEndTime) {
      const formatTimeForDisplay = (dateTimeStr) => {
        if (!dateTimeStr) return ''
        const date = new Date(dateTimeStr.replace(' ', 'T'))
        const month = date.getMonth() + 1
        const day = date.getDate()
        const hours = String(date.getHours()).padStart(2, '0')
        const minutes = String(date.getMinutes()).padStart(2, '0')
        return { month, day, time: `${hours}:${minutes}` }
      }
      const start = formatTimeForDisplay(newStartTime)
      const end = formatTimeForDisplay(newEndTime)
      if (start.month === end.month && start.day === end.day) {
        form.usageTime = `${start.month}月${start.day}日 ${start.time}-${end.time}`
      } else {
        form.usageTime = `${start.month}月${start.day}日 ${start.time} - ${end.month}月${end.day}日 ${end.time}`
      }
    }
  },
  { deep: true }
)

const goBack = () => {
  router.push('/marketing/activity')
}

const addSession = () => {
  sessionList.value.push({
    name: `场次${sessionList.value.length + 1}`,
    quota: form.maxParticipants || 100,
    startTime: form.startTime ? form.startTime.substring(0, 16) : '',
    endTime: form.endTime ? form.endTime.substring(0, 16) : ''
  })
}

const removeSession = (index) => {
  sessionList.value.splice(index, 1)
}

const autoGenerateSession = () => {
  if (!form.startTime || !form.endTime) {
    ElMessage.warning('请先设置活动开始时间和结束时间')
    return
  }
  sessionList.value = [{
    name: '场次1',
    quota: form.maxParticipants || 100,
    startTime: form.startTime.substring(0, 16),
    endTime: form.endTime.substring(0, 16)
  }]
  ElMessage.success('已自动生成场次')
}

const parseFormToHelpers = () => {
  if (form.sessions) {
    try { sessionList.value = JSON.parse(form.sessions) } catch { sessionList.value = [] }
  } else { sessionList.value = [] }
  if (form.notes) {
    try {
      const arr = JSON.parse(form.notes)
      notesText.value = Array.isArray(arr) ? arr.join('\n') : form.notes
    } catch { notesText.value = form.notes }
  } else { notesText.value = '' }
  if (form.tags) {
    try {
      const arr = JSON.parse(form.tags)
      tagsText.value = Array.isArray(arr) ? arr.map(t => t.text || t).join(',') : form.tags
    } catch { tagsText.value = form.tags }
  } else { tagsText.value = '' }
  if (form.exchangeInfo) {
    try {
      const info = JSON.parse(form.exchangeInfo)
      exchangePoints.value = info.points || ''
      exchangeLocation.value = info.location || ''
    } catch { exchangePoints.value = ''; exchangeLocation.value = '' }
  } else { exchangePoints.value = ''; exchangeLocation.value = '' }
}

const helpersToForm = () => {
  form.sessions = sessionList.value.length > 0 ? JSON.stringify(sessionList.value) : ''
  if (notesText.value.trim()) {
    const arr = notesText.value.split('\n').filter(s => s.trim())
    form.notes = JSON.stringify(arr)
  } else { form.notes = '' }
  if (tagsText.value.trim()) {
    const arr = tagsText.value.split(',').filter(s => s.trim()).map((text, i) => ({ icon: `${i + 1}`, text: text.trim() }))
    form.tags = JSON.stringify(arr)
  } else { form.tags = '' }
  if (exchangePoints.value || exchangeLocation.value) {
    form.exchangeInfo = JSON.stringify({ points: exchangePoints.value, location: exchangeLocation.value })
  } else { form.exchangeInfo = '' }
}

const loadActivityDetail = async (id) => {
  try {
    const data = await request.get(`/api/promotion/${id}`)
    if (data) {
      Object.assign(form, data)
      parseFormToHelpers()
    }
  } catch (error) {
    ElMessage.error('获取活动详情失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      helpersToForm()
      if (isEdit.value) {
        await request.put('/api/promotion', form)
        ElMessage.success('更新成功')
      } else {
        await request.post('/api/promotion', form)
        ElMessage.success('创建成功')
      }
      router.push('/marketing/activity')
    } catch (error) {
      ElMessage.error('保存失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 获取会员等级列表
const loadMemberLevels = async () => {
  try {
    const res = await request.get('/api/member-level/list')
    console.log('会员等级API响应:', res)
    
    // 兼容两种响应格式：直接数组 或 { code, data } 对象
    let levels = null
    if (Array.isArray(res)) {
      levels = res
    } else if (res && res.code === 200 && res.data) {
      levels = res.data
    } else if (res && res.data && Array.isArray(res.data)) {
      levels = res.data
    }
    
    if (levels && levels.length > 0) {
      // 按level排序
      memberLevels.value = levels.sort((a, b) => a.level - b.level)
      console.log('会员等级列表:', memberLevels.value)
    }
  } catch (error) {
    console.error('获取会员等级列表失败:', error)
  }
}

onMounted(() => {
  const mode = route.query.mode
  activityId.value = route.params.id
  
  if (mode === 'view') {
    isView.value = true
    isEdit.value = false
  } else if (mode === 'edit' || activityId.value) {
    isEdit.value = true
    isView.value = false
  }
  
  // 加载会员等级列表
  loadMemberLevels()
  
  if (activityId.value) {
    loadActivityDetail(activityId.value)
  }
})
</script>

<style scoped>
.activity-detail-page {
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

.session-list {
  width: 100%;
}

.session-item {
  margin-bottom: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
}

.session-item:hover {
  background: #ecf5ff;
  border-color: #409eff;
}

.form-tip {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

/* 底部操作栏 */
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
  transition: all 0.3s ease;
}

.form-actions .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
}

/* 查看模式下，禁用的表单元素保持正常文字颜色 */
.activity-detail-page :deep(.el-input.is-disabled .el-input__inner),
.activity-detail-page :deep(.el-input.is-disabled .el-input__wrapper),
.activity-detail-page :deep(.el-textarea.is-disabled .el-textarea__inner),
.activity-detail-page :deep(.el-select.is-disabled .el-input__inner),
.activity-detail-page :deep(.el-input-number.is-disabled .el-input__inner),
.activity-detail-page :deep(.el-radio-group.is-disabled .el-radio__label),
.activity-detail-page :deep(.el-date-editor.is-disabled .el-input__inner) {
  color: #303133 !important;
  -webkit-text-fill-color: #303133 !important;
  cursor: default !important;
}

.activity-detail-page :deep(.el-input.is-disabled .el-input__wrapper),
.activity-detail-page :deep(.el-textarea.is-disabled .el-textarea__inner) {
  background-color: #f5f7fa !important;
}

.activity-detail-page :deep(.el-radio.is-disabled .el-radio__label) {
  color: #303133 !important;
}
</style>
