<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>线上订单收入</h2>
      <p class="header-desc">查看小程序订单的支付记录和收入统计</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Money /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">今日收入</div>
              <div class="metric-value">¥{{ statistics.todayAmount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><ShoppingBag /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">今日订单数</div>
              <div class="metric-value">{{ statistics.todayCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">本月收入</div>
              <div class="metric-value">¥{{ statistics.monthAmount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">累计收入</div>
              <div class="metric-value">¥{{ statistics.totalAmount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="admin-filter-card" shadow="hover">
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="店铺">
          <el-select v-model="queryForm.shopId" placeholder="全部店铺" clearable style="width: 180px">
            <el-option 
              v-for="shop in shopList" 
              :key="shop.id" 
              :label="shop.name" 
              :value="shop.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="订单号">
          <el-input v-model="queryForm.orderNo" placeholder="请输入订单号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="用户ID">
          <el-input v-model="queryForm.userId" placeholder="请输入用户ID" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="queryForm.paymentType" placeholder="请选择" clearable style="width: 150px">
            <el-option label="微信支付" :value="1" />
            <el-option label="会员卡支付" :value="2" />
            <el-option label="混合支付" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryForm.orderStatus" placeholder="请选择" clearable style="width: 150px">
            <el-option label="待支付" :value="1" />
            <el-option label="已支付" :value="2" />
            <el-option label="已发货" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
            <el-option label="已退款" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 订单支付记录表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%" table-layout="auto">
        <el-table-column prop="orderNo" label="订单号" width="180" fixed="left" />
        <el-table-column prop="shopName" label="店铺" width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.shopName || '未分配' }}
          </template>
        </el-table-column>
        <el-table-column label="店铺位置" width="120" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.shopAddress || row.address || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100" align="center" />
        <el-table-column prop="payAmount" label="支付金额" width="120" align="right" >
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ row.payAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentType" label="支付方式" width="120" align="center" >
          <template #default="{ row }">
            <el-tag v-if="row.paymentType === 1" type="success">微信支付</el-tag>
            <el-tag v-else-if="row.paymentType === 2" type="primary">会员卡支付</el-tag>
            <el-tag v-else-if="row.paymentType === 3" type="warning">混合支付</el-tag>
            <el-tag v-else type="info">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="订单状态" width="100" align="center" >
          <template #default="{ row }">
            <el-tag v-if="row.orderStatus === 1" type="warning">待支付</el-tag>
            <el-tag v-else-if="row.orderStatus === 2" type="success">已支付</el-tag>
            <el-tag v-else-if="row.orderStatus === 3" type="primary">已发货</el-tag>
            <el-tag v-else-if="row.orderStatus === 4" type="success">已完成</el-tag>
            <el-tag v-else-if="row.orderStatus === 5" type="info">已取消</el-tag>
            <el-tag v-else-if="row.orderStatus === 6" type="info">已退款</el-tag>
            <el-tag v-else type="danger">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryType" label="配送方式" width="120" align="center" >
          <template #default="{ row }">
            <el-tag v-if="row.deliveryType === 1" type="primary">快递配送</el-tag>
            <el-tag v-else-if="row.deliveryType === 2" type="success">到店自提</el-tag>
            <el-tag v-else type="info">-</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" min-width="140">
          <template #default="{ row }">
            {{ formatDateTime(row.payTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="140">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center" >
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="goToDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        class="pagination"
      />
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="800px">
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="订单号">{{ currentRow.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentRow.userId }}</el-descriptions-item>
        <el-descriptions-item label="店铺名称">{{ currentRow.shopName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="店铺位置">{{ currentRow.shopLocation || '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品金额">
          <span style="color: #909399;">¥{{ currentRow.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="优惠金额">
          <span style="color: #67c23a;">-¥{{ currentRow.discountAmount || 0 }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ currentRow.payAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          <el-tag v-if="currentRow.paymentType === 1" type="success">微信支付</el-tag>
          <el-tag v-else-if="currentRow.paymentType === 2" type="primary">会员卡支付</el-tag>
          <el-tag v-else-if="currentRow.paymentType === 3" type="warning">混合支付</el-tag>
          <el-tag v-else type="info">未知</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="配送方式">
          <el-tag v-if="currentRow.deliveryType === 1" type="primary">快递配送</el-tag>
          <el-tag v-else-if="currentRow.deliveryType === 2" type="success">到店自提</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="收货人" v-if="currentRow.receiverName">
          {{ currentRow.receiverName }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话" v-if="currentRow.receiverPhone">
          {{ currentRow.receiverPhone }}
        </el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2" v-if="currentRow.receiverAddress">
          {{ currentRow.receiverAddress }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentRow.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ currentRow.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentRow.finishTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单备注" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Download, View, Money, ShoppingBag, TrendCharts, DataAnalysis } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const queryForm = reactive({
  shopId: null,
  orderNo: '',
  userId: '',
  paymentType: null,
  orderStatus: null
})

const shopList = ref([])

const dateRange = ref([])
const tableData = ref([])
const loading = ref(false)

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

const statistics = reactive({
  todayAmount: 0,
  todayCount: 0,
  monthAmount: 0,
  totalAmount: 0
})

const detailVisible = ref(false)
const currentRow = ref(null)

// 格式化时间，去掉T
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

// 跳转到详情页
const goToDetail = (row) => {
  router.push(`/finance/online-income/detail/${row.id}`)
}

// 查询订单列表
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.current,
      size: pagination.size,
      shopId: queryForm.shopId || undefined,
      orderNo: queryForm.orderNo || undefined,
      userId: queryForm.userId || undefined,
      paymentType: queryForm.paymentType || undefined,
      orderStatus: queryForm.orderStatus || undefined
    }
    
    // 只查询已支付的订单
    if (!params.orderStatus) {
      params.payStatus = 1 // 1-已支付
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    const res = await request({
      url: '/api/order/merchant/list',
      method: 'get',
      params
    })
    
    // 注意：axios拦截器已经返回了res.data，所以res就是数据对象
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 重置
const handleReset = () => {
  Object.assign(queryForm, {
    shopId: null,
    orderNo: '',
    userId: '',
    paymentType: null,
    orderStatus: null
  })
  dateRange.value = []
  pagination.current = 1
  handleQuery()
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await request({
      url: '/api/order/merchant/statistics',
      method: 'get',
      params: {
        payStatus: 1 // 只统计已支付订单
      }
    })
    
    // 注意：axios拦截器已经返回了res.data，所以res就是数据对象
    if (res) {
      statistics.todayAmount = res.todayAmount || 0
      statistics.todayCount = res.todayCount || 0
      statistics.monthAmount = res.monthAmount || 0
      statistics.totalAmount = res.totalAmount || 0
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 查看详情
const handleViewDetail = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

// 导出
const handleExport = async () => {
  try {
    const params = { ...queryForm }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    const res = await request({
      url: '/api/order/merchant/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `线上订单收入_${new Date().getTime()}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 加载店铺列表
const loadShopList = async () => {
  try {
    const res = await request({
      url: '/api/shops/list',
      method: 'get',
      params: { current: 1, size: 200 }
    })
    // 后端返回Page对象，records字段包含店铺列表
    const records = res.records || res.data?.records || []
    // 转换字段名：后端是shopName，前端需要name
    shopList.value = records.map(shop => ({
      id: shop.id,
      name: shop.shopName || shop.name || `店铺${shop.id}`
    }))
  } catch (error) {
    console.error('加载店铺列表失败:', error)
  }
}

// 监听下拉选择框变化，自动触发查询
watch(() => queryForm.shopId, () => {
  pagination.current = 1
  handleQuery()
})

watch(() => queryForm.paymentType, () => {
  pagination.current = 1
  handleQuery()
})

watch(() => queryForm.orderStatus, () => {
  pagination.current = 1
  handleQuery()
})

// 监听日期范围变化，自动触发查询
watch(dateRange, () => {
  pagination.current = 1
  handleQuery()
})

onMounted(() => {
  loadShopList()
  handleQuery()
  loadStatistics()
})
</script>

<style scoped>
.online-income-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
  width: 100%;
  overflow-x: auto;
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

.header-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
}

.query-form {
  margin-bottom: 20px;
}

/* 统计卡片 - 统一标准样式 */
.metrics-row {
  margin-bottom: 20px;
}

.metric-card {
  border-radius: 12px;
  transition: all 0.3s;
  border: none;
}

.metric-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.metric-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.metric-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.metric-icon .el-icon {
  font-size: 32px;
  color: white;
}

.metric-info {
  flex: 1;
}

.metric-label {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 8px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  color: #2c3e50;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
