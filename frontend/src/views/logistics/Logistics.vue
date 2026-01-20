<template>
  <div class="admin-page-container">
    <div class="admin-page-header">
      <h2>物流管理</h2>
      <p class="header-desc">管理物流公司信息</p>
    </div>
    <el-card class="admin-table-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>物流公司管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增物流公司
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="公司名称">
          <el-input v-model="queryForm.name" placeholder="请输入公司名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="公司名称" min-width="150" />
        <el-table-column prop="code" label="公司代码" width="120" />
        <el-table-column prop="apiUrl" label="API地址" min-width="250" show-overflow-tooltip />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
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
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right" align="center" >
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        class="pagination"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="公司名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="公司代码" prop="code">
          <el-input v-model="form.code" placeholder="如：SF（顺丰）、YTO（圆通）" />
        </el-form-item>
        <el-form-item label="官网地址">
          <el-input v-model="form.website" placeholder="https://www.example.com" />
        </el-form-item>
        <el-form-item label="API地址">
          <el-input v-model="form.apiUrl" placeholder="物流查询API地址" />
        </el-form-item>
        <el-form-item label="API密钥">
          <el-input v-model="form.apiKey" type="password" placeholder="API访问密钥" show-password />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" placeholder="客服电话" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'

const queryForm = reactive({
  name: '',
  status: null
})

const tableData = ref([])
const loading = ref(false)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增物流公司')
const submitLoading = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  code: '',
  website: '',
  apiUrl: '',
  apiKey: '',
  contactPhone: '',
  sortOrder: 0,
  status: 1,
  remark: ''
})

const rules = {
  name: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入公司代码', trigger: 'blur' }]
}

// 查询列表
const handleQuery = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/api/logistics/list',
      method: 'get',
      params: {
        current: pagination.current,
        size: pagination.size,
        ...queryForm
      }
    })
    // request拦截器已经返回了data，所以res就是分页数据对象
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('查询物流公司列表失败:', error)
    ElMessage.error('查询物流公司列表失败')
  } finally {
    loading.value = false
  }
}

// 重置查询
const handleReset = () => {
  queryForm.name = ''
  queryForm.status = null
  pagination.current = 1
  handleQuery()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增物流公司'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑物流公司'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      const url = form.id ? `/api/logistics/${form.id}` : '/api/logistics'
      const method = form.id ? 'put' : 'post'
      
      await request({
        url,
        method,
        data: form
      })
      
      ElMessage.success(form.id ? '更新成功' : '新增成功')
      dialogVisible.value = false
      handleQuery()
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error(form.id ? '更新失败' : '新增失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 状态切换
const handleStatusChange = async (row) => {
  try {
    await request({
      url: `/api/logistics/${row.id}/status`,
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

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除物流公司"${row.name}"吗？`, '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async () => {
    try {
      await request({
        url: `/api/logistics/${row.id}`,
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

// 重置表单
const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    code: '',
    website: '',
    apiUrl: '',
    apiKey: '',
    contactPhone: '',
    sortOrder: 0,
    status: 1,
    remark: ''
  })
  formRef.value?.clearValidate()
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped>
.logistics-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.query-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
