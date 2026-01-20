<template>
  <div class="cart-analysis-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">购物车分析</h2>
      <p class="page-description">分析用户购物车行为和转化数据</p>
    </div>

    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="当前购物车总数" :value="statistics.totalCarts" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="今日新增" :value="statistics.todayAdd" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="平均商品数" :value="statistics.avgItems" :precision="1" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="购物车转化率" :value="statistics.conversionRate" suffix="%" :precision="1" />
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <template #header>
        <span>购物车商品统计</span>
      </template>
      <div ref="chartRef" style="height: 400px;"></div>
    </el-card>

    <el-card style="margin-top: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>购物车详情</span>
          <div>
            <el-button type="warning" :icon="Delete" @click="handleClearExpired">
              清理过期数据
            </el-button>
            <el-button type="primary" :icon="Download" @click="handleExport">
              导出数据
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" >
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="productId" label="商品ID" width="100" />
        <el-table-column prop="productName" label="商品名称" min-width="200" />
        <el-table-column prop="quantity" label="数量" width="80" align="center" />
        <el-table-column prop="price" label="单价" width="100" align="right" >
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="加入时间" width="180" />
        <el-table-column label="操作" width="100" align="center" >
          <template #default="scope">
            <el-button size="small" type="danger" link :icon="Delete" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadCartList"
        class="pagination"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Download } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const statistics = reactive({
  totalCarts: 0,
  todayAdd: 0,
  avgItems: 0,
  conversionRate: 0
})

const tableData = ref([])
const loading = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })
const chartRef = ref(null)
let chartInstance = null

const loadStatistics = async () => {
  try {
    const res = await request({ url: '/api/admin/cart/statistics', method: 'get' })
    // request拦截器已返回data，直接使用
    if (res) {
      Object.assign(statistics, res)
      renderChart(res.topProducts || [])
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadCartList = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/api/admin/cart/list',
      method: 'get',
      params: { current: pagination.current, size: pagination.size }
    })
    // request拦截器已返回data，直接使用
    if (res && res.records) {
      tableData.value = res.records
      pagination.total = res.total
    }
  } catch (error) {
    console.error('加载购物车列表失败:', error)
  } finally {
    loading.value = false
  }
}

const renderChart = (topProducts) => {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }
  
  const option = {
    title: { text: '购物车热门商品TOP10' },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'category', data: topProducts.map(p => p.name) },
    yAxis: { type: 'value', name: '加入次数' },
    series: [{
      name: '加入次数',
      type: 'bar',
      data: topProducts.map(p => p.count),
      itemStyle: { color: '#409eff' }
    }]
  }
  
  chartInstance.setOption(option)
}

// 清理过期数据
const handleClearExpired = async () => {
  try {
    await ElMessageBox.confirm(
      '确认清理30天以上未下单的购物车数据吗？此操作不可恢复',
      '清理过期数据',
      {
        type: 'warning',
        confirmButtonText: '确认清理',
        cancelButtonText: '取消'
      }
    )
    
    const res = await request({
      url: '/api/admin/cart/clear-expired',
      method: 'post',
      data: { days: 30 }
    })
    
    // request拦截器已返回data，直接使用
    if (res) {
      ElMessage.success(`清理成功，共清理 ${res.clearedCount || 0} 条数据`)
      loadStatistics()
      loadCartList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清理失败:', error)
      ElMessage.error('清理失败')
    }
  }
}

// 导出数据
const handleExport = async () => {
  try {
    ElMessage.info('正在导出数据，请稍候...')
    
    const res = await request({
      url: '/api/admin/cart/export',
      method: 'get',
      responseType: 'blob'
    })
    
    // 创建下载链接
    const blob = new Blob([res], { type: 'application/vnd.ms-excel' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `购物车数据_${new Date().toLocaleDateString()}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 删除单个购物车项
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认删除用户 ${row.userId} 的购物车商品吗？`,
      '删除确认',
      {
        type: 'warning',
        confirmButtonText: '确认删除',
        cancelButtonText: '取消'
      }
    )
    
    const res = await request({
      url: `/api/admin/cart/${row.id}`,
      method: 'delete'
    })
    
    // request拦截器已返回data，删除成功即可
    ElMessage.success('删除成功')
    loadStatistics()
    loadCartList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadStatistics()
  loadCartList()
  window.addEventListener('resize', () => chartInstance?.resize())
})
</script>

<style scoped>
.cart-analysis-page {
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

.cart-analysis-container {
  padding: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
