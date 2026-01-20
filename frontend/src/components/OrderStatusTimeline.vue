<template>
  <div class="order-status-timeline">
    <el-timeline>
      <el-timeline-item
        v-for="(item, index) in timelineData"
        :key="index"
        :timestamp="item.time"
        :type="item.type"
        :color="item.color"
        :hollow="!item.completed"
        placement="top"
      >
        <div class="timeline-content">
          <div class="timeline-title" :class="{ completed: item.completed }">
            <el-icon v-if="item.completed" class="check-icon">
              <CircleCheckFilled />
            </el-icon>
            {{ item.title }}
          </div>
          <div v-if="item.description" class="timeline-desc">
            {{ item.description }}
          </div>
        </div>
      </el-timeline-item>
    </el-timeline>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { CircleCheckFilled } from '@element-plus/icons-vue'

const props = defineProps({
  orderData: {
    type: Object,
    required: true
  }
})

// 计算时间轴数据
const timelineData = computed(() => {
  const order = props.orderData
  const items = []

  // 1. 下单
  items.push({
    title: '提交订单',
    time: order.createTime || '',
    description: `订单号：${order.orderNo}`,
    completed: true,
    type: 'success',
    color: '#67C23A'
  })

  // 2. 支付
  if (order.payStatus === 1) {
    items.push({
      title: '支付成功',
      time: order.payTime || '',
      description: `支付方式：${order.payType || '未知'}`,
      completed: true,
      type: 'success',
      color: '#67C23A'
    })
  } else if (order.orderStatus >= 2) {
    items.push({
      title: '等待支付',
      time: '',
      description: '订单待支付',
      completed: false,
      type: 'info',
      color: '#909399'
    })
  }

  // 3. 发货
  if (order.orderStatus >= 3) {
    items.push({
      title: '商品已发货',
      time: order.deliverTime || '',
      description: order.logisticsCompany && order.logisticsNo 
        ? `${order.logisticsCompany}：${order.logisticsNo}`
        : '等待发货',
      completed: order.orderStatus >= 3,
      type: order.orderStatus >= 3 ? 'success' : 'info',
      color: order.orderStatus >= 3 ? '#67C23A' : '#909399'
    })
  }

  // 4. 收货/完成
  if (order.orderStatus >= 4) {
    items.push({
      title: '交易完成',
      time: order.finishTime || '',
      description: '订单已完成',
      completed: true,
      type: 'success',
      color: '#67C23A'
    })
  } else if (order.orderStatus === 3) {
    items.push({
      title: '等待收货',
      time: '',
      description: '商品配送中',
      completed: false,
      type: 'info',
      color: '#909399'
    })
  }

  // 5. 取消订单
  if (order.orderStatus === 5) {
    items.push({
      title: '订单已取消',
      time: order.cancelTime || '',
      description: order.cancelReason || '订单已取消',
      completed: true,
      type: 'danger',
      color: '#F56C6C'
    })
  }

  return items
})
</script>

<style scoped>
.order-status-timeline {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.timeline-content {
  padding-left: 12px;
}

.timeline-title {
  font-size: 16px;
  font-weight: 600;
  color: #606266;
  display: flex;
  align-items: center;
  margin-bottom: 4px;
}

.timeline-title.completed {
  color: #303133;
}

.check-icon {
  margin-right: 6px;
  font-size: 18px;
  color: #67C23A;
}

.timeline-desc {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

:deep(.el-timeline-item__timestamp) {
  font-size: 13px;
  color: #909399;
}

:deep(.el-timeline-item__node) {
  width: 16px;
  height: 16px;
}
</style>
