<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>线下收银流水</h2>
      <p class="header-desc">查看线下门店收银台的交易记录和统计（不包含线上订单）</p>
    </div>
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ statistics.todayConsumeAmount || 0 }}</div>
              <div class="stat-label">今日消费</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayCount || 0 }}</div>
              <div class="stat-label">今日笔数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><CreditCard /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ statistics.cardPayAmount || 0 }}</div>
              <div class="stat-label">会员卡支付</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ statistics.wechatPayAmount || 0 }}</div>
              <div class="stat-label">微信支付</div>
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
          <el-form-item label="会员卡号">
            <el-input v-model="queryForm.cardNo" placeholder="请输入会员卡号" clearable style="width: 160px" />
          </el-form-item>
          <el-form-item label="用户ID">
            <el-input v-model="queryForm.userId" placeholder="请输入用户ID" clearable style="width: 150px" />
          </el-form-item>
          <el-form-item label="交易类型">
            <el-select v-model="queryForm.transactionType" placeholder="请选择" clearable style="width: 150px">
              <el-option label="消费" :value="2" />
              <el-option label="充值" :value="1" />
              <el-option label="退款" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="支付方式">
            <el-select v-model="queryForm.paymentMethod" placeholder="请选择" clearable style="width: 150px">
              <el-option label="会员卡余额" value="CARD" />
              <el-option label="微信支付" value="WECHAT" />
            </el-select>
          </el-form-item>
          <el-form-item label="交易时间">
            <el-date-picker
              v-model="dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 380px"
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
    </el-card>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 交易记录表格 -->
        <el-table :data="tableData" v-loading="loading" border stripe style="width: 100%">
          <el-table-column prop="transactionNo" label="交易流水号" width="200" fixed="left" />
          <el-table-column prop="shopName" label="店铺" width="150" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.shopName || '未分配' }}
            </template>
          </el-table-column>
          <el-table-column prop="shopAddress" label="店铺位置" width="120" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.shopAddress || row.address || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="cardNumber" label="会员卡号" width="150" align="center" />
          <el-table-column prop="userName" label="用户名" width="100" />
          <el-table-column prop="transactionType" label="交易类型" width="100" align="center" >
            <template #default="{ row }">
              <el-tag v-if="row.transactionType === 1" type="success">充值</el-tag>
              <el-tag v-else-if="row.transactionType === 2" type="warning">消费</el-tag>
              <el-tag v-else-if="row.transactionType === 3" type="info">退款</el-tag>
              <el-tag v-else type="danger">其他</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="交易金额" width="120" align="right" >
            <template #default="{ row }">
              <span :style="{ color: row.transactionType === 2 ? '#f56c6c' : '#67c23a', fontWeight: 'bold' }">
                {{ row.transactionType === 2 ? '-' : '+' }}¥{{ row.amount }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="balanceBefore" label="交易前余额" width="120" align="right" >
            <template #default="{ row }">
              ¥{{ row.balanceBefore }}
            </template>
          </el-table-column>
          <el-table-column prop="balanceAfter" label="交易后余额" width="120" align="right" >
            <template #default="{ row }">
              ¥{{ row.balanceAfter }}
            </template>
          </el-table-column>
          <el-table-column prop="paymentMethod" label="支付方式" width="120" align="center" >
            <template #default="{ row }">
              <el-tag v-if="row.paymentMethod === 'CARD'" type="primary">会员卡</el-tag>
              <el-tag v-else-if="row.paymentMethod === 'WECHAT'" type="success">微信</el-tag>
              <el-tag v-else type="info">{{ row.paymentMethod || '-' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
          <el-table-column prop="createdAt" label="交易时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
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

      <!-- 交易详情对话框 -->
      <el-dialog v-model="detailVisible" title="交易详情" width="600px">
        <el-descriptions :column="2" border v-if="currentRow">
          <el-descriptions-item label="交易流水号" :span="2">{{ currentRow.transactionNo }}</el-descriptions-item>
          <el-descriptions-item label="店铺名称">{{ currentRow.shopName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="店铺位置">{{ currentRow.shopAddress || currentRow.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="会员卡号">{{ currentRow.cardNumber || '-' }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ currentRow.userName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="交易类型">
            <el-tag v-if="currentRow.transactionType === 1" type="success">充值</el-tag>
            <el-tag v-else-if="currentRow.transactionType === 2" type="warning">消费</el-tag>
            <el-tag v-else-if="currentRow.transactionType === 3" type="info">退款</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">
            <el-tag v-if="currentRow.paymentMethod === 'CARD'" type="primary">会员卡</el-tag>
            <el-tag v-else-if="currentRow.paymentMethod === 'WECHAT'" type="success">微信</el-tag>
            <el-tag v-else>{{ currentRow.paymentMethod }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="交易金额">
            <span :style="{ color: currentRow.transactionType === 2 ? '#f56c6c' : '#67c23a', fontWeight: 'bold', fontSize: '16px' }">
              {{ currentRow.transactionType === 2 ? '-' : '+' }}¥{{ currentRow.amount }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="交易前余额">
            <span style="font-weight: bold;">¥{{ currentRow.balanceBefore }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="交易后余额">
            <span style="font-weight: bold;">¥{{ currentRow.balanceAfter }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="交易时间">{{ formatDateTime(currentRow.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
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
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, View, Money, ShoppingCart, CreditCard, Wallet } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const queryForm = reactive({
  shopId: null,
  cardNo: '',
  userId: '',
  transactionType: null,
  paymentMethod: ''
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
  todayConsumeAmount: 0,
  todayCount: 0,
  cardPayAmount: 0,
  wechatPayAmount: 0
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
  router.push(`/finance/offline-cashier/detail/${row.id}`)
}

// 查询交易记录
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.current,
      size: pagination.size,
      shopId: queryForm.shopId || undefined,
      userId: queryForm.userId || undefined,
      cardNo: queryForm.cardNo || undefined,
      transactionType: queryForm.transactionType || undefined,
      paymentMethod: queryForm.paymentMethod || undefined,
      // 只查询收银台交易（备注包含"店内收银"或"收银"）
      remarkKeyword: '收银'
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }

    const res = await request({
      url: '/api/member-card/admin/transactions',
      method: 'get',
      params
    })
    
    console.log('交易记录响应:', res) // 调试日志
    
    // request工具已自动解包，直接使用res
    // 处理MyBatis Plus的Page对象结构：{records: [], total: 52, current: 1, ...}
    if (res && res.records) {
      tableData.value = res.records
      pagination.total = res.total || 0
      console.log('表格数据:', tableData.value.length, '条，总计:', pagination.total, '条')
    } else if (res && res.data && res.data.records) {
      // 兼容包裹格式 {code: 200, data: {records: [], total: 52}}
      tableData.value = res.data.records
      pagination.total = res.data.total || 0
      console.log('表格数据:', tableData.value.length, '条，总计:', pagination.total, '条')
    } else {
      console.warn('未知的响应格式:', res)
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error(error.message || '查询失败')
  } finally {
    loading.value = false
  }
}

// 重置
const handleReset = () => {
  Object.assign(queryForm, {
    shopId: null,
    cardNo: '',
    userId: '',
    transactionType: null,
    paymentMethod: ''
  })
  dateRange.value = []
  pagination.current = 1
  handleQuery()
}

// 加载统计数据（只统计收银台交易）
const loadStatistics = async () => {
  try {
    // 今日收银台消费统计
    const consumeRes = await request({
      url: '/api/member-card/admin/transactions/statistics',
      method: 'get',
      params: {
        transactionType: 2, // 2-消费
        remarkKeyword: '收银' // 只统计收银台交易
      }
    })
    
    console.log('收银台消费统计响应:', consumeRes)
    statistics.todayConsumeAmount = consumeRes.todayAmount || 0
    statistics.todayCount = consumeRes.todayCount || 0
    
    // 会员卡支付统计（收银台 + 会员卡支付方式）
    const cardRes = await request({
      url: '/api/member-card/admin/transactions/statistics',
      method: 'get',
      params: {
        transactionType: 2,
        paymentMethod: 'CARD',
        remarkKeyword: '收银'
      }
    })
    statistics.cardPayAmount = cardRes.totalAmount || 0
    
    // 微信支付统计（收银台 + 微信支付方式）
    const wechatRes = await request({
      url: '/api/member-card/admin/transactions/statistics',
      method: 'get',
      params: {
        transactionType: 2,
        paymentMethod: 'WECHAT',
        remarkKeyword: '收银'
      }
    })
    statistics.wechatPayAmount = wechatRes.totalAmount || 0
    
    console.log('统计数据加载完成:', statistics)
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
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    
    const res = await request({
      url: '/api/member-card/admin/transactions/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
    
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `线下收银流水_${new Date().getTime()}.xlsx`)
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
    const records = res.records || res.data?.records || []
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

watch(() => queryForm.transactionType, () => {
  pagination.current = 1
  handleQuery()
})

watch(() => queryForm.paymentMethod, () => {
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
  // 默认不设置日期范围，查询所有收银记录
  // 如果需要默认查询今日，可取消下面的注释
  /*
  const today = new Date()
  const todayStart = new Date(today.getFullYear(), today.getMonth(), today.getDate(), 0, 0, 0)
  const todayEnd = new Date(today.getFullYear(), today.getMonth(), today.getDate(), 23, 59, 59)
  
  const formatDate = (date) => {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  
  dateRange.value = [formatDate(todayStart), formatDate(todayEnd)]
  */
  
  handleQuery()
  loadStatistics()
})
</script>

<style scoped>
/* 统计卡片行 */
.stats-row {
  margin-bottom: 20px;
}

/* 统计卡片 */
.stat-card {
  border-radius: 12px;
  transition: all 0.3s;
  border: none;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon .el-icon {
  font-size: 32px;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #2c3e50;
}

.query-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
