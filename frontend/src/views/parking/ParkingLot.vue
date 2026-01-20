<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>停车场管理</h2>
      <p class="header-desc">管理停车场信息，设置车位和费用</p>
    </div>
    <div class="parking-lot-container">
      <el-card class="header-card">
        <div class="header-section">
          <h2>停车场管理</h2>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            新增停车场
          </el-button>
        </div>
      </el-card>

      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon parking">
                <el-icon><Location /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.totalLots }}</div>
                <div class="stat-label">停车场总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon spaces">
                <el-icon><Grid /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.totalSpaces }}</div>
                <div class="stat-label">总车位数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon available">
                <el-icon><Check /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.availableSpaces }}</div>
                <div class="stat-label">剩余车位</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon rate">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ statistics.occupancyRate }}%</div>
                <div class="stat-label">使用率</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 停车场列表 -->
      <el-card class="table-card">
        <el-table 
          :data="parkingLots" 
          v-loading="loading"
          style="width: 100%" >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="停车场名称" min-width="180" />
          <el-table-column prop="address" label="地址" min-width="200" />
          <el-table-column label="车位信息" width="150" >
            <template #default="{ row }">
              <el-tag type="success">剩余: {{ row.availableSpaces }}</el-tag>
              <el-tag type="info" class="ml-2">总数: {{ row.totalSpaces }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="hourlyRate" label="小时费用" width="100" >
            <template #default="{ row }">
              ¥{{ row.hourlyRate }}/小时
            </template>
          </el-table-column>
          <el-table-column prop="dailyMax" label="日最高费用" width="100" >
            <template #default="{ row }">
              ¥{{ row.dailyMax }}
            </template>
          </el-table-column>
          <el-table-column prop="freeMinutes" label="免费时长" width="100" >
            <template #default="{ row }">
              {{ row.freeMinutes }}分钟
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" >
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? '开放' : '关闭' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" >
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="editLot(row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="deleteLot(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 新增/编辑对话框 -->
      <el-dialog 
        v-model="dialogVisible" 
        :title="isEdit ? '编辑停车场' : '新增停车场'"
        width="600px">
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
          <el-form-item label="停车场名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入停车场名称" />
          </el-form-item>
          <el-form-item label="地址" prop="address">
            <el-input v-model="form.address" placeholder="请输入地址" />
          </el-form-item>
          <el-form-item label="总车位数" prop="totalSpaces">
            <el-input-number v-model="form.totalSpaces" :min="0" />
          </el-form-item>
          <el-form-item label="剩余车位" prop="availableSpaces">
            <el-input-number v-model="form.availableSpaces" :min="0" />
          </el-form-item>
          <el-form-item label="小时费用" prop="hourlyRate">
            <el-input-number v-model="form.hourlyRate" :min="0" :precision="2" />
            <span class="ml-2">小时</span>
          </el-form-item>
          <el-form-item label="日最高费用" prop="dailyMax">
            <el-input-number v-model="form.dailyMax" :min="0" :precision="2" />
            <span class="ml-2">元</span>
          </el-form-item>
          <el-form-item label="免费时长" prop="freeMinutes">
            <el-input-number v-model="form.freeMinutes" :min="0" />
            <span class="ml-2">分钟</span>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">开放</el-radio>
              <el-radio :value="0">关闭</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Location, Grid, Check, TrendCharts } from '@element-plus/icons-vue'
import { 
  getAllParkingLotsForAdmin, 
  createParkingLot, 
  updateParkingLot, 
  deleteParkingLot 
} from '@/api/parking'

const loading = ref(false)
const parkingLots = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = ref({
  name: '',
  address: '',
  totalSpaces: 0,
  availableSpaces: 0,
  hourlyRate: 5.0,
  dailyMax: 30.0,
  freeMinutes: 15,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入停车场名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  totalSpaces: [{ required: true, message: '请输入总车位数', trigger: 'blur' }],
  availableSpaces: [{ required: true, message: '请输入剩余车位', trigger: 'blur' }],
  hourlyRate: [{ required: true, message: '请输入小时费用', trigger: 'blur' }]
}

// 统计数据
const statistics = computed(() => {
  const total = parkingLots.value.length
  const totalSpaces = parkingLots.value.reduce((sum, lot) => sum + lot.totalSpaces, 0)
  const availableSpaces = parkingLots.value.reduce((sum, lot) => sum + lot.availableSpaces, 0)
  const occupancyRate = totalSpaces > 0 
    ? ((totalSpaces - availableSpaces) / totalSpaces * 100).toFixed(1)
    : 0
  
  return {
    totalLots: total,
    totalSpaces,
    availableSpaces,
    occupancyRate
  }
})

// 加载停车场列表（后台管理，包括已关闭的）
const loadParkingLots = async () => {
  loading.value = true
  try {
    const data = await getAllParkingLotsForAdmin()
    // 响应拦截器已经返回了data部分（数组），直接使用
    parkingLots.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('加载停车场失败:', error)
    ElMessage.error('加载失败')
    parkingLots.value = []
  } finally {
    loading.value = false
  }
}

// 显示新增对话框
const showAddDialog = () => {
  isEdit.value = false
  form.value = {
    name: '',
    address: '',
    totalSpaces: 0,
    availableSpaces: 0,
    hourlyRate: 5.0,
    dailyMax: 30.0,
    freeMinutes: 15,
    status: 1
  }
  dialogVisible.value = true
}

// 编辑停车场
const editLot = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await updateParkingLot(form.value.id, form.value)
          ElMessage.success('更新成功')
        } else {
          await createParkingLot(form.value)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        loadParkingLots()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

// 删除停车场
const deleteLot = (row) => {
  ElMessageBox.confirm('确定删除该停车场吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteParkingLot(row.id)
      ElMessage.success('删除成功')
      loadParkingLots()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadParkingLots()
})
</script>

<style scoped>
.parking-lot-page {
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

.parking-lot-container {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-section h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 28px;
  color: white;
}

.stat-icon.parking {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.spaces {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.available {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.rate {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.table-card {
  border-radius: 8px;
}

.ml-2 {
  margin-left: 8px;
}
</style>
