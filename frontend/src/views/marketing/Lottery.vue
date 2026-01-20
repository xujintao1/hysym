<template>
  <div class="lottery-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>抽奖管理</h2>
      <p class="desc">管理抽奖活动和奖品配置</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><TrophyBase /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalDraws }}</div>
              <div class="stat-label">总抽奖次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><Present /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalWins }}</div>
              <div class="stat-label">中奖次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalPointsConsumed }}</div>
              <div class="stat-label">消耗积分</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayDraws }}</div>
              <div class="stat-label">今日抽奖</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Tab切换 -->
    <el-tabs v-model="activeTab" class="main-tabs" @tab-change="handleTabChange">
      <!-- 活动配置 -->
      <el-tab-pane label="活动配置" name="config">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>当前抽奖活动</span>
              <el-button type="primary" size="small" @click="editConfig">
                <el-icon><Edit /></el-icon>
                编辑配置
              </el-button>
            </div>
          </template>
          <el-descriptions :column="2" border v-if="config">
            <el-descriptions-item label="活动名称">{{ config.name }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="config.status === 1 ? 'success' : 'danger'">
                {{ config.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="消耗积分">{{ config.costPoints }} 积分/次</el-descriptions-item>
            <el-descriptions-item label="每日限制">{{ config.dailyLimit }} 次/人</el-descriptions-item>
            <el-descriptions-item label="活动描述" :span="2">{{ config.description || '-' }}</el-descriptions-item>
            <el-descriptions-item label="活动规则" :span="2">
              <pre style="margin: 0; white-space: pre-wrap;">{{ config.rules || '-' }}</pre>
            </el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="暂无抽奖活动" />
        </el-card>
      </el-tab-pane>

      <!-- 奖品管理 -->
      <el-tab-pane label="奖品管理" name="prizes">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>奖品列表（共{{ prizes.length }}个）</span>
              <el-button type="primary" size="small" @click="addPrize">
                <el-icon><Plus /></el-icon>
                添加奖品
              </el-button>
            </div>
          </template>
          <el-table :data="prizes" stripe>
            <el-table-column prop="sortOrder" label="顺序" width="80" align="center" />
            <el-table-column prop="name" label="奖品名称" min-width="120" />
            <el-table-column prop="type" label="类型" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="prizeTypeMap[row.type]?.color || 'info'">
                  {{ prizeTypeMap[row.type]?.label || row.type }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="value" label="价值" width="100" align="center">
              <template #default="{ row }">
                {{ row.type === 'THANKS' ? '-' : row.value }}
              </template>
            </el-table-column>
            <el-table-column prop="probability" label="概率" width="100" align="center">
              <template #default="{ row }">
                {{ row.probability }}%
              </template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="100" align="center">
              <template #default="{ row }">
                {{ row.stock === null ? '不限' : `${row.usedCount}/${row.stock}` }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-switch v-model="row.status" :active-value="1" :inactive-value="0" 
                           @change="togglePrizeStatus(row)" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" align="center" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="editPrize(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="deletePrize(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 抽奖记录 -->
      <el-tab-pane label="抽奖记录" name="records">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>抽奖记录</span>
              <el-button type="success" size="small" @click="exportRecords">
                <el-icon><Download /></el-icon>
                导出数据
              </el-button>
            </div>
          </template>
          
          <!-- 筛选条件 -->
          <div class="filter-bar">
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至"
                            start-placeholder="开始日期" end-placeholder="结束日期" 
                            value-format="YYYY-MM-DD" @change="loadRecords" />
            <el-select v-model="prizeTypeFilter" placeholder="奖品类型" clearable @change="loadRecords" style="width: 120px; margin-left: 10px;">
              <el-option label="全部" value="" />
              <el-option label="积分" value="POINTS" />
              <el-option label="优惠券" value="COUPON" />
              <el-option label="实物" value="GIFT" />
              <el-option label="谢谢参与" value="THANKS" />
            </el-select>
          </div>

          <el-table :data="records" stripe v-loading="recordsLoading">
            <el-table-column prop="id" label="ID" width="80" />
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
            <el-table-column prop="verifyCode" label="核销码" width="120" align="center">
              <template #default="{ row }">
                <span v-if="row.prizeType === 'GIFT' && row.verifyCode">{{ row.verifyCode }}</span>
                <span v-else>-</span>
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
            <el-table-column prop="verifyTime" label="核销时间" width="160">
              <template #default="{ row }">
                <span v-if="row.prizeType === 'GIFT' && row.verifyTime">{{ formatDateTime(row.verifyTime) }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination v-model:current-page="recordsPage" v-model:page-size="recordsSize"
                         :total="recordsTotal" layout="total, prev, pager, next"
                         @current-change="loadRecords" style="margin-top: 20px; justify-content: flex-end;" />
        </el-card>
      </el-tab-pane>
    </el-tabs>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { TrophyBase, Present, Coin, User, Edit, Plus, Download } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

// 数据
const activeTab = ref(route.query.tab || 'config')
const config = ref(null)
const prizes = ref([])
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


// Tab切换处理
function handleTabChange(tabName) {
  if (tabName === 'records' && records.value.length === 0) {
    loadRecords()
  }
}

// 加载数据
onMounted(() => {
  loadConfig()
  loadPrizes()
  loadStats()
})

async function loadConfig() {
  try {
    const res = await request.get('/api/lottery/admin/config')
    config.value = res
  } catch (e) {
    console.error('加载配置失败:', e)
  }
}

async function loadPrizes() {
  try {
    const res = await request.get('/api/lottery/admin/prizes')
    prizes.value = res || []
  } catch (e) {
    console.error('加载奖品失败:', e)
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

function editConfig() {
  // 跳转到活动配置详情页
  router.push('/marketing/lottery/config')
}

function addPrize() {
  // 跳转到添加奖品页面
  router.push('/marketing/lottery/prize/add')
}

function editPrize(row) {
  // 跳转到编辑奖品页面
  router.push(`/marketing/lottery/prize/${row.id}`)
}

async function deletePrize(row) {
  try {
    await ElMessageBox.confirm('确定删除该奖品吗？', '提示', { type: 'warning' })
    await request.delete(`/api/lottery/admin/prizes/${row.id}`)
    ElMessage.success('删除成功')
    loadPrizes()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

async function togglePrizeStatus(row) {
  try {
    await request.put(`/api/lottery/admin/prizes/${row.id}`, { status: row.status })
    ElMessage.success('状态更新成功')
  } catch (e) {
    ElMessage.error('状态更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

function exportRecords() {
  ElMessage.info('导出功能开发中')
}

// 格式化时间
function formatDateTime(dateTime) {
  if (!dateTime) return '-'
  // 处理ISO格式时间 2026-01-09T16:34:38
  return dateTime.replace('T', ' ').substring(0, 19)
}

</script>

<style scoped>
.lottery-management {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 20px;
}

.page-header .desc {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.stat-icon .el-icon {
  font-size: 28px;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.main-tabs {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-bar {
  margin-bottom: 20px;
}
</style>
