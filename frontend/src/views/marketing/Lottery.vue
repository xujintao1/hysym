<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2 class="page-title">抽奖管理</h2>
      <p class="header-desc">管理多个抽奖活动，选择一个活动显示在小程序</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="admin-metrics-row">
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-purple">
              <el-icon><TrophyBase /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">总抽奖次数</div>
              <div class="admin-metric-value">{{ stats.totalDraws }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-pink">
              <el-icon><Present /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">中奖次数</div>
              <div class="admin-metric-value">{{ stats.totalWins }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-blue">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">消耗积分</div>
              <div class="admin-metric-value">{{ stats.totalPointsConsumed }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="admin-metric-card" shadow="hover">
          <div class="admin-metric-content">
            <div class="admin-metric-icon gradient-green">
              <el-icon><User /></el-icon>
            </div>
            <div class="admin-metric-info">
              <div class="admin-metric-label">今日抽奖</div>
              <div class="admin-metric-value">{{ stats.todayDraws }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab切换 -->
    <el-tabs v-model="activeTab" class="admin-tabs" @tab-change="handleTabChange">
      <!-- 抽奖活动列表 -->
      <el-tab-pane label="抽奖活动列表" name="activities">
        <el-card class="admin-table-card" shadow="hover">
          <!-- 工具栏 -->
          <div class="toolbar">
            <div class="search-area"></div>
            <div class="action-area">
              <el-button type="primary" @click="createActivity">
                <el-icon><Plus /></el-icon>
                创建活动
              </el-button>
            </div>
          </div>
          <el-table :data="activities" stripe border v-loading="activitiesLoading">
            <el-table-column prop="id" label="ID" width="80" align="center" />
            <el-table-column prop="name" label="活动名称" min-width="150" />
            <el-table-column prop="costPoints" label="消耗积分" width="100" align="center">
              <template #default="{ row }">
                <span :class="{ 'free-text': row.costPoints === 0 }">
                  {{ row.costPoints === 0 ? '免费' : row.costPoints + '积分' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="totalLimit" label="次数限制" width="100" align="center">
              <template #default="{ row }">
                {{ row.totalLimit > 0 ? row.totalLimit + '次/人' : '不限' }}
              </template>
            </el-table-column>
            <el-table-column prop="prizeCount" label="奖品数" width="100" align="center">
              <template #default="{ row }">
                <el-button link type="primary" @click="managePrizes(row)">
                  {{ row.prizeCount || 0 }}个
                </el-button>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">
                  {{ row.status === 1 ? '✓ 当前活动' : '未启用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.createdAt) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" align="center" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status !== 1" type="success" link size="small" @click="enableActivity(row)">
                  设为当前
                </el-button>
                <el-button v-else type="warning" link size="small" @click="disableActivity(row)">
                  取消当前
                </el-button>
                <el-button type="primary" link size="small" @click="editActivity(row)">编辑</el-button>
                <el-button type="info" link size="small" @click="managePrizes(row)">奖品</el-button>
                <el-button type="danger" link size="small" @click="deleteActivity(row)" :disabled="row.status === 1">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 抽奖记录 -->
      <el-tab-pane label="抽奖记录" name="records">
        <el-card class="admin-table-card" shadow="hover">
          <!-- 搜索区域 -->
          <div class="search-section">
            <el-row :gutter="16">
              <el-col :span="5">
                <el-select v-model="activityFilter" placeholder="选择活动" clearable @change="loadRecords" style="width: 100%;">
                  <el-option label="全部活动" value="" />
                  <el-option v-for="act in activities" :key="act.id" :label="act.name" :value="act.id" />
                </el-select>
              </el-col>
              <el-col :span="8">
                <el-date-picker v-model="dateRange" type="daterange" range-separator="至"
                                start-placeholder="开始日期" end-placeholder="结束日期" 
                                value-format="YYYY-MM-DD" @change="loadRecords" style="width: 100%;" />
              </el-col>
              <el-col :span="4">
                <el-select v-model="prizeTypeFilter" placeholder="奖品类型" clearable @change="loadRecords" style="width: 100%;">
                  <el-option label="全部类型" value="" />
                  <el-option label="积分" value="POINTS" />
                  <el-option label="优惠券" value="COUPON" />
                  <el-option label="实物" value="GIFT" />
                  <el-option label="谢谢参与" value="THANKS" />
                </el-select>
              </el-col>
              <el-col :span="7">
                <el-button type="primary" @click="loadRecords" :icon="Search">搜索</el-button>
                <el-button @click="resetFilters" :icon="Refresh">重置</el-button>
                <el-button type="success" @click="exportRecords" :icon="Download">导出</el-button>
              </el-col>
            </el-row>
          </div>

          <el-table :data="records" stripe border v-loading="recordsLoading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="lotteryName" label="活动" width="120" />
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column prop="prizeName" label="奖品" min-width="120">
              <template #default="{ row }">
                {{ row.prizeName || '谢谢参与' }}
              </template>
            </el-table-column>
            <el-table-column prop="prizeType" label="类型" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="prizeTypeMap[row.prizeType]?.color || 'info'" size="small">
                  {{ prizeTypeMap[row.prizeType]?.label || '未中奖' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="costPoints" label="消耗积分" width="100" align="center" />
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.prizeType === 'GIFT'" :type="row.status === 0 ? 'warning' : 'success'" size="small">
                  {{ row.status === 0 ? '待核销' : '已核销' }}
                </el-tag>
                <el-tag v-else :type="['warning', 'success', 'info'][row.status]" size="small">
                  {{ ['待领取', '已发放', '已过期'][row.status] }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="抽奖时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>

          <el-pagination :current-page="recordsPage" :page-size="recordsSize"
                         :total="recordsTotal" layout="total, prev, pager, next"
                         @update:current-page="recordsPage = $event"
                         @update:page-size="recordsSize = $event"
                         @current-change="loadRecords" style="margin-top: 20px; justify-content: flex-end;" />
        </el-card>
      </el-tab-pane>
    </el-tabs>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { TrophyBase, Present, Coin, User, Plus, Download, Search, Refresh } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

// 数据
const activeTab = ref(route.query.tab || 'activities')
const activities = ref([])
const activitiesLoading = ref(false)
const records = ref([])
const stats = reactive({
  totalDraws: 0,
  totalWins: 0,
  totalPointsConsumed: 0,
  todayDraws: 0
})

// 奖品类型映射
const prizeTypeMap = {
  POINTS: { label: '积分', color: 'warning' },
  COUPON: { label: '优惠券', color: 'success' },
  GIFT: { label: '实物', color: 'primary' },
  THANKS: { label: '谢谢参与', color: 'info' }
}

// 记录相关
const recordsLoading = ref(false)
const recordsPage = ref(1)
const recordsSize = ref(20)
const recordsTotal = ref(0)
const dateRange = ref([])
const prizeTypeFilter = ref('')
const activityFilter = ref('')


// Tab切换处理
function handleTabChange(tabName) {
  if (tabName === 'records' && records.value.length === 0) {
    loadRecords()
  }
}

// 加载数据
onMounted(() => {
  loadActivities()
  loadStats()
})

// 加载活动列表
async function loadActivities() {
  activitiesLoading.value = true
  try {
    const res = await request.get('/api/lottery/admin/activities')
    activities.value = res || []
  } catch (e) {
    console.error('加载活动列表失败:', e)
    // 兼容旧API，尝试加载单个活动
    try {
      const config = await request.get('/api/lottery/admin/config')
      if (config) {
        activities.value = [config]
      }
    } catch (e2) {
      console.error('加载配置失败:', e2)
    }
  } finally {
    activitiesLoading.value = false
  }
}

async function loadStats() {
  try {
    const res = await request.get('/api/lottery/admin/stats')
    Object.assign(stats, res)
  } catch (e) {
    console.error('加载统计失败:', e)
  }
}

async function loadRecords() {
  recordsLoading.value = true
  try {
    const params = {
      page: recordsPage.value,
      size: recordsSize.value
    }
    if (activityFilter.value) {
      params.lotteryId = activityFilter.value
    }
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    if (prizeTypeFilter.value) {
      params.prizeType = prizeTypeFilter.value
    }
    const res = await request.get('/api/lottery/admin/records', { params })
    records.value = res.list || res || []
    recordsTotal.value = res.total || records.value.length
  } catch (e) {
    console.error('加载记录失败:', e)
  } finally {
    recordsLoading.value = false
  }
}

// 重置筛选条件
function resetFilters() {
  activityFilter.value = ''
  dateRange.value = []
  prizeTypeFilter.value = ''
  recordsPage.value = 1
  loadRecords()
}

// 创建活动
function createActivity() {
  router.push('/marketing/lottery/config')
}

// 编辑活动
function editActivity(row) {
  router.push(`/marketing/lottery/config?id=${row.id}`)
}

// 启用活动
async function enableActivity(row) {
  try {
    await ElMessageBox.confirm(
      `确定启用"${row.name}"吗？启用后将成为小程序显示的当前活动，其他活动将自动停用。`,
      '启用活动',
      { type: 'warning' }
    )
    await request.put(`/api/lottery/admin/activities/${row.id}/enable`)
    ElMessage.success('活动已启用')
    loadActivities()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('启用失败: ' + (e.message || e))
    }
  }
}

// 停用活动
async function disableActivity(row) {
  try {
    await ElMessageBox.confirm(
      `确定停用"${row.name}"吗？停用后小程序将没有可用的抽奖活动。`,
      '停用活动',
      { type: 'warning' }
    )
    await request.put(`/api/lottery/admin/activities/${row.id}/disable`)
    ElMessage.success('活动已停用')
    loadActivities()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('停用失败: ' + (e.message || e))
    }
  }
}

// 删除活动
async function deleteActivity(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除"${row.name}"吗？删除后该活动的所有奖品配置也将被删除，此操作不可恢复。`,
      '删除活动',
      { type: 'error' }
    )
    await request.delete(`/api/lottery/admin/activities/${row.id}`)
    ElMessage.success('删除成功')
    loadActivities()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败: ' + (e.message || e))
    }
  }
}

// 管理奖品
function managePrizes(row) {
  router.push(`/marketing/lottery/prizes?activityId=${row.id}&name=${encodeURIComponent(row.name)}`)
}

async function exportRecords() {
  if (records.value.length === 0) {
    ElMessage.warning('没有可导出的数据')
    return
  }
  
  try {
    // 生成CSV内容
    const headers = ['ID', '活动', '用户ID', '奖品', '类型', '消耗积分', '状态', '抽奖时间']
    const rows = records.value.map(r => [
      r.id,
      r.lotteryName || '',
      r.userId,
      r.prizeName || '谢谢参与',
      r.prizeType || 'THANKS',
      r.costPoints || 0,
      r.status === 1 ? '已兑换' : '待兑换',
      formatDateTime(r.createdAt)
    ])
    
    // 添加BOM以支持中文
    let csvContent = '\uFEFF' + headers.join(',') + '\n'
    rows.forEach(row => {
      csvContent += row.map(cell => `"${cell}"`).join(',') + '\n'
    })
    
    // 创建下载链接
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `抽奖记录_${new Date().toISOString().split('T')[0]}.csv`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败: ' + e.message)
  }
}

// 格式化时间
function formatDateTime(dateTime) {
  if (!dateTime) return '-'
  return dateTime.replace('T', ' ').substring(0, 19)
}

</script>

<style scoped>
/* 活动名称样式 */
.activity-name {
  display: flex;
  align-items: center;
  gap: 8px;
}

.current-tag {
  flex-shrink: 0;
}

.free-text {
  color: #67c23a;
  font-weight: 500;
}
</style>
