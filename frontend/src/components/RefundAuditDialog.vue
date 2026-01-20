<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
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
      <!-- 退款信息 -->
      <el-form-item label="退款单号">
        <el-input v-model="refundData.refundNo" disabled />
      </el-form-item>

      <el-form-item label="订单号">
        <el-input v-model="refundData.orderNo" disabled />
      </el-form-item>

      <el-form-item label="退款金额">
        <el-input v-model="refundAmountDisplay" disabled>
          <template #prepend>¥</template>
        </el-input>
      </el-form-item>

      <el-form-item label="退款原因">
        <el-input
          v-model="refundData.reason"
          type="textarea"
          :rows="2"
          disabled
        />
      </el-form-item>

      <!-- 审核操作 -->
      <el-divider />

      <el-form-item label="审核结果" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :value="2">
            <el-icon color="#67C23A"><CircleCheckFilled /></el-icon>
            同意退款
          </el-radio>
          <el-radio :value="3">
            <el-icon color="#F56C6C"><CircleCloseFilled /></el-icon>
            拒绝退款
          </el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item
        v-if="form.status === 2"
        label="退款方式"
        prop="refundMethod"
      >
        <el-radio-group v-model="form.refundMethod">
          <el-radio :value="1">原路退回</el-radio>
          <el-radio :value="2">退到余额</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="审核备注" prop="auditRemark">
        <el-input
          v-model="form.auditRemark"
          type="textarea"
          :rows="3"
          :placeholder="form.status === 2 ? '同意退款的备注（选填）' : '请说明拒绝原因'"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        确认提交
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'
import { auditRefund, processRefund } from '@/api/refund'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  refundData: {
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
  status: 2,           // 2-同意 3-拒绝
  refundMethod: 1,     // 1-原路退回 2-退到余额
  auditRemark: ''
})

// Computed
const dialogTitle = computed(() => {
  return `退款审核 - ${props.refundData.refundNo || ''}`
})

const refundAmountDisplay = computed(() => {
  return props.refundData.amount || '0.00'
})

// 表单验证规则
const rules = computed(() => {
  const baseRules = {
    status: [
      { required: true, message: '请选择审核结果', trigger: 'change' }
    ]
  }

  // 如果拒绝，备注必填
  if (form.status === 3) {
    baseRules.auditRemark = [
      { required: true, message: '请说明拒绝原因', trigger: 'blur' }
    ]
  }

  // 如果同意，退款方式必选
  if (form.status === 2) {
    baseRules.refundMethod = [
      { required: true, message: '请选择退款方式', trigger: 'change' }
    ]
  }

  return baseRules
})

// Watch
watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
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
    status: 2,
    refundMethod: 1,
    auditRemark: ''
  })
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true

      try {
        // 只进行审核操作
        await auditRefund({
          id: props.refundData.id,
          status: form.status,
          refundMethod: form.status === 2 ? form.refundMethod : null,
          auditRemark: form.auditRemark
        })

        ElMessage.success(form.status === 2 ? '退款审核已通过' : '已拒绝退款')
        emit('success')
        visible.value = false
      } catch (error) {
        console.error('退款审核失败:', error)
        ElMessage.error(error.message || '操作失败，请重试')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.el-radio {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.el-radio .el-icon {
  margin-right: 4px;
  font-size: 18px;
}

.el-divider {
  margin: 20px 0;
}
</style>
