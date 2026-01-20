<template>
  <el-dialog
    v-model="visible"
    title="核销提货码"
    width="500px"
    destroy-on-close
    @close="handleClose"
  >
    <div v-if="pickupData" class="pickup-container">
      <!-- 核销码展-->
      <div class="pickup-code-display">
        <div class="code-label">核销码</div>
        <div class="code-value">{{ pickupData.pickupCode }}</div>
        <el-button
          type="primary"
          size="small"
          @click="copyCode"
          class="copy-btn"
        >
          复制
        </el-button>
      </div>

      <!-- 二维-->
      <div class="qrcode-container" v-if="pickupData.pickupCode">
        <canvas ref="qrcodeCanvas"></canvas>
        <div class="qrcode-tip">用户可扫描此二维码提货</div>
      </div>

      <!-- 提货信息 -->
      <el-descriptions :column="1" border class="mt-20">
        <el-descriptions-item label="订单号">
          {{ pickupData.orderNo || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="提货门店">
          {{ pickupData.shopName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="门店地址">
          {{ pickupData.shopAddress || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ pickupData.shopPhone || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="有效期至">
          <span :class="{ 'expired': isExpired }">
            {{ pickupData.validUntil || '-' }}
          </span>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 操作提示 -->
      <el-alert
        title="提货须知"
        type="info"
        :closable="false"
        class="mt-20"
      >
        <template #default>
          <div style="line-height: 1.8">
            1. 请将核销码或二维码出示给门店工作人员<br>
            2. 核实提货人身份后即可提货<br>
            3. 核销码仅限一次使用，提货后自动失效
          </div>
        </template>
      </el-alert>
    </div>

    <div v-else class="loading-container">
      <el-skeleton :rows="5" animated />
    </div>

    <template #footer>
      <el-button @click="handleClose">关闭</el-button>
      <el-button type="primary" @click="handlePrint">打印</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import QRCode from 'qrcode'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  orderId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['update:modelValue'])

const visible = ref(false)
const pickupData = ref(null)
const qrcodeCanvas = ref(null)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val && props.orderId) {
    loadPickupCode()
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 是否过期
const isExpired = computed(() => {
  if (!pickupData.value?.validUntil) return false
  return new Date(pickupData.value.validUntil) < new Date()
})

// 加载核销码信
const loadPickupCode = async () => {
  try {
    const response = await request.get(`/api/order/${props.orderId}/pickup-code`)
    pickupData.value = response.data || response
    
    // 验证核销码是否存
    if (!pickupData.value || !pickupData.value.pickupCode || pickupData.value.pickupCode.trim().length === 0) {
      ElMessage.warning('该订单暂无核销码，请稍后再试')
      visible.value = false
      return
    }
    
    // 生成二维
    await nextTick()
    if (qrcodeCanvas.value && pickupData.value.pickupCode) {
      generateQRCode(pickupData.value.pickupCode)
    }
  } catch (error) {
    console.error('获取核销码失败', error)
    ElMessage.error(error.message || '获取核销码失败')
    visible.value = false
  }
}

// 生成二维
const generateQRCode = async (code) => {
  try {
    await QRCode.toCanvas(qrcodeCanvas.value, code, {
      width: 200,
      margin: 2,
      color: {
        dark: '#000000',
        light: '#ffffff'
      }
    })
  } catch (error) {
    console.error('生成二维码失败', error)
  }
}

// 复制核销
const copyCode = () => {
  if (!pickupData.value?.pickupCode) return
  
  navigator.clipboard.writeText(pickupData.value.pickupCode).then(() => {
    ElMessage.success('核销码已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
  })
}

// 打印核销
const handlePrint = () => {
  window.print()
}

// 关闭对话
const handleClose = () => {
  visible.value = false
  pickupData.value = null
}
</script>

<style scoped>
.pickup-container {
  padding: 10px 0;
}

.pickup-code-display {
  text-align: center;
  padding: 30px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  margin-bottom: 20px;
  position: relative;
}

.code-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 10px;
}

.code-value {
  font-size: 36px;
  font-weight: 700;
  color: #ffffff;
  font-family: 'Courier New', monospace;
  letter-spacing: 8px;
  margin-bottom: 15px;
}

.copy-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.4);
  color: #ffffff;
}

.copy-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.qrcode-container {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.qrcode-container canvas {
  display: inline-block;
  border: 5px solid #ffffff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.qrcode-tip {
  margin-top: 10px;
  font-size: 13px;
  color: #909399;
}

.mt-20 {
  margin-top: 20px;
}

.expired {
  color: #f56c6c;
  font-weight: 600;
}

.loading-container {
  padding: 20px;
}

@media print {
  .el-dialog__footer {
    display: none;
  }
}
</style>
