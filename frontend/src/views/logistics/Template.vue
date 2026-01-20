<template>
  <div class="template-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>运费模板管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增模板
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="模板名称" min-width="150" />
        <el-table-column prop="chargeType" label="计费方式" width="120" >
          <template #default="{ row }">
            <el-tag>{{ row.chargeType === 1 ? '按件数' : '按重量' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="firstAmount" label="首件/首重" width="100" align="center" />
        <el-table-column prop="firstFee" label="首费(元)" width="100" align="center" />
        <el-table-column prop="continueAmount" label="续件/续重" width="100" align="center" />
        <el-table-column prop="continueFee" label="续费(元)" width="100" align="center" />
        <el-table-column prop="freeThreshold" label="包邮门槛" width="120" align="center" >
          <template #default="{ row }">
            {{ row.freeThreshold ? `${row.freeThreshold}元` : '不包邮' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center" >
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center" >
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="info" @click="handleViewRegion(row)">查看区域</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="如：江浙沪包邮" />
        </el-form-item>
        <el-form-item label="计费方式" prop="chargeType">
          <el-radio-group v-model="form.chargeType">
            <el-radio :label="1">按件数</el-radio>
            <el-radio :label="2">按重量(kg)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="首件/首重" prop="firstAmount">
              <el-input-number v-model="form.firstAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="首费(元)" prop="firstFee">
              <el-input-number v-model="form.firstFee" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="续件/续重" prop="continueAmount">
              <el-input-number v-model="form.continueAmount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="续费(元)" prop="continueFee">
              <el-input-number v-model="form.continueFee" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="包邮门槛">
          <el-input-number v-model="form.freeThreshold" :min="0" :precision="2" placeholder="0表示不包邮" />
          <span style="margin-left: 10px; color: #999;">元</span>
        </el-form-item>
        <el-form-item label="配送区域">
          <el-button @click="selectRegion">选择配送区域</el-button>
          <div v-if="form.regions && form.regions.length" style="margin-top: 10px;">
            <el-tag v-for="region in form.regions" :key="region" closable @close="removeRegion(region)" style="margin: 5px;">
              {{ region }}
            </el-tag>
          </div>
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
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const tableData = ref([])
const loading = ref(false)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增运费模板')
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  chargeType: 1,
  firstAmount: 1,
  firstFee: 0,
  continueAmount: 1,
  continueFee: 0,
  freeThreshold: 0,
  regions: [],
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  chargeType: [{ required: true, message: '请选择计费方式', trigger: 'change' }],
  firstAmount: [{ required: true, message: '请输入首件/首重', trigger: 'blur' }],
  firstFee: [{ required: true, message: '请输入首费', trigger: 'blur' }]
}

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/api/logistics/templates',
      method: 'get',
      params: {
        current: pagination.current,
        size: pagination.size
      }
    })
    // request拦截器已经返回了data，所以res就是分页数据对象
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('查询运费模板列表失败:', error)
    ElMessage.error('查询运费模板列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增运费模板'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑运费模板'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const url = form.id ? `/api/logistics/template/${form.id}` : '/api/logistics/template'
      const method = form.id ? 'put' : 'post'
      
      await request({ url, method, data: form })
      ElMessage.success(form.id ? '更新成功' : '新增成功')
      dialogVisible.value = false
      handleQuery()
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error(form.id ? '更新失败' : '新增失败')
    }
  })
}

const handleStatusChange = async (row) => {
  try {
    await request({
      url: `/api/logistics/template/${row.id}/status`,
      method: 'put',
      data: { status: row.status }
    })
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('状态更新失败:', error)
    row.status = row.status === 1 ? 0 : 1 // 回滚状态
    ElMessage.error('状态更新失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该运费模板吗？', '提示', { 
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async () => {
    try {
      await request({
        url: `/api/logistics/template/${row.id}`,
        method: 'delete'
      })
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const selectRegion = () => {
  ElMessage.info('区域选择功能开发中...')
}

const removeRegion = (region) => {
  const index = form.regions.indexOf(region)
  if (index > -1) {
    form.regions.splice(index, 1)
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    chargeType: 1,
    firstAmount: 1,
    firstFee: 0,
    continueAmount: 1,
    continueFee: 0,
    freeThreshold: 0,
    regions: [],
    status: 1
  })
  formRef.value?.clearValidate()
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.template-container {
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
