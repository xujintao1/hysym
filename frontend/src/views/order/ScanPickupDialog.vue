<template>
  <el-dialog
    v-model="visible"
    title="扫码确认提货"
    width="500px"
    destroy-on-close
    @close="handleClose"
  >
    <div class="scan-container">
      <!-- 扫码提示 -->
      <el-alert
        title="操作说明"
        type="info"
        :closable="false"
        class="mb-20"
      >
        <template #default>
          <div style="line-height: 1.8">
            1. 请让用户出示核销码或二维码<br>
            2. 在下方输入框输入核销码<br>
            3. 或使用扫码枪扫描二维码自动识别<br>
            4. 确认订单信息后点击"确认提货"
          </div>
        </template>
      </el-alert>

      <!-- 核销码输入 -->
      <el-form :model="form" label-width="100px">
        <el-form-item label="核销码">
          <el-input
            v-model="form.pickupCode"
            placeholder="请输入或扫描核销码"
            clearable
            ref="pickupCodeInput"
            @keyup.enter="handleSearch"
            autofocus
          >
            <template #append>
              <el-button
                :icon="Search"
                @click="handleSearch"
                :loading="searching"
              >
                查询
              </el-button>
            </template>
          </el-input>
        </el-form-item>
      </el-form>

      <!-- 订单信息 -->
      <div v-if="orderInfo" class="order-info">
        <el-divider content-position="left">订单信息</el-divider>
        
        <el-descriptions :column="2" >
          <el-descriptions-item label="订单号" :span="2">
            {{ orderInfo.orderNo }}
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="amount">¥{{ orderInfo.actualAmount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusTagType(orderInfo.status)">
              {{ getStatusText(orderInfo.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="收货人">
            {{ orderInfo.receiverName }}
          </el-descriptions-item>
          <el-descriptions-item label="联系电话">
            {{ orderInfo.receiverPhone }}
          </el-descriptions-item>
          <el-descriptions-item label="下单时间" :span="2">
            {{ orderInfo.createTime }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 商品列表 -->
        <el-divider content-position="left">商品清单</el-divider>
        <el-table :data="orderInfo.items" border style="width: 100%" >
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column prop="quantity" label="数量" width="80" align="center" />
          <el-table-column label="单价" width="100" align="right" >
            <template #default="{ row }">
              ¥{{ row.price }}
            </template>
          </el-table-column>
        </el-table>

        <!-- 提货确认 -->
        <div class="confirm-section">
          <el-alert
            v-if="orderInfo.status !== 2 && orderInfo.status !== 3"
            :title="`此订单状态不允许提货（当前状态：${getStatusText(orderInfo.status)}）`"
            type="warning"
            :closable="false"
            show-icon
          />
          <el-button
            v-else
            type="primary"
            size="large"
            style="width: 100%"
            :loading="confirming"
            @click="handleConfirm"
          >
            <el-icon style="margin-right: 5px"><Check /></el-icon>
            确认提货
          </el-button>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty
        v-else
        description="请输入核销码查询订单"
        :image-size="120"
      />
    </div>

    <template #footer>
      <el-button @click="handleClose">关闭</el-button>
      <el-button type="primary" @click="handleReset">重置</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Check } from '@element-plus/icons-vue'
import { queryPickupOrder, merchantScanConfirm } from '@/api/order'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = ref(false)
const form = ref({
  pickupCode: ''
})
const orderInfo = ref(null)
const searching = ref(false)
const confirming = ref(false)
const pickupCodeInput = ref(null)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    handleReset()
    // 自动聚焦到输入框
    nextTick(() => {
      pickupCodeInput.value?.focus()
    })
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 查询订单
const handleSearch = async () => {
  if (!form.value.pickupCode || !form.value.pickupCode.trim()) {
    ElMessage.warning('请输入核销码')
    return
  }

  searching.value = true
  try {
    // 调用查询API获取订单信息（不执行确认操作
    // 注意：axios拦截器已经返回了res.data，所以response就是订单对象本身
    const response = await queryPickupOrder(form.value.pickupCode.trim())
    
    if (response) {
      orderInfo.value = response
      ElMessage.success('订单查询成功')
    } else {
      ElMessage.error('未找到订单信息')
      orderInfo.value = null
    }
  } catch (error) {
    console.error('查询订单失败:', error)
    ElMessage.error(error.message || '查询订单失败，请检查核销码是否正确')
    orderInfo.value = null
  } finally {
    searching.value = false
  }
}

// 确认提货
const handleConfirm = async () => {
  if (!orderInfo.value) {
    ElMessage.warning('请先查询订单')
    return
  }

  // 允许status=2(已支付)或status=3(待取货)的订单提货
  if (orderInfo.value.status !== 2 && orderInfo.value.status !== 3) {
    ElMessage.warning('订单状态不允许提货')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认用户已提取商品？\n订单号：${orderInfo.value.orderNo}\n金额：¥${orderInfo.value.actualAmount}`,
      '确认提货',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    confirming.value = true
    const response = await merchantScanConfirm(form.value.pickupCode.trim())
    
    ElMessage.success('提货确认成功')
    emit('success', response)
    
    // 延迟关闭，让用户看到成功提示
    setTimeout(() => {
      handleClose()
    }, 1500)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认提货失败:', error)
      ElMessage.error(error.message || '确认提货失败')
    }
  } finally {
    confirming.value = false
  }
}

// 重置
const handleReset = () => {
  form.value.pickupCode = ''
  orderInfo.value = null
  searching.value = false
  confirming.value = false
  
  nextTick(() => {
    pickupCodeInput.value?.focus()
  })
}

// 关闭对话框
const handleClose = () => {
  visible.value = false
  handleReset()
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    1: '待支付',
    2: '已支付',
    3: '待取货',
    4: '已完成',
    5: '已取消',
    6: '已退款'
  }
  return statusMap[status] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'info',
    3: 'success',
    4: '',
    5: 'danger'
  }
  return typeMap[status] || 'info'
}
</script>

<style scoped>
.scan-container {
  padding: 10px 0;
}

.mb-20 {
  margin-bottom: 20px;
}

.order-info {
  margin-top: 20px;
}

.amount {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.confirm-section {
  margin-top: 20px;
}

::v-deep(.el-input-group__append) {
  padding: 0 15px;
}
</style>
