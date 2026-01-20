<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>停车记录</h2>
      <p class="header-desc">查看停车场使用记录和收费明细</p>
    </div>
    <div class="parking-record-container">
      <el-card class="header-card">
        <div class="header-section">
          <h2>停车记录管理</h2>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            新增记录
          </el-button>
        </div>
      </el-card>

      <!-- 筛选器 -->
      <el-card class="filter-card">
        <el-form :inline="true" :model="queryForm">
          <el-form-item label="车牌号">
            <el-input v-model="queryForm.plateNumber" placeholder="请输入车牌号" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryForm.status" placeholder="请选择" clearable>
              <el-option label="停车中" :value="0" />
              <el-option label="已缴费" :value="1" />
              <el-option label="已出场" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="会员免费">
            <el-select v-model="queryForm.isMemberFree" placeholder="请选择" clearable>
              <el-option label="是" :value="1" />
              <el-option label="否" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="search">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="reset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 停车记录列表 -->
      <el-card class="table-card">
        <el-table 
          :data="records" 
          v-loading="loading"
          style="width: 100%" >
          <el-table-column prop="id" label="记录ID" width="80" />
          <el-table-column prop="plateNumber" label="车牌号" width="120" />
          <el-table-column prop="parkingLotName" label="停车场" min-width="150" />
          <el-table-column prop="entryTime" label="入场时间" width="160" />
          <el-table-column prop="exitTime" label="出场时间" width="160" />
          <el-table-column prop="parkingDuration" label="时长(分钟)" width="100" />
          <el-table-column label="费用" width="120" >
            <template #default="{ row }">
              <div>应付: ¥{{ row.fee }}</div>
              <div>实付: ¥{{ row.actualFee }}</div>
            </template>
          </el-table-column>
          <el-table-column label="会员免费" width="100" >
            <template #default="{ row }">
              <el-tag :type="row.isMemberFree === 1 ? 'success' : 'info'">
                {{ row.isMemberFree === 1 ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" >
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="paymentMethod" label="支付方式" width="100" />
          <el-table-column label="操作" width="230" fixed="right" >
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="viewDetail(row)">
                详情
              </el-button>
              <el-button type="warning" size="small" @click="editRecord(row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="deleteRecord(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadRecords"
          @current-change="loadRecords"
          class="pagination"
        />
      </el-card>

      <!-- 新增/编辑对话框 -->
      <el-dialog 
        v-model="dialogVisible" 
        :title="isEdit ? '编辑停车记录' : '新增停车记录'"
        width="700px">
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="车牌号" prop="plateNumber">
                <el-input v-model="form.plateNumber" placeholder="请输入车牌号" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="停车场" prop="parkingLotId">
                <el-select v-model="form.parkingLotId" placeholder="请选择" style="width: 100%">
                  <el-option 
                    v-for="lot in parkingLots" 
                    :key="lot.id" 
                    :label="lot.name" 
                    :value="lot.id" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="应付费用" prop="fee">
                <el-input-number v-model="form.fee" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="实付费用" prop="actualFee">
                <el-input-number v-model="form.actualFee" :min="0" :precision="2" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="会员免费" prop="isMemberFree">
                <el-radio-group v-model="form.isMemberFree">
                  <el-radio :value="1">是</el-radio>
                  <el-radio :value="0">否</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态" prop="status">
                <el-select v-model="form.status" placeholder="请选择" style="width: 100%">
                  <el-option label="停车中" :value="0" />
                  <el-option label="已缴费" :value="1" />
                  <el-option label="已出场" :value="2" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="支付方式" prop="paymentMethod">
            <el-select v-model="form.paymentMethod" placeholder="请选择" style="width: 100%">
              <el-option label="微信支付" value="微信支付" />
              <el-option label="支付宝" value="支付宝" />
              <el-option label="会员免费" value="会员免费" />
              <el-option label="现金" value="现金" />
            </el-select>
          </el-form-item>

          <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </template>
      </el-dialog>

      <!-- 详情对话框 -->
      <el-dialog 
        v-model="detailVisible" 
        title="停车记录详情"
        width="600px">
        <el-descriptions :column="2" >
          <el-descriptions-item label="记录ID">{{ detailData.id }}</el-descriptions-item>
          <el-descriptions-item label="车牌号">{{ detailData.plateNumber }}</el-descriptions-item>
          <el-descriptions-item label="停车场">{{ detailData.parkingLotName }}</el-descriptions-item>
          <el-descriptions-item label="入场时间">{{ detailData.entryTime }}</el-descriptions-item>
          <el-descriptions-item label="出场时间">{{ detailData.exitTime || '未出场' }}</el-descriptions-item>
          <el-descriptions-item label="停车时长">{{ detailData.parkingDuration || 0 }}分钟</el-descriptions-item>
          <el-descriptions-item label="应付费用">¥{{ detailData.fee }}</el-descriptions-item>
          <el-descriptions-item label="实付费用">¥{{ detailData.actualFee }}</el-descriptions-item>
          <el-descriptions-item label="会员免费">
            <el-tag :type="detailData.isMemberFree === 1 ? 'success' : 'info'">
              {{ detailData.isMemberFree === 1 ? '是' : '否' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(detailData.status)">
              {{ getStatusText(detailData.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ detailData.paymentMethod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detailData.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { 
  getParkingRecords, 
  getParkingRecordDetail,
  updateParkingRecord,
  deleteParkingRecord,
  createParkingRecord,
  getParkingLots
} from '@/api/parking'

const loading = ref(false)
const records = ref([])
const queryForm = ref({
  plateNumber: '',
  status: null,
  isMemberFree: null
})

const pagination = ref({
  page: 1,
  size: 20,
  total: 0
})

const loadRecords = async () => {
  loading.value = true
  try {
    const data = await getParkingRecords({
      ...queryForm.value,
      page: pagination.value.page,
      size: pagination.value.size
    })
    // 响应拦截器已经返回了data部分
    if (Array.isArray(data)) {
      records.value = data
      pagination.value.total = data.length
    } else if (data && data.records) {
      records.value = data.records
      pagination.value.total = data.total || 0
    } else {
      records.value = []
      pagination.value.total = 0
    }
  } catch (error) {
    console.error('加载停车记录失败:', error)
    ElMessage.error('加载失败')
    records.value = []
  } finally {
    loading.value = false
  }
}

const search = () => {
  pagination.value.page = 1
  loadRecords()
}

const reset = () => {
  queryForm.value = {
    plateNumber: '',
    status: null,
    isMemberFree: null
  }
  search()
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '停车中', 1: '已缴费', 2: '已出场' }
  return texts[status] || '未知'
}

const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const parkingLots = ref([])
const detailData = ref({})

const form = ref({
  plateNumber: '',
  parkingLotId: null,
  fee: 0,
  actualFee: 0,
  isMemberFree: 0,
  status: 0,
  paymentMethod: '',
  remark: ''
})

const rules = {
  plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  parkingLotId: [{ required: true, message: '请选择停车场', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// 加载停车场列表
const loadParkingLots = async () => {
  try {
    const data = await getParkingLots()
    parkingLots.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('加载停车场失败:', error)
    parkingLots.value = []
  }
}

// 显示新增对话框
const showAddDialog = () => {
  isEdit.value = false
  form.value = {
    plateNumber: '',
    parkingLotId: null,
    fee: 0,
    actualFee: 0,
    isMemberFree: 0,
    status: 0,
    paymentMethod: '',
    remark: ''
  }
  dialogVisible.value = true
}

// 编辑记录
const editRecord = (row) => {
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
          await updateParkingRecord(form.value.id, form.value)
          ElMessage.success('更新成功')
        } else {
          await createParkingRecord(form.value)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        loadRecords()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

// 查看详情
const viewDetail = async (row) => {
  try {
    detailData.value = await getParkingRecordDetail(row.id)
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('加载详情失败')
  }
}

// 删除记录
const deleteRecord = (row) => {
  ElMessageBox.confirm('确定删除该停车记录吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await deleteParkingRecord(row.id)
      ElMessage.success('删除成功')
      loadRecords()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadRecords()
  loadParkingLots()
})
</script>

<style scoped>
.parking-record-page {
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

.parking-record-container {
  padding: 20px;
}

.header-card,
.filter-card,
.table-card {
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
