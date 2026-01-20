<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>财务对账报表</h2>
      <p class="header-desc">查看日报、月报和年报，分析收入情况</p>
    </div>

    <!-- 顶部Tab切换 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- 日报 -->
      <el-tab-pane label="日报" name="daily">
        <el-card class="report-card">
          <template #header>
            <div class="card-header-wrapper">
              <span>每日收入汇总</span>
              <el-date-picker
                v-model="selectedDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                @change="loadDailyReport"
                style="width: 200px"
              />
            </div>
          </template>

          <!-- 日报统计卡片 -->
          <el-row :gutter="20" class="metrics-row">
            <el-col :span="6">
              <el-card class="metric-card" shadow="hover">
                <div class="metric-content">
                  <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                    <el-icon><Money /></el-icon>
                  </div>
                  <div class="metric-info">
                    <div class="metric-label">当日总收入</div>
                    <div class="metric-value">¥{{ dailyReport.totalIncome || 0 }}</div>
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
                    <div class="metric-label">线上订单收入</div>
                    <div class="metric-value">¥{{ dailyReport.onlineIncome || 0 }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="metric-card" shadow="hover">
                <div class="metric-content">
                  <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
                    <el-icon><ShoppingCart /></el-icon>
                  </div>
                  <div class="metric-info">
                    <div class="metric-label">线下收银收入</div>
                    <div class="metric-value">¥{{ dailyReport.offlineIncome || 0 }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="metric-card" shadow="hover">
                <div class="metric-content">
                  <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
                    <el-icon><Document /></el-icon>
                  </div>
                  <div class="metric-info">
                    <div class="metric-label">交易笔数</div>
                    <div class="metric-value">{{ dailyReport.transactionCount || 0 }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 支付方式分析 -->
          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <span>支付方式分布</span>
                </template>
                <div class="payment-distribution">
                  <div class="payment-item">
                    <span class="payment-label">微信支付</span>
                    <el-progress :percentage="dailyReport.wechatPercent || 0" color="#67c23a" />
                    <span class="payment-amount">¥{{ dailyReport.wechatAmount || 0 }}</span>
                  </div>
                  <div class="payment-item">
                    <span class="payment-label">会员卡支付</span>
                    <el-progress :percentage="dailyReport.cardPercent || 0" color="#409eff" />
                    <span class="payment-amount">¥{{ dailyReport.cardAmount || 0 }}</span>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card shadow="hover">
                <template #header>
                  <span>业务类型分析</span>
                </template>
                <div class="business-analysis">
                  <el-descriptions :column="2" >
                    <el-descriptions-item label="商品销售">
                      <span class="amount-text">¥{{ dailyReport.productSales || 0 }}</span>
                    </el-descriptions-item>
                    <el-descriptions-item label="会员卡充值">
                      <span class="amount-text">¥{{ dailyReport.cardRecharge || 0 }}</span>
                    </el-descriptions-item>
                    <el-descriptions-item label="退款金额">
                      <span class="amount-text text-danger">-¥{{ dailyReport.refundAmount || 0 }}</span>
                    </el-descriptions-item>
                    <el-descriptions-item label="优惠券抵扣">
                      <span class="amount-text text-warning">-¥{{ dailyReport.couponDiscount || 0 }}</span>
                    </el-descriptions-item>
                  </el-descriptions>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 导出按钮 -->
          <div class="export-actions">
            <el-button type="primary" @click="exportDailyReport">
              <el-icon><Download /></el-icon>
              导出日报
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 月报 -->
      <el-tab-pane label="月报" name="monthly">
        <el-card class="report-card">
          <template #header>
            <div class="card-header-wrapper">
              <span>月度收入汇总</span>
              <el-date-picker
                v-model="selectedMonth"
                type="month"
                placeholder="选择月份"
                value-format="YYYY-MM"
                @change="loadMonthlyReport"
                style="width: 200px"
              />
            </div>
          </template>

          <!-- 月报统计卡片 -->
          <el-row :gutter="20" class="metrics-row">
            <el-col :span="6">
              <el-card class="metric-card" shadow="hover">
                <div class="metric-content">
                  <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                    <el-icon><Money /></el-icon>
                  </div>
                  <div class="metric-info">
                    <div class="metric-label">当月总收入</div>
                    <div class="metric-value">¥{{ monthlyReport.totalIncome || 0 }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="metric-card" shadow="hover">
                <div class="metric-content">
                  <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
                    <el-icon><TrendCharts /></el-icon>
                  </div>
                  <div class="metric-info">
                    <div class="metric-label">日均收入</div>
                    <div class="metric-value">¥{{ monthlyReport.avgDailyIncome || 0 }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="metric-card" shadow="hover">
                <div class="metric-content">
                  <div class="metric-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
                    <el-icon><DataAnalysis /></el-icon>
                  </div>
                  <div class="metric-info">
                    <div class="metric-label">交易笔数</div>
                    <div class="metric-value">{{ monthlyReport.transactionCount || 0 }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="metric-card" shadow="hover">
                <div class="metric-content">
                  <div class="metric-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
                    <el-icon><User /></el-icon>
                  </div>
                  <div class="metric-info">
                    <div class="metric-label">活跃用户数</div>
                    <div class="metric-value">{{ monthlyReport.activeUsers || 0 }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 趋势图表 -->
          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="24">
              <el-card shadow="hover">
                <template #header>
                  <span>每日收入趋势</span>
                </template>
                <div class="chart-container">
                  <div id="incomeChart" style="width: 100%; height: 350px;"></div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 导出按钮 -->
          <div class="export-actions">
            <el-button type="primary" @click="exportMonthlyReport">
              <el-icon><Download /></el-icon>
              导出月报
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 对账管理 -->
      <el-tab-pane label="对账管理" name="reconciliation">
        <el-card class="report-card">
          <template #header>
            <span>财务对账</span>
          </template>

          <el-form :inline="true" :model="reconciliationForm" label-width="100px">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="对账日期">
                  <el-date-picker
                    v-model="reconciliationForm.date"
                    type="date"
                    placeholder="选择对账日期"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="对账类型">
                  <el-select v-model="reconciliationForm.type" placeholder="请选择" style="width: 100%">
                    <el-option label="全部" value="all" />
                    <el-option label="线上订单" value="online" />
                    <el-option label="线下收银" value="offline" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>

          <!-- 对账结果 -->
          <el-descriptions :column="2" border class="reconciliation-result">
            <el-descriptions-item label="系统记录金额">
              <span class="amount-large">¥{{ reconciliation.systemAmount || 0 }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="实际收款金额">
              <el-input-number 
                v-model="reconciliation.actualAmount" 
                :precision="2" 
                :step="0.01"
                :min="0"
                style="width: 200px"
              />
            </el-descriptions-item>
            <el-descriptions-item label="差异金额">
              <span :class="['amount-large', reconciliation.difference !== 0 ? 'text-danger' : 'text-success']">
                {{ reconciliation.difference > 0 ? '+' : '' }}¥{{ reconciliation.difference || 0 }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="对账状态">
              <el-tag v-if="reconciliation.difference === 0" type="success">账目一致</el-tag>
              <el-tag v-else type="danger">存在差异</el-tag>
            </el-descriptions-item>
          </el-descriptions>

          <div class="export-actions">
            <el-button type="primary" @click="handleReconciliation">
              <el-icon><Check /></el-icon>
              执行对账
            </el-button>
            <el-button type="success" @click="exportReconciliation">
              <el-icon><Download /></el-icon>
              导出对账
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Money, ShoppingBag, ShoppingCart, Document, TrendCharts, DataAnalysis, User, Download, Check } from '@element-plus/icons-vue'
import request from '@/utils/request'
import * as echarts from 'echarts'

const activeTab = ref('daily')
const selectedDate = ref(new Date().toISOString().split('T')[0])
const selectedMonth = ref(new Date().toISOString().slice(0, 7))

// 日报数据
const dailyReport = reactive({
  totalIncome: 0,
  onlineIncome: 0,
  offlineIncome: 0,
  transactionCount: 0,
  wechatAmount: 0,
  wechatPercent: 0,
  cardAmount: 0,
  cardPercent: 0,
  productSales: 0,
  cardRecharge: 0,
  refundAmount: 0,
  couponDiscount: 0
})

// 月报数据
const monthlyReport = reactive({
  totalIncome: 0,
  avgDailyIncome: 0,
  transactionCount: 0,
  activeUsers: 0,
  dailyData: []
})

// 对账数据
const reconciliationForm = reactive({
  date: new Date().toISOString().split('T')[0],
  type: 'all'
})

const reconciliation = reactive({
  systemAmount: 0,
  actualAmount: 0,
  difference: 0
})

// 监听实际金额变化
watch(() => reconciliation.actualAmount, (newVal) => {
  reconciliation.difference = (newVal - reconciliation.systemAmount).toFixed(2)
})

// Tab切换
const handleTabChange = (tab) => {
  if (tab === 'daily') {
    loadDailyReport()
  } else if (tab === 'monthly') {
    loadMonthlyReport()
  }
}

// 加载日报
const loadDailyReport = async () => {
  try {
    const res = await request({
      url: '/api/finance/daily-report',
      method: 'get',
      params: {
        date: selectedDate.value
      }
    })

    console.log('日报表响应:', res)
    
    // request工具已自动解包data字段，直接使用res
    if (res && typeof res === 'object') {
      Object.assign(dailyReport, res)
      ElMessage.success('日报表加载成功')
    }
  } catch (error) {
    console.error('加载日报失败:', error)
    ElMessage.error('加载日报表失败')
  }
}

// 加载月报
const loadMonthlyReport = async () => {
  try {
    const res = await request({
      url: '/api/finance/monthly-report',
      method: 'get',
      params: {
        month: selectedMonth.value
      }
    })

    console.log('月报表响应:', res)
    
    // request工具已自动解包data字段，直接使用res
    if (res && typeof res === 'object') {
      Object.assign(monthlyReport, res)
      renderIncomeChart(res.dailyData || [])
      ElMessage.success('月报表加载成功')
    }
  } catch (error) {
    console.error('加载月报失败:', error)
    ElMessage.error('加载月报表失败')
  }
}

// 渲染收入趋势
const renderIncomeChart = (data) => {
  const chartDom = document.getElementById('incomeChart')
  if (!chartDom) return
  
  const myChart = echarts.init(chartDom)
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: data.map(item => `${item.day}日`)
    },
    yAxis: {
      type: 'value',
      name: '收入（元）'
    },
    series: [{
      data: data.map(item => item.income),
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
          offset: 0,
          color: 'rgba(64, 158, 255, 0.5)'
        }, {
          offset: 1,
          color: 'rgba(64, 158, 255, 0.1)'
        }])
      },
      lineStyle: {
        color: '#409eff',
        width: 2
      },
      itemStyle: {
        color: '#409eff'
      }
    }]
  }
  myChart.setOption(option)
}

// 执行对账
const handleReconciliation = async () => {
  try {
    const res = await request({
      url: '/api/finance/reconciliation',
      method: 'get',
      params: {
        date: reconciliationForm.date,
        type: reconciliationForm.type
      }
    })

    console.log('对账响应:', res)
    
    // request工具已自动解包data字段，直接使用res
    if (res && typeof res === 'object') {
      reconciliation.systemAmount = res.systemAmount || 0
      reconciliation.actualAmount = res.systemAmount || 0
      reconciliation.difference = 0
      ElMessage.success('对账完成')
    }
  } catch (error) {
    console.error('对账失败:', error)
    ElMessage.error('对账失败')
  }
}

// 导出日报
const exportDailyReport = async () => {
  try {
    const params = { date: selectedDate.value }
    
    const res = await request({
      url: '/api/finance/daily-report/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `日报表_${selectedDate.value}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 导出月报
const exportMonthlyReport = async () => {
  try {
    const params = { month: selectedMonth.value }
    
    const res = await request({
      url: '/api/finance/monthly-report/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
    
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `月报表_${selectedMonth.value}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 导出对账
const exportReconciliation = async () => {
  try {
    const params = {
      date: reconciliationForm.date,
      type: reconciliationForm.type,
      actualAmount: reconciliation.actualAmount
    }
    
    const res = await request({
      url: '/api/finance/reconciliation/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
    
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `对账单_${reconciliationForm.date}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  loadDailyReport()
})
</script>

<style scoped>
.financial-report-container {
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

.report-card {
  min-height: 600px;
}

.card-header-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.payment-distribution,
.business-analysis {
  padding: 10px 0;
}

.payment-item {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.payment-label {
  width: 100px;
  font-weight: 500;
}

.payment-amount {
  width: 120px;
  text-align: right;
  font-weight: bold;
  color: #409eff;
}

.amount-text {
  font-weight: bold;
  color: #409eff;
  font-size: 16px;
}

.amount-text.text-danger {
  color: #f56c6c;
}

.amount-text.text-warning {
  color: #e6a23c;
}

.export-actions {
  margin-top: 30px;
  text-align: center;
}

.chart-container {
  padding: 20px 10px;
}

.reconciliation-result {
  margin-top: 20px;
}

.amount-large {
  font-size: 20px;
  font-weight: bold;
}

.text-success {
  color: #67c23a;
}

.text-danger {
  color: #f56c6c;
}
</style>
