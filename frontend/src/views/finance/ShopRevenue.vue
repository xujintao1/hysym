<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>店铺营业额报表</h2>
      <p class="header-desc">查看各店铺销售业绩和营业额统计</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Shop /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">店铺数量</div>
              <div class="metric-value">{{ statistics.shopCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">订单总数</div>
              <div class="metric-value">{{ statistics.totalOrders || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><Money /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">销售总额</div>
              <div class="metric-value">¥{{ formatMoney(statistics.salesAmount) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总收入</div>
              <div class="metric-value">¥{{ formatMoney(statistics.totalIncome) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索区域 -->
    <el-card class="admin-filter-card" shadow="hover">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="店铺">
          <el-select v-model="queryForm.shopId" placeholder="全部店铺" clearable style="width: 200px">
            <el-option 
              v-for="shop in shopList" 
              :key="shop.id" 
              :label="shop.name" 
              :value="shop.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 280px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData" :icon="Search">查询</el-button>
          <el-button @click="handleReset" :icon="Refresh">重置</el-button>
          <el-button type="success" @click="handleExport" :icon="Download">导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 店铺列表 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>店铺营业额明细</span>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="shopId" label="店铺ID" width="100" />
        <el-table-column prop="shopName" label="店铺名称" min-width="150" />
        <el-table-column prop="floor" label="楼层" width="80" align="center">
          <template #default="{ row }">
            {{ row.floor || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="区域" width="80" align="center">
          <template #default="{ row }">
            {{ row.location || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="店铺位置" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.address || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数（净）" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="info">{{ row.orderCount }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="销售额" width="140" align="right">
          <template #default="{ row }">
            <span class="money">¥{{ formatMoney(row.salesAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="退款支出" width="140" align="right">
          <template #default="{ row }">
            <span class="money refund">¥{{ formatMoney(row.refundAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="总收入" width="140" align="right">
          <template #default="{ row }">
            <span class="money highlight">¥{{ formatMoney(row.totalIncome) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="`${currentShop?.shopName || '店铺'} - 营业详情`" width="500px">
      <div class="detail-content" v-if="shopDetail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="今日订单">{{ shopDetail.todayOrders }} 单</el-descriptions-item>
          <el-descriptions-item label="今日营业额">¥{{ formatMoney(shopDetail.todayAmount) }}</el-descriptions-item>
          <el-descriptions-item label="本月订单">{{ shopDetail.monthOrders }} 单</el-descriptions-item>
          <el-descriptions-item label="本月营业额">¥{{ formatMoney(shopDetail.monthAmount) }}</el-descriptions-item>
          <el-descriptions-item label="累计订单">{{ shopDetail.totalOrders }} 单</el-descriptions-item>
          <el-descriptions-item label="累计营业额">¥{{ formatMoney(shopDetail.totalAmount) }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, Shop, ShoppingCart, Money, TrendCharts, RefreshLeft } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const shopList = ref([])
// 默认显示今日数据
const today = new Date().toISOString().split('T')[0]
const dateRange = ref([today, today])
const queryForm = reactive({
  shopId: null
})

const statistics = reactive({
  shopCount: 0,
  totalOrders: 0,
  salesAmount: 0,
  refundAmount: 0,
  totalIncome: 0
})

const detailVisible = ref(false)
const currentShop = ref(null)
const shopDetail = ref(null)


const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toFixed(2)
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

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      shopId: queryForm.shopId || undefined
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    const res = await request({
      url: '/api/finance/shop-revenue',
      method: 'get',
      params
    })

    if (res && res.data) {
      tableData.value = res.data.shopList || []
      statistics.shopCount = res.data.shopCount || 0
      statistics.totalOrders = res.data.totalOrders || 0
      statistics.salesAmount = res.data.salesAmount || 0
      statistics.refundAmount = res.data.refundAmount || 0
      statistics.totalIncome = res.data.totalIncome || 0
    } else if (res && res.shopList) {
      tableData.value = res.shopList || []
      statistics.shopCount = res.shopCount || 0
      statistics.totalOrders = res.totalOrders || 0
      statistics.salesAmount = res.salesAmount || 0
      statistics.refundAmount = res.refundAmount || 0
      statistics.totalIncome = res.totalIncome || 0
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryForm.shopId = null
  // 重置为今日
  const today = new Date().toISOString().split('T')[0]
  dateRange.value = [today, today]
  loadData()
}

const handleExport = async () => {
  if (tableData.value.length === 0) {
    ElMessage.warning('没有数据可导出')
    return
  }
  
  try {
    ElMessage.info('正在导出数据...')
    
    // 构建CSV内容
    const headers = ['店铺ID', '店铺名称', '订单数', '销售额', '退款支出', '总收入']
    const rows = tableData.value.map(row => [
      row.shopId,
      row.shopName,
      row.orderCount,
      formatMoney(row.salesAmount),
      formatMoney(row.refundAmount),
      formatMoney(row.totalIncome)
    ])
    
    // 添加汇总行
    rows.push([
      '合计',
      '-',
      statistics.totalOrders,
      formatMoney(statistics.salesAmount),
      formatMoney(statistics.refundAmount),
      formatMoney(statistics.totalIncome)
    ])
    
    // 生成CSV
    const csvContent = [
      headers.join(','),
      ...rows.map(row => row.map(cell => `"${cell}"`).join(','))
    ].join('\n')
    
    // 添加BOM以支持中文
    const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    
    // 文件名包含日期范围
    const dateStr = dateRange.value ? `${dateRange.value[0]}_${dateRange.value[1]}` : new Date().toISOString().slice(0, 10)
    link.download = `店铺营业额报表_${dateStr}.csv`
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请重试')
  }
}

const viewDetail = (row) => {
  // 传递日期范围参数到详情页面
  const query = {}
  if (dateRange.value && dateRange.value.length === 2) {
    query.startDate = dateRange.value[0]
    query.endDate = dateRange.value[1]
  }
  router.push({ 
    path: `/finance/shop-revenue/detail/${row.shopId}`,
    query 
  })
}

onMounted(() => {
  loadShopList()
  loadData()
})
</script>

<style scoped>
.shop-revenue-page {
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
  color: #303133;
}

.page-description {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.filter-card {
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

.table-card {
  border-radius: 12px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
}

.money {
  font-family: 'DIN Alternate', monospace;
  color: #606266;
}

.money.highlight {
  color: #67c23a;
  font-weight: 600;
}

.money.refund {
  color: #e74c3c;
}

.stat-value.refund-text {
  color: #e74c3c;
}

.stat-value.income-text {
  color: #67c23a;
}

.detail-content {
  padding: 20px 0;
}
</style>
