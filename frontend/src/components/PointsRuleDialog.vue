<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑积分规则' : '新增积分规则'"
    width="600px"
    destroy-on-close
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="规则名称" prop="ruleName">
        <el-input
          v-model="form.ruleName"
          placeholder="如：每日签到积分"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="规则类型" prop="ruleType">
        <el-select
          v-model="form.ruleType"
          placeholder="请选择规则类型"
          style="width: 100%"
          @change="handleTypeChange"
        >
          <el-option label="签到积分" value="SIGN_IN" />
          <el-option label="订单消费积分" value="ORDER_CONSUME" />
          <el-option label="消费积分" value="CONSUME" />
          <el-option label="分享积分" value="SHARE" />
          <el-option label="评价积分" value="REVIEW" />
          <el-option label="邀请积分" value="INVITE" />
          <el-option label="生日积分" value="BIRTHDAY" />
          <el-option label="注册积分" value="REGISTER" />
          <el-option label="开卡积分" value="OPEN_CARD" />
        </el-select>
      </el-form-item>

      <el-form-item label="积分数量" prop="points">
        <el-input-number
          v-model="form.points"
          :min="1"
          :max="10000"
          style="width: 100%"
        />
        <div class="form-tip">单次可获得的积分数量</div>
      </el-form-item>

      <!-- 消费积分特殊配置 -->
      <el-form-item
        v-if="showConsumeConfig"
        label="消费比例"
        prop="consumeRatio"
      >
        <el-row :gutter="10">
          <el-col :span="11">
            <el-input-number
              v-model="form.consumeAmount"
              :min="1"
              placeholder="消费金额"
              style="width: 100%"
            />
          </el-col>
          <el-col :span="2" style="text-align: center">元 =</el-col>
          <el-col :span="11">
            <el-input-number
              v-model="form.points"
              :min="1"
              placeholder="积分"
              style="width: 100%"
            />
          </el-col>
        </el-row>
        <div class="form-tip">每消费X元可获得Y积分</div>
      </el-form-item>

      <!-- 连续签到奖励 -->
      <el-form-item
        v-if="form.ruleType === 'SIGN_IN'"
        label="连续奖励"
      >
        <el-checkbox v-model="form.enableContinuous">
          启用连续签到额外奖励
        </el-checkbox>
        <el-row v-if="form.enableContinuous" :gutter="10" style="margin-top: 10px">
          <el-col :span="12">
            <el-input-number
              v-model="form.continuousDays"
              :min="2"
              :max="30"
              placeholder="连续天数"
              style="width: 100%"
            />
          </el-col>
          <el-col :span="12">
            <el-input-number
              v-model="form.bonusPoints"
              :min="1"
              placeholder="额外积分"
              style="width: 100%"
            />
          </el-col>
        </el-row>
        <div class="form-tip">连续签到N天可额外获得X积分</div>
      </el-form-item>

      <el-form-item label="有效期" prop="validDays">
        <el-input-number
          v-model="form.validDays"
          :min="0"
          :max="3650"
          style="width: 100%"
        />
        <span style="margin-left: 10px">天</span>
        <div class="form-tip">0表示永久有效</div>
      </el-form-item>

      <el-form-item label="规则说明" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          placeholder="请输入规则说明"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="启用状态">
        <el-switch
          v-model="form.status"
          :active-value="1"
          :inactive-value="0"
          active-text="启用"
          inactive-text="禁用"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        确定
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { createPointsRule, updatePointsRule } from '@/api/points'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  ruleData: {
    type: Object,
    default: () => ({})
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'success'])

// Reactive Data
const visible = ref(props.modelValue)
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  ruleName: '',
  ruleType: '',
  points: 10,
  validDays: 365,
  description: '',
  status: 1,
  // 消费积分配置
  consumeAmount: 1,
  // 签到奖励配置
  enableContinuous: false,
  continuousDays: 7,
  bonusPoints: 10
})

// Computed
const isEdit = computed(() => {
  return props.ruleData && props.ruleData.id
})

const showConsumeConfig = computed(() => {
  return form.ruleType === 'CONSUME' || form.ruleType === 'ORDER_CONSUME'
})

// 表单验证规则
const rules = {
  ruleName: [
    { required: true, message: '请输入规则名称', trigger: 'blur' }
  ],
  ruleType: [
    { required: true, message: '请选择规则类型', trigger: 'change' }
  ],
  points: [
    { required: true, message: '请输入积分数量', trigger: 'blur' }
  ],
  validDays: [
    { required: true, message: '请输入有效期', trigger: 'blur' }
  ]
}

// Watch
watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val && isEdit.value) {
    loadRuleData()
  } else if (val) {
    resetForm()
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

// Methods
const handleClose = () => {
  visible.value = false
}

const resetForm = () => {
  Object.assign(form, {
    ruleName: '',
    ruleType: '',
    points: 10,
    validDays: 365,
    description: '',
    status: 1,
    consumeAmount: 1,
    enableContinuous: false,
    continuousDays: 7,
    bonusPoints: 10
  })
  formRef.value?.clearValidate()
}

const loadRuleData = () => {
  const data = props.ruleData
  Object.assign(form, {
    ruleName: data.ruleName,
    ruleType: data.ruleType,
    points: data.points,
    validDays: data.validDays,
    description: data.description,
    status: data.status
  })
  
  // 加载扩展配置
  if (data.extra) {
    if (data.ruleType === 'CONSUME' || data.ruleType === 'ORDER_CONSUME') {
      form.consumeAmount = data.extra.consumeAmount || 1
    }
    if (data.ruleType === 'SIGN_IN') {
      form.enableContinuous = data.extra.enableContinuous || false
      form.continuousDays = data.extra.continuousDays || 7
      form.bonusPoints = data.extra.bonusPoints || 10
    }
  }
}

const handleTypeChange = () => {
  // 根据不同类型设置默认积分
  const defaultPoints = {
    SIGN_IN: 10,
    ORDER_CONSUME: 1,
    CONSUME: 1,
    SHARE: 5,
    REVIEW: 10,
    INVITE: 50,
    BIRTHDAY: 100,
    REGISTER: 100
  }
  form.points = defaultPoints[form.ruleType] || 10
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true

      try {
        // 构建提交数据
        const submitData = {
          ruleName: form.ruleName,
          ruleType: form.ruleType,
          points: form.points,
          validDays: form.validDays,
          description: form.description,
          status: form.status,
          extra: {}
        }

        // 添加扩展配置
        if (form.ruleType === 'CONSUME' || form.ruleType === 'ORDER_CONSUME') {
          submitData.extra.consumeAmount = form.consumeAmount
        }
        if (form.ruleType === 'SIGN_IN' && form.enableContinuous) {
          submitData.extra.enableContinuous = true
          submitData.extra.continuousDays = form.continuousDays
          submitData.extra.bonusPoints = form.bonusPoints
        }

        // 提交
        if (isEdit.value) {
          await updatePointsRule(props.ruleData.id, submitData)
          ElMessage.success('更新成功')
        } else {
          await createPointsRule(submitData)
          ElMessage.success('创建成功')
        }

        emit('success')
        visible.value = false
      } catch (error) {
        console.error('保存失败:', error)
        ElMessage.error(error.message || '操作失败，请重试')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.5;
}

:deep(.el-input-number) {
  width: 100%;
}
</style>
