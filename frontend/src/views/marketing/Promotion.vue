<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>促销管理</h2>
      <p class="header-desc">管理商品促销活动和特惠设置</p>
    </div>
    <div class="promotion-container">
      <el-card class="admin-table-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>促销活动管理</span>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增活动
            </el-button>
          </div>
        </template>

        <el-table :data="tableData" v-loading="loading" >
          <el-table-column prop="id" label="ID" width="80" align="center" />
          <el-table-column prop="name" label="活动名称" min-width="150" />
          <el-table-column prop="type" label="活动类型" width="120" >
            <template #default="{ row }">
              <el-tag v-if="row.type === 'discount'" type="success">折扣</el-tag>
              <el-tag v-else-if="row.type === 'fullcut'" type="warning">满减</el-tag>
              <el-tag v-else type="danger">秒杀</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="discount" label="优惠力度" width="120" align="center" >
            <template #default="{ row }">
              <span v-if="row.type === 'discount'">{{ row.discount }}折</span>
              <span v-else-if="row.type === 'fullcut'">满{{ row.fullAmount }}减{{ row.cutAmount }}</span>
              <span v-else>¥{{ row.discountPrice }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="startTime" label="开始时间" width="180" />
          <el-table-column prop="endTime" label="结束时间" width="180" />
          <el-table-column prop="status" label="状态" width="100" align="center" >
            <template #default="{ row }">
              <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" align="center" >
            <template #default="{ row }">
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @current-change="handleQuery"
          class="pagination"
        />
      </el-card>

      <!-- 编辑对话框 -->
      <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="活动名称" required>
            <el-input v-model="form.name" />
          </el-form-item>
          <el-form-item label="活动类型" required>
            <el-radio-group v-model="form.type">
              <el-radio label="discount">折扣</el-radio>
              <el-radio label="fullcut">满减</el-radio>
              <el-radio label="seckill">秒杀</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="form.type === 'discount'" label="折扣">
            <el-input-number v-model="form.discount" :min="0.1" :max="9.9" :step="0.1" />
            <span style="margin-left: 10px;">折</span>
          </el-form-item>
          <el-form-item v-if="form.type === 'fullcut'" label="满额">
            <el-input-number v-model="form.fullAmount" :min="0" />
          </el-form-item>
          <el-form-item v-if="form.type === 'fullcut'" label="减额">
            <el-input-number v-model="form.cutAmount" :min="0" />
          </el-form-item>
          <el-form-item label="活动时间" required>
            <el-date-picker
              v-model="timeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const tableData = ref([])
const loading = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增活动')
const timeRange = ref([])
const form = reactive({
  id: null,
  name: '',
  type: 'discount',
  discount: 8.0,
  fullAmount: 100,
  cutAmount: 10,
  startTime: '',
  endTime: '',
  status: 1
})

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/api/promotion/list',
      method: 'get',
      params: { current: pagination.current, size: pagination.size }
    })
    // request拦截器已返回data，直接使用
    if (res && res.records) {
      tableData.value = res.records
      pagination.total = res.total
    }
  } catch (error) {
    console.error('加载促销列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增活动'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑活动'
  Object.assign(form, { ...row })
  timeRange.value = [new Date(row.startTime), new Date(row.endTime)]
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (timeRange.value && timeRange.value.length === 2) {
    form.startTime = timeRange.value[0]
    form.endTime = timeRange.value[1]
  }
  
  const url = form.id ? `/api/promotion/${form.id}` : '/api/promotion'
  const method = form.id ? 'put' : 'post'
  const res = await request({ url, method, data: form })
  if (res.code === 200) {
    ElMessage.success('操作成功')
    dialogVisible.value = false
    handleQuery()
  }
}

const handleStatusChange = async (row) => {
  const res = await request({
    url: `/api/promotion/${row.id}/status`,
    method: 'put',
    data: { status: row.status }
  })
  if (res.code === 200) {
    ElMessage.success('状态更新成功')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该活动吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await request({ url: `/api/promotion/${row.id}`, method: 'delete' })
      if (res.code === 200) {
        ElMessage.success('删除成功')
        handleQuery()
      }
    })
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    type: 'discount',
    discount: 8.0,
    fullAmount: 100,
    cutAmount: 10,
    status: 1
  })
  timeRange.value = []
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.promotion-page {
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

.promotion-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
