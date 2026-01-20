<template>
  <div class="order-detail-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Document /></el-icon>
        <h2 class="page-title">订单详情</h2>
      </div>
      <div class="header-right">
        <el-tag :type="getOrderStatusType(order?.orderStatus, order?.refundStatus)" size="large">
          {{ getOrderStatusText(order?.orderStatus, order?.refundStatus) }}
        </el-tag>
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="detail-content" v-loading="loading">
      <template v-if="order">
        <!-- 1. 订单综合信息 -->
        <el-card class="info-card" shadow="never">
          <template #header>
            <span class="card-title">订单综合信息</span>
          </template>
          
          <!-- 基本信息 -->
          <div class="section-container">
            <div class="section-title">基本信息</div>
            <el-descriptions :column="3" border>
              <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
              <el-descriptions-item label="订单状态">
                <el-tag :type="getOrderStatusType(order.orderStatus, order.refundStatus)" size="small">
                  {{ getOrderStatusText(order.orderStatus, order.refundStatus) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="支付状态">
                <el-tag :type="order.payStatus === 1 ? 'success' : 'warning'" size="small">
                  {{ order.payStatus === 1 ? '已支付' : '未支付' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ order.createTime || '-' }}</el-descriptions-item>
              <el-descriptions-item label="支付时间">{{ order.payTime || order.paymentTime || '-' }}</el-descriptions-item>
              <el-descriptions-item label="配送方式">
                {{ order.deliveryType === 1 ? '快递配送' : '到店自提' }}
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 用户信息 -->
          <div class="section-container">
            <div class="section-title">用户信息</div>
            <el-descriptions :column="3" border>
              <el-descriptions-item label="用户ID">{{ order.userId }}</el-descriptions-item>
              <el-descriptions-item label="用户名称">{{ order.userName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="用户手机">{{ order.userPhone || '-' }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 店铺信息 -->
          <div class="section-container no-margin">
            <div class="section-title">店铺信息</div>
            <el-descriptions :column="3" border>
              <el-descriptions-item label="店铺ID">{{ order.shopId || '-' }}</el-descriptions-item>
              <el-descriptions-item label="店铺名称">{{ order.shopName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="店铺位置">{{ order.shopLocation || '-' }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>

        <!-- 2. 履约与支付 -->
        <el-card class="info-card" shadow="never">
          <template #header>
            <span class="card-title">履约与支付</span>
          </template>

          <!-- 收货/自提信息 -->
          <div class="section-container">
            <div class="section-title">{{ order.deliveryType === 1 ? '收货信息' : '自提信息' }}</div>
            
            <!-- 快递配送 -->
            <el-descriptions :column="3" border v-if="order.deliveryType === 1">
              <el-descriptions-item label="收货人">{{ order.receiverName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ order.receiverPhone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="收货地址" :span="3">{{ order.receiverAddress || '-' }}</el-descriptions-item>
            </el-descriptions>
            
            <!-- 到店自提 -->
            <el-descriptions :column="3" border v-else>
              <el-descriptions-item label="自提码">
                <span class="pickup-code">{{ order.pickupCode || '-' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="自提店铺">{{ order.shopName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="店铺位置">{{ order.shopLocation || '-' }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 物流信息 (仅快递且有单号时显示) -->
          <div class="section-container" v-if="order.deliveryType === 1 && order.logisticsNo">
            <div class="section-title">物流信息</div>
            <el-descriptions :column="3" border>
              <el-descriptions-item label="物流公司">{{ order.logisticsCompany || '-' }}</el-descriptions-item>
              <el-descriptions-item label="物流单号">{{ order.logisticsNo || '-' }}</el-descriptions-item>
              <el-descriptions-item label="发货时间">{{ order.deliveryTime || '-' }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 支付信息 -->
          <div class="section-container no-margin">
            <div class="section-title">支付信息</div>
            <el-descriptions :column="3" border>
              <el-descriptions-item label="商品总额">
                <span class="amount">￥{{ order.totalAmount || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="优惠金额">
                <span class="discount">-￥{{ order.discountAmount || order.couponAmount || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="实付金额">
                <span class="pay-amount">￥{{ order.payAmount || order.actualAmount || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="优惠券" v-if="order.couponId">
                <el-tag type="danger" size="small">{{ order.couponName || '优惠券' }}</el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>

        <!-- 3. 商品与备注 -->
        <el-card class="info-card" shadow="never">
          <template #header>
            <span class="card-title">商品与备注</span>
          </template>
          
          <el-table :data="order.items || []" border stripe class="product-table">
            <el-table-column label="商品" min-width="250">
              <template #default="scope">
                <div class="product-info">
                  <el-image
                    v-if="scope.row.productImage"
                    :src="scope.row.productImage"
                    fit="cover"
                    class="product-image"
                  />
                  <div class="product-detail">
                    <div class="product-name">{{ scope.row.productName }}</div>
                    <div class="product-specs" v-if="scope.row.specs || scope.row.skuName">
                      {{ scope.row.specs || scope.row.skuName }}
                    </div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="单价" width="100" align="right">
              <template #default="scope">
                ￥{{ scope.row.price }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" align="center" />
            <el-table-column label="小计" width="100" align="right">
              <template #default="scope">
                <span class="amount">￥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}</span>
              </template>
            </el-table-column>
          </el-table>
          
          <!-- 商品明细汇总 -->
          <div class="order-summary">
            <div class="summary-row">
              <span class="summary-label">商品合计：</span>
              <span class="summary-value">￥{{ order.totalAmount || 0 }}</span>
            </div>
            <div class="summary-row" v-if="order.couponId || order.discountAmount || order.couponAmount">
              <span class="summary-label">优惠券抵扣：</span>
              <span class="summary-value discount">-￥{{ order.discountAmount || order.couponAmount || 0 }}</span>
            </div>
            <div class="summary-row total">
              <span class="summary-label">实付金额：</span>
              <span class="summary-value pay-amount">￥{{ order.payAmount || order.actualAmount || 0 }}</span>
            </div>
          </div>

          <!-- 备注信息 -->
          <div class="section-container top-margin" v-if="order.buyerMessage || order.cancelReason">
            <div class="section-title">备注信息</div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="买家留言" v-if="order.buyerMessage">
                {{ order.buyerMessage }}
              </el-descriptions-item>
              <el-descriptions-item label="取消原因" v-if="order.cancelReason">
                {{ order.cancelReason }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </template>

      <el-empty v-else-if="!loading" description="订单不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Document } from '@element-plus/icons-vue'
import { getOrderDetail } from '@/api/order'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const order = ref(null)

// 返回列表
const goBack = () => {
  router.push('/order/list')
}

// 订单状态类型（优先显示退款状态）
const getOrderStatusType = (status, refundStatus) => {
  // 优先判断退款状态
  if (refundStatus === 1) return 'warning'  // 退款待审核
  if (refundStatus === 2 || refundStatus === 4) return 'info'  // 退款已同意/已退款
  if (refundStatus === 3) return 'danger'  // 退款已拒绝
  
  // 正常订单状态
  const types = {
    1: 'warning',   // 待支付
    2: 'primary',   // 已支付
    3: 'info',      // 已发货
    4: 'success',   // 已完成
    5: 'danger',    // 已取消
    6: 'info'       // 已退款
  }
  return types[status] || 'info'
}

// 订单状态文本（优先显示退款状态）
const getOrderStatusText = (status, refundStatus) => {
  // 优先判断退款状态
  if (refundStatus === 1) return '退款待审核'
  if (refundStatus === 2) return '退款已同意'
  if (refundStatus === 3) return '退款已拒绝'
  if (refundStatus === 4) return '已退款'
  
  // 正常订单状态
  const texts = {
    1: '待支付',
    2: '已支付',
    3: '已发货',
    4: '已完成',
    5: '已取消',
    6: '已退款'
  }
  return texts[status] || '未知'
}

// 加载订单详情
const loadOrder = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('订单ID不存在')
    return
  }

  loading.value = true
  try {
    const res = await getOrderDetail(id)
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

onMounted(() => {
  loadOrder()
})
</script>

<style scoped lang="scss">
.order-detail-page {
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

.info-card {
  margin-bottom: 16px;
  border-radius: 12px;
  
  .card-title {
    font-weight: 600;
    color: #1a1d2c;
    font-size: 16px;
  }
}

/* 新增：分节样式 */
.section-container {
  margin-bottom: 24px;
  
  &.no-margin {
    margin-bottom: 0;
  }
  
  &.top-margin {
    margin-top: 24px;
  }
  
  .section-title {
    font-size: 14px;
    font-weight: 600;
    color: #606266;
    margin-bottom: 12px;
    padding-left: 8px;
    border-left: 3px solid #667eea;
    line-height: 1.2;
  }
}

.product-info {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .product-image {
    width: 60px;
    height: 60px;
    border-radius: 6px;
    flex-shrink: 0;
  }
  
  .product-detail {
    flex: 1;
    min-width: 0;
    
    .product-name {
      font-size: 14px;
      color: #303133;
      margin-bottom: 4px;
    }
    
    .product-specs {
      font-size: 12px;
      color: #909399;
    }
  }
}

.amount {
  color: #303133;
  font-weight: 500;
}

.discount {
  color: #f56c6c;
}

.pay-amount {
  color: #e6a23c;
  font-weight: 600;
  font-size: 16px;
}

.order-summary {
  margin-top: 16px;
  padding: 16px 20px;
  background: #f8f9fa;
  border-radius: 8px;
  text-align: right;
  
  .summary-row {
    display: flex;
    justify-content: flex-end;
    align-items: center;
    padding: 6px 0;
    
    &.total {
      border-top: 1px solid #e4e7ed;
      margin-top: 8px;
      padding-top: 12px;
    }
  }
  
  .summary-label {
    color: #606266;
    font-size: 14px;
  }
  
  .summary-value {
    min-width: 100px;
    text-align: right;
    font-size: 14px;
    color: #303133;
    
    &.discount {
      color: #f56c6c;
    }
    
    &.pay-amount {
      font-size: 18px;
      font-weight: 600;
      color: #e6a23c;
    }
  }
}

.pickup-code {
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
  letter-spacing: 2px;
}
</style>
