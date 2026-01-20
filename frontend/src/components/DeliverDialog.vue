<template>
  <el-dialog
    v-model="visible"
    :title="isBatch ? '批量发货' : '订单发货'"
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
      <el-form-item v-if="!isBatch" label="订单号">
        <el-input v-model="currentOrder.orderNo" disabled />
      </el-form-item>
      
      <el-form-item v-if="isBatch" label="订单数量">
        <el-tag type="info">{{ selectedOrders.length }} 个订单</el-tag>
      </el-form-item>

      <!-- 配送方式 -->
      <el-form-item label="配送方式">
        <el-tag type="success" size="large">
          <el-icon><Shop /></el-icon>
          门店自提
        </el-tag>
      </el-form-item>

      <!-- 门店自提信息 -->
        <el-form-item label="核销码" prop="pickupCode">
          <el-input
            v-model="form.pickupCode"
            placeholder="系统自动生成"
            readonly
          >
            <template #append>
              <el-button @click="generatePickupCode">生成</el-button>
            </template>
          </el-input>
          <div class="form-tip">
            核销码将自动生成，用户凭此码到店提货
          </div>
        </el-form-item>

        <el-form-item label="提货门店">
          <el-input
            :value="currentOrder?.shopName || '订单所属店铺'"
            readonly
            disabled
          />
          <div class="form-tip">
            自动使用订单所属店铺作为提货门店
          </div>
        </el-form-item>

      <el-form-item label="发货备注">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          placeholder="选填，如特殊说明可在此备注"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        确认发货
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Shop } from '@element-plus/icons-vue'
import { deliverOrder, batchDeliverOrders } from '@/api/order'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  currentOrder: {
    type: Object,
    default: () => ({})
  },
  selectedOrders: {
    type: Array,
    default: () => []
  },
  isBatch: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'success'])

// Reactive Data
const visible = ref(props.modelValue)
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  deliveryType: 2, // 门店自提
  pickupCode: '',
  remark: ''
})

// 表单验证规则
const rules = {
  pickupCode: [
    {
      required: true,
      message: '请生成核销码',
      trigger: 'blur'
    }
  ]
}

// Watch
watch(() => props.modelValue, (val) => {
  visible.value = val
})

watch(visible, (val) => {
  emit('update:modelValue', val)
  if (!val) {
    resetForm()
  }
})

// Methods
const handleClose = () => {
  visible.value = false
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    deliveryType: 2,
    pickupCode: '',
    remark: ''
  })
  // 自动生成核销码
  generatePickupCode()
}

// 生成唯一核销码
const generatePickupCode = () => {
  // 使用时间戳（毫秒）+ 订单ID后4位 + 4位随机数
  const timestamp = Date.now().toString()
  const orderId = props.currentOrder?.id?.toString() || '0000'
  const orderSuffix = orderId.slice(-4).padStart(4, '0')
  const random = Math.floor(Math.random() * 10000).toString().padStart(4, '0')
  
  // 格式: TH + 时间戳后8位 + 订单ID后4位 + 随机4位
  // 例如: TH12345678-1234-5678
  form.pickupCode = `TH${timestamp.slice(-8)}-${orderSuffix}-${random}`
  ElMessage.success('核销码已生成')
}


const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      
      try {
        if (props.isBatch) {
          // 批量发货
          const deliveryData = props.selectedOrders.map(order => ({
            orderId: order.id,
            deliveryType: 2,
            pickupCode: form.pickupCode,
            remark: form.remark
          }))
          
          await batchDeliverOrders(deliveryData)
          ElMessage.success(`批量发货成功，共${props.selectedOrders.length}个订单`)
        } else {
          // 单个发货
          await deliverOrder({
            orderId: props.currentOrder.id,
            deliveryType: 2,
            pickupCode: form.pickupCode,
            remark: form.remark
          })
          ElMessage.success('发货成功')
        }
        
        emit('success')
        visible.value = false
      } catch (error) {
        console.error('发货失败:', error)
        const errorMsg = error.message || error.msg || '发货失败，请重试'
        
        // 如果是核销码重复错误，自动重新生成
        if (errorMsg.includes('核销码已存在') || errorMsg.includes('核销码重复')) {
          ElMessage.warning('核销码重复，已自动重新生成，请再次确认发货')
          generatePickupCode()
        } else {
          ElMessage.error(errorMsg)
        }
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
}

:deep(.el-select-dropdown__item) {
  padding: 8px 20px;
}
</style>
