<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header-flex">
      <div>
        <h2>奖品管理</h2>
        <p class="header-sub">活动：{{ activityName }}</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="addPrize">
          <el-icon><Plus /></el-icon>
          添加奖品
        </el-button>
        <el-button @click="goBack">
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <el-card class="admin-table-card" shadow="hover">
      <el-table :data="prizes" stripe border v-loading="loading">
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
            {{ row.stock === null ? '不限' : `${row.usedCount || 0}/${row.stock}` }}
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
      
      <el-empty v-if="!loading && prizes.length === 0" description="暂无奖品，请添加奖品">
        <el-button type="primary" @click="addPrize">添加奖品</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Back, Present } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

const activityId = ref(route.query.activityId)
const activityName = ref(decodeURIComponent(route.query.name || ''))
const prizes = ref([])
const loading = ref(false)

const prizeTypeMap = {
  POINTS: { label: '积分', color: 'warning' },
  COUPON: { label: '优惠券', color: 'success' },
  GIFT: { label: '实物', color: 'primary' },
  THANKS: { label: '谢谢参与', color: 'info' }
}

onMounted(() => {
  loadPrizes()
})

async function loadPrizes() {
  loading.value = true
  try {
    const res = await request.get('/api/lottery/admin/prizes', {
      params: { lotteryId: activityId.value }
    })
    prizes.value = res || []
  } catch (e) {
    console.error('加载奖品失败:', e)
  } finally {
    loading.value = false
  }
}

function addPrize() {
  router.push(`/marketing/lottery/prize/add?activityId=${activityId.value}`)
}

function editPrize(row) {
  router.push(`/marketing/lottery/prize/${row.id}?activityId=${activityId.value}`)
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

function goBack() {
  router.push('/marketing/lottery')
}
</script>

<style scoped>
.header-sub {
  margin: 8px 0 0 0;
  color: #909399;
  font-size: 14px;
}
</style>
