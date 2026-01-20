<template>
  <div class="income-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><ShoppingBag /></el-icon>
        <h2 class="page-title">线上订单详情</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="order">
        <el-row :gutter="24">
          <!-- 左侧：订单信息 -->
          <el-col :span="16">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">订单信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">订单号</label>
                    <div class="info-value order-no">{{ order.orderNo || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">用户ID</label>
                    <div class="info-value">{{ order.userId || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">店铺名称</label>
                    <div class="info-value">{{ order.shopName || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">店铺位置</label>
                    <div class="info-value">{{ order.shopAddress || order.address || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">配送方式</label>
                    <div class="info-value">
                      <el-tag v-if="order.deliveryType === 1" type="primary">快递配送</el-tag>
                      <el-tag v-else-if="order.deliveryType === 2" type="success">到店自提</el-tag>
                      <span v-else>-</span>
                    </div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">支付方式</label>
                    <div class="info-value">
                      <el-tag v-if="order.paymentType === 1" type="success">微信支付</el-tag>
                      <el-tag v-else-if="order.paymentType === 2" type="primary">余额支付</el-tag>
                      <span v-else>-</span>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 商品信息 -->
            <el-card class="form-card" shadow="never" v-if="order.items && order.items.length > 0">
              <template #header>
                <span class="card-title">商品信息</span>
              </template>
              
              <div class="product-list">
                <div v-for="item in order.items" :key="item.id" class="product-item">
                  <el-image 
                    v-if="item.productImage" 
                    :src="item.productImage" 
                    class="product-image"
                    fit="cover"
                  />
                  <div class="product-info">
                    <div class="product-name">{{ item.productName }}</div>
                    <div class="product-specs" v-if="item.skuName || item.specs">{{ item.skuName || item.specs }}</div>
                    <div class="product-price">
                      <span class="price">¥{{ item.price }}</span>
                      <span class="quantity">x{{ item.quantity }}</span>
                      <span class="subtotal">小计: ¥{{ item.subtotal || (item.price * item.quantity).toFixed(2) }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>

            <!-- 金额信息 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">金额明细</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="amount-card">
                    <div class="amount-label">商品金额</div>
                    <div class="amount-value">¥{{ order.totalAmount || 0 }}</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="amount-card discount">
                    <div class="amount-label">优惠金额</div>
                    <div class="amount-value">-¥{{ order.discountAmount || 0 }}</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="amount-card pay">
                    <div class="amount-label">实付金额</div>
                    <div class="amount-value">¥{{ order.payAmount || 0 }}</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 收货信息 -->
            <el-card v-if="order.receiverName" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">收货信息</span>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">收货人</label>
                    <div class="info-value">{{ order.receiverName || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <label class="info-label">联系电话</label>
                    <div class="info-value">{{ order.receiverPhone || '-' }}</div>
                  </div>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="24">
                  <div class="info-item">
                    <label class="info-label">收货地址</label>
                    <div class="info-value">{{ order.receiverAddress || '-' }}</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 订单备注 -->
            <el-card v-if="order.remark" class="form-card" shadow="never">
              <template #header>
                <span class="card-title">订单备注</span>
              </template>
              <div class="remark-content">{{ order.remark }}</div>
            </el-card>
          </el-col>

          <!-- 右侧：状态和时间 -->
          <el-col :span="8">
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">订单状态</span>
              </template>
              
              <div class="status-display">
                <el-tag :type="getStatusType(order.orderStatus)" size="large">
                  {{ getStatusText(order.orderStatus) }}
                </el-tag>
              </div>
            </el-card>

            <!-- 时间信息 -->
            <el-card class="form-card" shadow="never">
              <template #header>
                <span class="card-title">时间信息</span>
              </template>
              
              <el-timeline>
                <el-timeline-item
                  :timestamp="formatDateTime(order.createTime)"
                  placement="top"
                  type="primary"
                >
                  订单创建
                </el-timeline-item>
                <el-timeline-item
                  v-if="order.payTime"
                  :timestamp="formatDateTime(order.payTime)"
                  placement="top"
                  type="success"
                >
                  支付完成
                </el-timeline-item>
                <el-timeline-item
                  v-if="order.deliveryTime"
                  :timestamp="formatDateTime(order.deliveryTime)"
                  placement="top"
                  type="primary"
                >
                  已发货
                </el-timeline-item>
                <el-timeline-item
                  v-if="order.finishTime"
                  :timestamp="formatDateTime(order.finishTime)"
                  placement="top"
                  type="success"
                >
                  订单完成
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </el-col>
        </el-row>
      </template>

      <el-empty v-else-if="!loading" description="订单不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, ShoppingBag } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const order = ref(null)

const goBack = () => {
  router.push('/finance/online-income')
}

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: 'success', 3: 'primary', 4: 'success', 5: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 1: '待支付', 2: '已支付', 3: '已发货', 4: '已完成', 5: '已取消', 6: '已退款' }
  return texts[status] || '未知'
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

const loadOrder = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await request({
      url: `/api/order/${id}/detail`,
      method: 'get'
    })
    if (res) {
      order.value = res
    } else {
      ElMessage.error('订单不存在')
    }
  } catch (error) {
    console.error('加载订单详情失败:', error)
    ElMessage.error('加载订单详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadOrder()
})
</script>

<style scoped lang="scss">
.income-detail-page {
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
    
    &.order-no {
      font-family: monospace;
      color: #667eea;
    }
  }
}

.amount-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  
  .amount-label {
    font-size: 13px;
    color: #909399;
    margin-bottom: 8px;
  }
  
  .amount-value {
    font-size: 20px;
    font-weight: 600;
    color: #303133;
  }
  
  &.discount .amount-value {
    color: #67c23a;
  }
  
  &.pay {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .amount-label {
      color: rgba(255, 255, 255, 0.8);
    }
    
    .amount-value {
      color: #fff;
    }
  }
}

.remark-content {
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  color: #606266;
  line-height: 1.6;
}

.status-display {
  text-align: center;
  padding: 20px 0;
}

.product-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  
  .product-image {
    width: 80px;
    height: 80px;
    border-radius: 6px;
    flex-shrink: 0;
  }
  
  .product-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    
    .product-name {
      font-size: 14px;
      font-weight: 500;
      color: #303133;
      line-height: 1.4;
    }
    
    .product-specs {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
    
    .product-price {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-top: 8px;
      
      .price {
        font-size: 14px;
        color: #f56c6c;
        font-weight: 500;
      }
      
      .quantity {
        font-size: 13px;
        color: #909399;
      }
      
      .subtotal {
        font-size: 13px;
        color: #606266;
        margin-left: auto;
      }
    }
  }
}
</style>
