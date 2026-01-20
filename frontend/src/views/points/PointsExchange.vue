<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>兑换记录管理</h2>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card purple">
          <div class="stat-icon"><el-icon :size="40"><List /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.total }}</div>
            <div class="stat-label">总兑换数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card orange">
          <div class="stat-icon"><el-icon :size="40"><Ticket /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.coupon }}</div>
            <div class="stat-label">优惠券兑换</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card blue">
          <div class="stat-icon"><el-icon :size="40"><Present /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.gift }}</div>
            <div class="stat-label">礼品兑换</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card green">
          <div class="stat-icon"><el-icon :size="40"><Coin /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalPoints }}</div>
            <div class="stat-label">消耗积分</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 搜索筛选 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="关键词">
          <el-input v-model="queryForm.keyword" placeholder="兑换单号/商品名/收货人" clearable @keyup.enter="loadRecords" style="width: 220px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="全部" :value="null" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="核销状态">
          <el-select v-model="queryForm.codeStatus" placeholder="全部" clearable style="width: 120px">
            <el-option label="全部" :value="null" />
            <el-option label="待核销" :value="0" />
            <el-option label="已核销" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadRecords">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="exchangeNo" label="兑换单号" width="180" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column label="商品图片" width="100">
          <template #default="{ row }">
            <el-image :src="row.productImage" style="width: 50px; height: 50px; border-radius: 6px" fit="cover" :preview-src-list="[row.productImage]" :z-index="3000" preview-teleported hide-on-click-modal />
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="pointsCost" label="消耗积分" width="100">
          <template #default="{ row }">
            <span class="points-cost">{{ row.pointsCost }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="60" />
        <el-table-column label="商品类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.couponId" type="success" size="small">优惠券</el-tag>
            <el-tag v-else-if="row.exchangeCode" type="warning" size="small">礼品</el-tag>
            <el-tag v-else type="info" size="small">实物商品</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="150">
          <template #default="{ row }">
            <span>{{ row.remark || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="核销状态" width="100">
          <template #default="{ row }">
            <template v-if="row.exchangeCode">
              <!-- 已取消或已退回的订单，兑换码作废 -->
              <el-tag v-if="row.status === 3 || row.status === 4" type="info" size="small">已作废</el-tag>
              <el-tag v-else-if="row.codeStatus === 1" type="success" size="small">已核销</el-tag>
              <el-tag v-else type="warning" size="small">待核销</el-tag>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="兑换时间" width="160" />
        <el-table-column prop="verifyTime" label="核销时间" width="160">
          <template #default="{ row }">
            <span>{{ row.verifyTime || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadRecords"
        @current-change="loadRecords"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipDialogVisible" title="发货" width="400px">
      <el-form :model="shipForm" label-width="80px">
        <el-form-item label="物流公司">
          <el-input v-model="shipForm.logisticsCompany" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="shipForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, List, Ticket, Coin, Present } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const loading = ref(false)
const records = ref([])
const shipDialogVisible = ref(false)
const currentRecord = ref(null)

const stats = reactive({ total: 0, coupon: 0, gift: 0, totalPoints: 0 })
const queryForm = reactive({ keyword: '', status: null, codeStatus: null })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const shipForm = reactive({ logisticsCompany: '', logisticsNo: '' })

onMounted(() => {
  loadRecords()
  loadStats()
})

const loadStats = async () => {
  try {
    // request返回的直接是res.data，即分页对象
    const data = await request({ url: '/api/points-mall/admin/exchanges', method: 'get', params: { page: 1, size: 9999 } })
    const list = data?.records || []
    stats.total = list.length
    // 有exchangeCode的是礼品，没有的是优惠券
    stats.gift = list.filter(r => r.exchangeCode).length
    stats.coupon = list.filter(r => !r.exchangeCode).length
    stats.totalPoints = list.reduce((sum, r) => sum + (r.pointsCost || 0), 0)
  } catch (e) { console.error(e) }
}

const loadRecords = async () => {
  loading.value = true
  try {
    // request返回的直接是res.data，即分页对象
    const data = await request({
      url: '/api/points-mall/admin/exchanges',
      method: 'get',
      params: { page: pagination.page, size: pagination.size, ...queryForm }
    })
    records.value = data?.records || []
    pagination.total = data?.total || 0
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  queryForm.keyword = ''
  queryForm.status = null
  queryForm.codeStatus = null
  loadRecords()
}

const goDetail = (id) => router.push(`/points/exchange/detail/${id}`)

const openShipDialog = (row) => {
  currentRecord.value = row
  shipForm.logisticsCompany = ''
  shipForm.logisticsNo = ''
  shipDialogVisible.value = true
}

const confirmShip = async () => {
  if (!shipForm.logisticsCompany || !shipForm.logisticsNo) {
    ElMessage.warning('请填写物流信息')
    return
  }
  try {
    // request成功时返回res.data，失败时抛出异常
    await request({
      url: `/api/points-mall/admin/exchanges/${currentRecord.value.id}/ship`,
      method: 'post',
      data: shipForm
    })
    ElMessage.success('发货成功')
    shipDialogVisible.value = false
    loadRecords()
    loadStats()
  } catch (e) {
    ElMessage.error('发货失败')
  }
}

const cancelExchange = (row) => {
  ElMessageBox.prompt('请输入取消原因', '取消兑换', { type: 'warning' })
    .then(async ({ value }) => {
      // request成功时返回res.data，失败时抛出异常
      await request({
        url: `/api/points-mall/admin/exchanges/${row.id}/cancel`,
        method: 'post',
        data: { reason: value || '管理员取消' }
      })
      ElMessage.success('已取消，积分已退还用户')
      loadRecords()
      loadStats()
    })
    .catch(() => {})
}

const getStatusText = (status) => {
  const map = { 0: '已完成', 1: '已完成', 2: '已完成', 3: '已取消', 4: '已退回' }
  return map[status] || '已完成'
}

const getStatusType = (status) => {
  const map = { 0: 'success', 1: 'success', 2: 'success', 3: 'info', 4: 'warning' }
  return map[status] || 'success'
}

const viewDetail = (row) => {
  router.push(`/points/exchange/detail/${row.id}`)
}
</script>

<style scoped>
.admin-page-container { padding: 20px; background: #f5f7fa; min-height: calc(100vh - 120px); }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; padding: 20px; background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.header-left h2 { margin: 0; font-size: 24px; color: #2c3e50; font-weight: 600; }
.stats-row { margin-bottom: 20px; }
.stat-card { display: flex; align-items: center; padding: 24px; background: white; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.stat-card .stat-icon { width: 80px; height: 80px; border-radius: 12px; display: flex; align-items: center; justify-content: center; margin-right: 20px; }
.stat-card.purple .stat-icon { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }
.stat-card.green .stat-icon { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); color: white; }
.stat-card.orange .stat-icon { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: white; }
.stat-card.blue .stat-icon { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: white; }
.stat-content .stat-value { font-size: 32px; font-weight: 700; color: #2c3e50; }
.stat-content .stat-label { font-size: 14px; color: #7f8c8d; margin-top: 4px; }
.filter-card, .table-card { border-radius: 12px; margin-bottom: 20px; }
.product-cell { display: flex; align-items: center; gap: 10px; }
.product-name { font-size: 14px; }
.points-cost { color: #ff4757; font-weight: bold; }
.address-text { font-size: 12px; color: #999; max-width: 200px; }
.no-address { color: #999; }
.no-action { color: #ccc; }
</style>
