<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>订单管理</h2>
      <p class="header-desc">管理所有订单信息，支持查看、发货、退款等操作</p>
    </div>

    <!-- 订单统计卡片 -->
    <el-row :gutter="20" class="admin-metrics-row">
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-purple">
              <el-icon><List /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">总订单数</div>
              <div class="admin-metric-value">{{ orderStats.totalOrders }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-orange">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">待支付</div>
              <div class="admin-metric-value metric-value-warning">{{ orderStats.pendingPayOrders }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-blue">
              <el-icon><Box /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">待核销</div>
              <div class="admin-metric-value metric-value-primary">{{ orderStats.deliveredOrders }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-green">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">已完成</div>
              <div class="admin-metric-value metric-value-success">{{ orderStats.finishedOrders }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索区域 -->
    <el-card class="admin-filter-card" shadow="hover">
      <div class="filter-form">
        <el-row :gutter="16" align="middle">
          <el-col :span="4">
            <el-select
              v-model="searchForm.shopId"
              placeholder="所属店铺"
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="shop in shopList"
                :key="shop.id"
                :label="shop.shopName"
                :value="shop.id"
              />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-input
              v-model="searchForm.orderNo"
              placeholder="请输入订单号"
              clearable
            />
          </el-col>
          <el-col :span="3">
            <el-select
              v-model="searchForm.orderStatus"
              placeholder="订单状态"
              clearable
              style="width: 100%"
            >
              <el-option label="待支付" :value="1" />
              <el-option label="待核销" :value="2" />
              <el-option label="已完成" :value="4" />
              <el-option label="已取消" :value="5" />
              <el-option label="已退款" :value="6" />
            </el-select>
          </el-col>
          <el-col :span="3">
            <el-select
              v-model="searchForm.payStatus"
              placeholder="支付状态"
              clearable
              style="width: 100%"
            >
              <el-option label="未支付" :value="0" />
              <el-option label="已支付" :value="1" />
            </el-select>
          </el-col>
          <el-col :span="10" class="filter-buttons">
            <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
            <el-button @click="handleReset" :icon="Refresh">重置</el-button>
            <!-- <el-button type="success" @click="showScanDialog = true" :icon="Iphone">扫码提货</el-button> -->
          </el-col>
        </el-row>
      </div>
    </el-card>

    <el-card class="admin-table-card" shadow="hover">

      <!-- 批量操作工具栏 -->
      <div v-if="selectedOrders.length > 0" class="batch-toolbar">
        <el-alert
          :title="`已选择 ${selectedOrders.length} 个订单`"
          type="info"
          :closable="false"
        >
          <template #default>
            <el-button size="small" @click="handleClearSelection">清空选择</el-button>
            <el-button size="small" type="success" @click="handleBatchExport">批量导出</el-button>
            <el-button size="small" type="danger" @click="handleBatchDelete">批量删除</el-button>
          </template>
        </el-alert>
      </div>

      <!-- 表格区域 -->
      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="tableData"
        stripe
        border
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip />
        <el-table-column label="支付订单号" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.paymentNo" style="font-family: monospace; font-size: 12px;">
              {{ scope.row.paymentNo }}
            </span>
            <span v-else style="color: #c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="shopName" label="所属店铺" min-width="120" show-overflow-tooltip />
        <el-table-column label="店铺位置" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            <span>{{ scope.row.shopAddress || scope.row.address || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="用户" min-width="100" >
          <template #default="scope">
            <div>{{ scope.row.userName || '用户' + scope.row.userId }}</div>
            <div style="font-size: 12px; color: #909399;">ID: {{ scope.row.userId }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" min-width="100" align="right" >
          <template #default="scope">
            <span class="amount-text">￥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付" min-width="90" align="right" >
          <template #default="scope">
            <span class="amount-text">￥{{ scope.row.payAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="优惠券" min-width="100" >
          <template #default="scope">
            <el-tag v-if="scope.row.couponId" type="danger" size="small">
              {{ scope.row.couponName || '优惠券' }}
            </el-tag>
            <span v-else style="color: #c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="110" align="center" >
          <template #default="scope">
            <el-tag 
              :type="getStatusTagType(scope.row.orderStatus)" 
              size="small"
            >
              {{ getOrderStatusText(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支付" min-width="70" align="center" >
          <template #default="scope">
            <el-tag 
              :type="scope.row.payStatus === 1 ? 'success' : 'warning'" 
              size="small"
            >
              {{ scope.row.payStatus === 1 ? '已付' : '未付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支付方式" min-width="90" align="center" >
          <template #default="scope">
            <el-tag 
              v-if="scope.row.payStatus === 1"
              :type="scope.row.paymentType === 2 ? 'success' : 'primary'" 
              size="small"
            >
              {{ scope.row.paymentType === 2 ? '会员卡' : '微信' }}
            </el-tag>
            <span v-else style="color: #c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column label="核销码" min-width="90" align="center" >
          <template #default="scope">
            <el-tag v-if="scope.row.pickupCode" type="warning" size="small">
              {{ scope.row.pickupCode }}
            </el-tag>
            <span v-else style="color: #c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" min-width="150" align="center" >
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" >
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row)">
              详情
            </el-button>
            
            <!-- 退款中的订单：只显示查看详情，不显示其他操作按钮 -->
            <template v-if="!scope.row.refundStatus || scope.row.refundStatus === 0 || scope.row.refundStatus === 3">
              <!-- 正常订单或退款已拒绝的订单才显示操作按钮 -->
              <el-button 
                v-if="scope.row.orderStatus === 2 && (!scope.row.pickupCode || scope.row.pickupCode.trim().length === 0)" 
                size="small" 
                type="primary"
                @click="handleShowDeliverDialog(scope.row)"
              >
                发货
              </el-button>
              <!-- <el-button 
                v-if="scope.row.orderStatus === 2 && scope.row.pickupCode && scope.row.pickupCode.trim().length > 0" 
                size="small" 
                type="warning"
                @click="handleViewPickupCode(scope.row)"
              >
                核销
              </el-button> -->
              <el-button 
                v-if="scope.row.orderStatus === 2 && scope.row.pickupCode && scope.row.pickupCode.trim().length > 0" 
                size="small" 
                type="success"
                @click="handleFinish(scope.row)"
              >
                完成
              </el-button>
              <el-button 
                v-if="scope.row.orderStatus === 1" 
                size="small" 
                type="danger"
                @click="handleCancel(scope.row)"
              >
                取消
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 订单详情对话框（增强版） -->
    <el-dialog
      v-model="detailVisible"
      title="订单详情"
      width="900px"
      destroy-on-close
    >
      <div v-if="orderDetail" class="order-detail-content">
        <!-- 订单状态时间轴 -->
        <div class="detail-section">
          <div class="section-title">订单状态</div>
          <OrderStatusTimeline :order-data="orderDetail" />
        </div>

        <!-- 基本信息 -->
        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <el-descriptions :column="2" >
            <el-descriptions-item label="订单号">
              <span style="font-family: 'Courier New', monospace; color: #409EFF;">{{ orderDetail.orderNo }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ orderDetail.createTime }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <el-tag :type="getStatusTagType(orderDetail.orderStatus)" size="small">
                {{ getOrderStatusText(orderDetail) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="支付状态">
              <el-tag :type="orderDetail.payStatus === 1 ? 'success' : 'warning'" size="small">
                {{ orderDetail.payStatus === 1 ? '已支付' : '未支付' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="支付方式" v-if="orderDetail.paymentType">
              {{ orderDetail.paymentType === 1 ? '微信支付' : orderDetail.paymentType === 2 ? '余额支付' : '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="支付时间" v-if="orderDetail.payTime">{{ orderDetail.payTime }}</el-descriptions-item>
            <el-descriptions-item label="店铺名称" v-if="orderDetail.shopName">{{ orderDetail.shopName }}</el-descriptions-item>
            <el-descriptions-item label="配送方式">
              {{ orderDetail.deliveryType === 1 ? '快递配送' : orderDetail.deliveryType === 2 ? '到店自提' : '未知' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 商品信息 -->
        <div class="detail-section">
          <div class="section-title">商品清单</div>
          <el-table :data="orderDetail.items || []" >
            <el-table-column label="商品名称" prop="productName" min-width="200" />
            <el-table-column label="规格" prop="skuName" width="120" />
            <el-table-column label="单价" width="100" align="right" >
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column label="数量" prop="quantity" width="80" align="center" />
            <el-table-column label="小计" width="120" align="right" >
              <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 金额信息 -->
        <div class="detail-section">
          <div class="section-title">金额信息</div>
          <div class="amount-info">
            <div class="amount-row">
              <span class="label">商品金额：</span>
              <span class="value">¥{{ orderDetail.totalAmount || 0 }}</span>
            </div>
            <div class="amount-row">
              <span class="label">运费：</span>
              <span class="value">{{ orderDetail.freight > 0 ? '¥' + orderDetail.freight : '免运费' }}</span>
            </div>
            <!-- 优惠券信息 -->
            <div v-if="orderDetail.couponId" class="amount-row coupon-row">
              <span class="label">
                <el-icon style="margin-right: 4px; color: #f56c6c;"><TicketIcon /></el-icon>
                优惠券：
              </span>
              <span class="value coupon-name">{{ orderDetail.couponName || '优惠券' }}</span>
            </div>
            <div v-if="orderDetail.discountAmount > 0" class="amount-row">
              <span class="label">优惠金额：</span>
              <span class="value discount">-¥{{ orderDetail.discountAmount }}</span>
            </div>
            <div class="amount-row total">
              <span class="label">实付金额：</span>
              <span class="value primary">¥{{ orderDetail.payAmount || 0 }}</span>
            </div>
          </div>
        </div>

        <!-- 收货信息（隐藏，目前不需要） -->
        <!-- <div class="detail-section">
          <div class="section-title">收货信息</div>
          <el-descriptions :column="2" >
            <el-descriptions-item label="收货人">{{ orderDetail.receiverName }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ orderDetail.receiverPhone }}</el-descriptions-item>
            <el-descriptions-item label="收货地址" span="2">{{ orderDetail.receiverAddress }}</el-descriptions-item>
          </el-descriptions>
        </div> -->

        <!-- 提货信息 -->
        <div v-if="orderDetail.orderStatus >= 2 && orderDetail.pickupCode" class="detail-section">
          <div class="section-title">提货信息</div>
          
          <div class="pickup-info">
            <el-descriptions :column="2" >
              <el-descriptions-item label="配送方式">到店自提</el-descriptions-item>
              <el-descriptions-item label="核销码">
                <el-tag type="warning" size="large" style="font-size: 20px; font-weight: bold; padding: 10px 20px;">
                  {{ orderDetail.pickupCode }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="提货地址" span="2">
                <span style="color: #409EFF;">
                  <el-icon style="margin-right: 4px;"><Location /></el-icon>
                  {{ orderDetail.shopAddress || '待商家确认' }}
                </span>
              </el-descriptions-item>
            </el-descriptions>
            <el-alert
              type="info"
              :closable="false"
              style="margin-top: 10px;"
            >
              <template #title>
                <span style="font-size: 14px;">请凭此核销码到店自提，如有疑问请联系商家</span>
              </template>
            </el-alert>
          </div>
        </div>

        <!-- 买家留言 -->
        <div v-if="orderDetail.buyerMessage" class="detail-section">
          <div class="section-title">买家留言</div>
          <div class="remark-content buyer-message">
            <el-icon style="margin-right: 6px; color: #E6A23C;"><ChatDotRound /></el-icon>
            {{ orderDetail.buyerMessage }}
          </div>
        </div>

        <!-- 订单备注 -->
        <div v-if="orderDetail.remark" class="detail-section">
          <div class="section-title">订单备注</div>
          <div class="remark-content">{{ orderDetail.remark }}</div>
        </div>
      </div>
    </el-dialog>

    <!-- 发货对话框 -->
    <DeliverDialog
      v-model="deliverDialogVisible"
      :current-order="currentOrder"
      :selected-orders="selectedOrders"
      :is-batch="isBatchDeliver"
      @success="handleDeliverSuccess"
    />

    <!-- 扫码确认提货对话框 -->
    <ScanPickupDialog
      v-model="showScanDialog"
      @success="handleScanSuccess"
    />

    <!-- 核销码对话框 -->
    <PickupCodeDialog
      v-model="pickupCodeDialogVisible"
      :order-id="currentOrderId"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Ticket as TicketIcon, ChatDotRound, Location, Search, Refresh, Iphone } from '@element-plus/icons-vue'
import { getOrderList, updateOrderStatus, cancelOrder, finishOrder, getOrderStats, exportOrders } from '@/api/order'
import { getAllShops } from '@/api/shop'
import request from '@/api/request'
import DeliverDialog from '@/components/DeliverDialog.vue'
import OrderStatusTimeline from '@/components/OrderStatusTimeline.vue'
import PickupCodeDialog from './order/PickupCodeDialog.vue'
import ScanPickupDialog from './order/ScanPickupDialog.vue'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const orderDetail = ref(null)
const shopList = ref([])
const tableRef = ref(null)

// 发货相关
const deliverDialogVisible = ref(false)
const currentOrder = ref({})
const isBatchDeliver = ref(false)

// 核销码
const pickupCodeDialogVisible = ref(false)
const currentOrderId = ref(null)

// 扫码确认提货
const showScanDialog = ref(false)

// 批量操作
const selectedOrders = ref([])

// 订单统计
const orderStats = ref({
  totalOrders: 0,
  pendingPayOrders: 0,
  deliveredOrders: 0,
  finishedOrders: 0
})

// 搜索表单
const searchForm = reactive({
  shopId: null,
  orderNo: '',
  orderStatus: null,
  payStatus: null
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 获取订单状态标签类型
const getStatusTagType = (status) => {
  const types = {
    1: 'warning',  // 待支付
    2: 'primary',  // 待提货/待核销
    4: 'success',  // 已完成
    5: 'danger',   // 已取消
    6: 'info'      // 已退款
  }
  return types[status] || ''
}

// 获取订单状态类型（优先显示退款状态）
const getOrderStatusType = (status, refundStatus) => {
  // 优先判断退款状态
  if (refundStatus === 1) return 'warning'  // 退款待审核
  if (refundStatus === 2 || refundStatus === 4) return 'info'  // 退款已同意/已退款
  if (refundStatus === 3) return 'danger'  // 退款已拒绝
  
  // 正常订单状态
  const types = {
    1: 'warning',  // 待支付
    2: 'primary',  // 待提货
    4: 'success',  // 已完成
    5: 'danger',   // 已取消
    6: 'info'      // 已退款
  }
  return types[status] || ''
}

// 获取订单状态文本（优先显示退款状态）
const getOrderStatusText = (row) => {
  if (row.refundStatus && row.refundStatus > 0) {
    // 有退款状态，优先显示退款状态
    const refundStatusMap = {
      1: '待审核',
      2: '退款中',
      3: '已拒绝',
      4: '已退款'
    }
    return refundStatusMap[row.refundStatus] || '退款中'
  }
  
  // 正常订单状态
  if (row.orderStatus === 2) {
    // 已支付订单：根据是否有核销码判断
    return row.pickupCode ? '待核销' : '待发货'
  }
  
  const statusMap = {
    1: '待支付',
    3: '已发货',
    4: '已完成',
    5: '已取消',
    6: '已退款'
  }
  return statusMap[row.orderStatus] || '未知'
}

// 加载店铺列表
const loadShops = async () => {
  try {
    const response = await getAllShops()
    shopList.value = response || []
  } catch (error) {
    console.error('加载店铺列表失败:', error)
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      shopId: searchForm.shopId || undefined,
      orderNo: searchForm.orderNo || undefined,
      orderStatus: searchForm.orderStatus !== null ? searchForm.orderStatus : undefined,
      payStatus: searchForm.payStatus !== null ? searchForm.payStatus : undefined
    }
    
    const response = await getOrderList(params)
    if (response && response.records) {
      tableData.value = response.records
      pagination.total = response.total
    }
  } catch (error) {
    console.error('加载订单数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 加载订单统计
const loadOrderStats = async () => {
  try {
    const response = await getOrderStats()
    if (response) {
      orderStats.value = {
        totalOrders: response.totalOrders || 0,
        pendingPayOrders: response.pendingPayOrders || 0,
        deliveredOrders: response.deliveredOrders || 0,
        finishedOrders: response.finishedOrders || 0
      }
    }
  } catch (error) {
    console.error('加载订单统计失败:', error)
    ElMessage.error('加载统计数据失败')
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    shopId: null,
    orderNo: '',
    orderStatus: null,
    payStatus: null
  })
  handleSearch()
}

// 时间格式化函数
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  
  // 处理ISO 8601格式的时间字符串
  const date = new Date(dateStr)
  
  // 检查是否为有效日期
  if (isNaN(date.getTime())) return dateStr
  
  // 格式化为：YYYY-MM-DD HH:mm:ss
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 查看详情 - 跳转到订单详情页面
const handleViewDetail = (row) => {
  router.push(`/order/detail/${row.id}`)
}

// 显示发货对话框
const handleShowDeliverDialog = (row) => {
  currentOrder.value = row
  isBatchDeliver.value = false
  deliverDialogVisible.value = true
}

// 发货成功回调
const handleDeliverSuccess = () => {
  deliverDialogVisible.value = false
  loadData()
  loadOrderStats()
  handleClearSelection()
}

// 扫码确认提货成功回调
const handleScanSuccess = (order) => {
  ElMessage.success('提货确认成功')
  showScanDialog.value = false
  // 刷新订单列表和统计数据
  loadData()
  loadOrderStats()
}

// 完成订单
const handleFinish = async (row) => {
  try {
    await ElMessageBox.confirm('确认完成订单吗？', '提示', {
      type: 'warning'
    })
    
    await finishOrder(row.id)
    ElMessage.success('订单已完成')
    loadData()
    loadOrderStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成订单失败:', error)
      ElMessage.error('完成订单失败')
    }
  }
}

// 取消订单
const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确认取消订单吗？', '提示', {
      type: 'warning'
    })
    
    await cancelOrder(row.id)
    ElMessage.success('订单已取消')
    loadData()
    loadOrderStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
      ElMessage.error('取消订单失败')
    }
  }
}

// 批量选择
const handleSelectionChange = (selection) => {
  selectedOrders.value = selection
}

// 清空选择
const handleClearSelection = () => {
  tableRef.value?.clearSelection()
  selectedOrders.value = []
}

// 批量导出
const handleBatchExport = async () => {
  if (selectedOrders.value.length === 0) {
    ElMessage.warning('请先选择订单')
    return
  }

  try {
    const orderIds = selectedOrders.value.map(order => order.id)
    const blob = await exportOrders({ orderIds: orderIds.join(',') })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `订单导出_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
    handleClearSelection()
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请重试')
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedOrders.value.length === 0) {
    ElMessage.warning('请先选择要删除的订单')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认删除选中${selectedOrders.value.length} 个订单吗？此操作不可恢复！`,
      '批量删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )

    const orderIds = selectedOrders.value.map(order => order.id)
    await request.delete('/api/order/batch-delete', {
      data: orderIds
    })

    ElMessage.success(`成功删除 ${orderIds.length} 个订单`)
    handleClearSelection()
    loadData()
    loadOrderStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败，请重试')
    }
  }
}

// 分页变化
const handleSizeChange = (size) => {
  pagination.size = size
  loadData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadData()
}

// 查看核销码
const handleViewPickupCode = (row) => {
  currentOrderId.value = row.id
  pickupCodeDialogVisible.value = true
}

onMounted(() => {
  loadShops()
  loadData()
  loadOrderStats()
})
</script>

<style scoped>
.order-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e4e7ed;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.search-section {
  margin-bottom: var(--spacing-lg, 20px);
  padding: var(--spacing-lg, 20px);
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: var(--radius-lg, 12px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
}

.stats-row {
  margin-bottom: var(--spacing-lg, 20px);
}

.stats-card {
  text-align: center;
  border-radius: var(--radius-lg, 12px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: none;
  overflow: hidden;
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
}

.stats-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stats-content {
  padding: var(--spacing-xl, 24px);
}

.stats-number {
  font-size: 36px;
  font-weight: bold;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-clip: text;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: var(--spacing-sm, 12px);
}

.stats-label {
  color: var(--text-secondary, #909399);
  font-size: 14px;
  font-weight: 500;
}

.pagination {
  margin-top: var(--spacing-lg, 20px);
  display: flex;
  justify-content: flex-end;
}

.el-table {
  margin-top: var(--spacing-md, 16px);
}

/* 批量操作工具栏 */
.batch-toolbar {
  margin: 20px 0;
}

.batch-toolbar :deep(.el-alert__content) {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* 订单详情样式 */
.order-detail-content {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid #409EFF;
}

/* 金额信息样式 */
.amount-info {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #fafbfc 100%);
  border-radius: 12px;
  border: 1px solid #e4e7ed;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  font-size: 14px;
  transition: background 0.2s;
}

.amount-row:hover {
  background: rgba(64, 158, 255, 0.05);
  border-radius: 6px;
  padding: 10px 8px;
}

.amount-row .label {
  color: #606266;
  display: flex;
  align-items: center;
  font-weight: 500;
}

.amount-row .value {
  font-weight: 600;
  color: #303133;
  font-family: 'Courier New', monospace;
}

.amount-row .value.discount {
  color: #F56C6C;
  font-weight: 700;
}

.amount-row .value.primary {
  color: #F56C6C;
  font-weight: 700;
}

/* 优惠券行样式 */
.amount-row.coupon-row {
  background: linear-gradient(90deg, #fff5f5 0%, #fff 100%);
  border-left: 3px solid #f56c6c;
  padding: 10px 12px;
  margin: 4px 0;
  border-radius: 6px;
}

.amount-row.coupon-row .coupon-name {
  color: #f56c6c;
  font-weight: 600;
  font-size: 13px;
}

.amount-row.total {
  margin-top: 12px;
  padding-top: 14px;
  border-top: 2px dashed #DCDFE6;
  font-size: 16px;
  background: rgba(245, 108, 108, 0.05);
  padding: 14px 8px 10px;
  border-radius: 8px;
}

.amount-row.total .label {
  font-weight: 700;
  color: #303133;
}

.amount-row.total .value {
  color: #F56C6C;
  font-size: 20px;
  font-weight: 800;
}

/* 备注内容 */
.remark-content {
  padding: 12px;
  background: #FDF6EC;
  border-left: 4px solid #E6A23C;
  border-radius: 4px;
  color: #606266;
  line-height: 1.6;
}

.remark-content.buyer-message {
  background: #f0f9ff;
  border-left: 4px solid #409EFF;
  display: flex;
  align-items: center;
  font-style: italic;
}
</style>
