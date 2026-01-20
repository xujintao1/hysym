<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>限时秒杀</h2>
      <p class="header-desc">管理限时秒杀活动，设置秒杀时段和商品</p>
    </div>

    <!-- 头部统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.key">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">{{stat.icon}}</div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主卡片 -->
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <span class="title">⚡ 限时特价管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新建特价
          </el-button>
        </div>
      </template>

      <!-- 筛选 -->
      <el-row :gutter="20" class="filter-row">
        <el-col :span="5">
          <el-select v-model="searchForm.status" placeholder="状态筛选" clearable @change="loadData">
            <el-option label="全部" :value="null" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="0" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon>查询
          </el-button>
        </el-col>
      </el-row>

      <!-- 表格 -->
      <el-table :data="tableData" style="width: 100%" class="flash-sale-table" >
        <el-table-column type="index" label="#" width="50" />
        <el-table-column label="商品信息" min-width="250" >
          <template #default="{ row }">
            <div class="product-info">
              <img :src="row.productImage || defaultImage" class="product-img" />
              <div class="product-detail">
                <div class="product-name">{{ row.productName }}</div>
                <el-tag size="small" :type="getStatusType(row)">
                  {{ getStatusText(row) }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="150" >
          <template #default="{ row }">
            <div class="price-box">
              <div class="activity-price">¥{{ row.activityPrice }}</div>
              <div class="original-price">¥{{ row.originalPrice }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="库存/已售" width="120" >
          <template #default="{ row }">
            <div class="stock-info">
              <div>库存: {{ row.stockLimit || '不限' }}</div>
              <div class="sold">已售: {{ row.soldCount }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="活动时间" width="180" >
          <template #default="{ row }">
            <div class="time-info">
              <div>{{ formatDate(row.startTime) }}</div>
              <div>{{ formatDate(row.endTime) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" size="small" text @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" size="small" text @click="handleDelete(row.id)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @current-change="loadData"
          @size-change="loadData"
        />
      </div>
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="商品ID" prop="productId">
          <el-input-number v-model="form.productId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品图片" prop="productImage">
          <el-input v-model="form.productImage" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="form.originalPrice" :min="0" :precision="2" :step="0.1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="特价" prop="activityPrice">
          <el-input-number v-model="form.activityPrice" :min="0" :precision="2" :step="0.1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存限制" prop="stockLimit">
          <el-input-number v-model="form.stockLimit" :min="0" style="width: 100%" />
          <div class="form-tip">0表示不限制</div>
        </el-form-item>
        <el-form-item label="每人限购" prop="userLimit">
          <el-input-number v-model="form.userLimit" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="活动时间" required>
          <el-date-picker
            v-model="timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/api/request'

const defaultImage = 'https://via.placeholder.com/80x80/f093fb/ffffff?text=商品'

const stats = ref([
  { key: 'total', label: '特价商品', value: '0', icon: '⚡', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { key: 'active', label: '进行中', value: '0', icon: '🔥', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { key: 'sold', label: '已售商品', value: '0', icon: '📦', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { key: 'gmv', label: '特价GMV', value: '¥0', icon: '💰', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
])

const searchForm = reactive({ status: null })
const pagination = reactive({ current: 1, size: 10 })
const total = ref(0)
const tableData = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const timeRange = ref([])
const form = reactive({
  id: null,
  productId: null,
  productName: '',
  productImage: '',
  originalPrice: 0,
  activityPrice: 0,
  stockLimit: 0,
  userLimit: 1,
  startTime: '',
  endTime: '',
  status: 1
})

const rules = {
  productId: [{ required: true, message: '请输入商品ID', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const data = await request.get('/api/flash-sale/list', {
      params: {
        current: pagination.current,
        size: pagination.size,
        status: searchForm.status
      }
    })
    if (data) {
      tableData.value = data.records || []
      total.value = data.total || 0
      updateStats()
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const updateStats = () => {
  stats.value[0].value = total.value.toString()
  const activeCount = tableData.value.filter(item => {
    const now = new Date()
    return item.status === 1 && new Date(item.startTime) <= now && new Date(item.endTime) >= now
  }).length
  stats.value[1].value = activeCount.toString()
  const soldCount = tableData.value.reduce((sum, item) => sum + (item.soldCount || 0), 0)
  stats.value[2].value = soldCount.toString()
  const gmv = tableData.value.reduce((sum, item) => sum + (item.activityPrice * item.soldCount || 0), 0)
  stats.value[3].value = `¥${gmv.toFixed(0)}`
}

const getStatusType = (row) => {
  const now = new Date()
  const start = new Date(row.startTime)
  const end = new Date(row.endTime)
  if (row.status === 0) return 'info'
  if (now < start) return 'warning'
  if (now > end) return 'info'
  return 'success'
}

const getStatusText = (row) => {
  const now = new Date()
  const start = new Date(row.startTime)
  const end = new Date(row.endTime)
  if (row.status === 0) return '已结束'
  if (now < start) return '未开始'
  if (now > end) return '已结束'
  return '进行中'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleAdd = () => {
  dialogTitle.value = '新建特价'
  Object.assign(form, {
    id: null,
    productId: null,
    productName: '',
    productImage: '',
    originalPrice: 0,
    activityPrice: 0,
    stockLimit: 0,
    userLimit: 1,
    startTime: '',
    endTime: '',
    status: 1
  })
  timeRange.value = []
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑特价'
  Object.assign(form, row)
  timeRange.value = [new Date(row.startTime), new Date(row.endTime)]
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  
  if (timeRange.value && timeRange.value.length === 2) {
    form.startTime = timeRange.value[0].toISOString()
    form.endTime = timeRange.value[1].toISOString()
  }
  
  try {
    if (form.id) {
      await request.put(`/api/flash-sale/${form.id}`, form)
    } else {
      await request.post('/api/flash-sale', form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleStatusChange = async (row) => {
  try {
    await request.put(`/api/flash-sale/${row.id}/status`, null, {
      params: { status: row.status }
    })
    ElMessage.success('状态更新成功')
    loadData()
  } catch (error) {
    ElMessage.error('状态更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      await request.delete(`/api/flash-sale/${id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => loadData())
</script>

<style scoped>
.flash-sale-container {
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
.stats-row {
  margin-bottom: 20px;
}
.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}
.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.1);
}
.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}
.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  font-size: 14px;
  color: #999;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title {
  font-size: 18px;
  font-weight: 600;
}
.filter-row {
  margin-bottom: 20px;
}
.product-info {
  display: flex;
  align-items: center;
  gap: 10px;
}
.product-img {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
}
.product-name {
  font-weight: 600;
  margin-bottom: 4px;
}
.price-box {
  text-align: center;
}
.activity-price {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}
.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}
.stock-info {
  font-size: 13px;
}
.sold {
  color: #f56c6c;
  margin-top: 4px;
}
.time-info {
  font-size: 12px;
  color: #666;
}
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
