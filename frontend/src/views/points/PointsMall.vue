<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <h2>积分商城管理</h2>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card purple">
          <div class="stat-icon"><el-icon :size="40"><Goods /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalProducts }}</div>
            <div class="stat-label">商品总数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card green">
          <div class="stat-icon"><el-icon :size="40"><CircleCheck /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.onlineProducts }}</div>
            <div class="stat-label">上架商品</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card orange">
          <div class="stat-icon"><el-icon :size="40"><ShoppingCart /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalExchanged }}</div>
            <div class="stat-label">总兑换数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card blue">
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
        <el-form-item label="商品名称">
          <el-input v-model="queryForm.keyword" placeholder="搜索商品名称" clearable @keyup.enter="loadProducts" style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryForm.category" placeholder="全部分类" clearable style="width: 140px">
            <el-option label="全部" value="" />
            <el-option label="优惠券" value="COUPON" />
            <el-option label="礼品" value="GIFT" />
            <!-- <el-option label="虚拟商品" value="VIRTUAL" /> -->
            <!-- <el-option label="通用" value="GENERAL" /> -->
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="全部" :value="null" />
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadProducts">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" :icon="Plus" @click="goAdd">新增商品</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 商品列表 -->
    <el-card class="table-card" shadow="never">
      <el-table :data="products" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="商品图片" width="90">
          <template #default="{ row }">
            <el-image :src="row.image || '/placeholder.png'" style="width: 60px; height: 60px; border-radius: 8px" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="150" show-overflow-tooltip />
        <el-table-column label="分类" width="100">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.category)">{{ getCategoryText(row.category) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pointsPrice" label="所需积分" width="100">
          <template #default="{ row }">
            <span class="points-price">{{ row.pointsPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="市场价" width="100">
          <template #default="{ row }">
            ¥{{ row.originalPrice }}
          </template>
        </el-table-column>
        <el-table-column label="库存" width="100">
          <template #default="{ row }">
            <template v-if="row.category === 'COUPON' && row.couponRemainingStock !== undefined && row.couponRemainingStock !== null">
              <el-tooltip content="关联优惠券的实时库存" placement="top">
                <span class="coupon-stock">{{ row.couponRemainingStock }}</span>
              </el-tooltip>
            </template>
            <template v-else>
              {{ row.stock }}
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="exchangedCount" label="已兑换" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="goDetail(row.id)">查看</el-button>
            <el-button type="warning" link @click="goEdit(row.id)">编辑</el-button>
            <el-button type="danger" link @click="deleteProduct(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadProducts"
        @current-change="loadProducts"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Goods, CircleCheck, ShoppingCart, Coin } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const products = ref([])

const stats = reactive({
  totalProducts: 0,
  onlineProducts: 0,
  totalExchanged: 0,
  totalPoints: 0
})

const queryForm = reactive({
  keyword: '',
  category: '',
  status: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

onMounted(() => {
  loadProducts()
  loadStats()
})

const loadStats = async () => {
  try {
    const res = await request({ url: '/api/points-mall/admin/stats', method: 'get' })
    if (res) {
      stats.totalProducts = res.totalProducts || 0
      stats.onlineProducts = res.onlineProducts || 0
      stats.totalExchanged = res.totalExchanged || 0
      stats.totalPoints = res.totalPoints || 0
    }
  } catch (e) { console.error(e) }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/api/points-mall/admin/products',
      method: 'get',
      params: {
        page: pagination.page,
        size: pagination.size,
        keyword: queryForm.keyword,
        category: queryForm.category,
        status: queryForm.status
      }
    })
    // request拦截器已处理，直接返回data部分
    products.value = res?.records || []
    pagination.total = res?.total || 0
  } catch (e) {
    console.error('加载商品失败', e)
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  queryForm.keyword = ''
  queryForm.category = ''
  queryForm.status = null
  loadProducts()
}

const goAdd = () => router.push('/points/mall/add')
const goEdit = (id) => router.push(`/points/mall/edit/${id}`)
const goDetail = (id) => router.push(`/points/mall/detail/${id}`)

const handleStatusChange = async (row) => {
  try {
    await request({
      url: `/api/points-mall/admin/products/${row.id}/status`,
      method: 'put',
      params: { status: row.status }
    })
    ElMessage.success(row.status === 1 ? '已上架' : '已下架')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

const deleteProduct = (row) => {
  ElMessageBox.confirm('确定删除该商品吗？', '提示', { type: 'warning' })
    .then(async () => {
      await request({
        url: `/api/points-mall/admin/products/${row.id}`,
        method: 'delete'
      })
      ElMessage.success('删除成功')
      loadProducts()
      loadStats()
    })
    .catch(() => {})
}

const getCategoryText = (category) => {
  const map = { COUPON: '优惠券', GIFT: '礼品', VIRTUAL: '虚拟商品', GENERAL: '通用' }
  return map[category] || category
}

const getCategoryType = (category) => {
  const map = { COUPON: 'success', GIFT: 'warning', VIRTUAL: 'info', GENERAL: '' }
  return map[category] || ''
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
.points-price { color: #ff4757; font-weight: bold; }
.coupon-stock { color: #67c23a; font-weight: bold; cursor: help; padding: 2px 8px; background: #f0f9eb; border-radius: 4px; }
</style>
