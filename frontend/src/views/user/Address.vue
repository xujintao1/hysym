<template>
  <div class="address-container">
    <el-card>
      <template #header>
        <span>用户地址管理</span>
      </template>

      <div style="margin-bottom: 16px">
        <el-button type="primary" @click="handleAdd">新增地址</el-button>
      </div>

      <el-form :inline="true" :model="queryForm">
        <el-form-item label="用户ID">
          <el-input v-model="queryForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="收货人">
          <el-input v-model="queryForm.name" placeholder="请输入收货人姓名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="queryForm.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" >
        <el-table-column prop="userId" label="用户ID" width="100" align="center" />
        <el-table-column prop="receiverName" label="收货人" width="120" />
        <el-table-column prop="receiverPhone" label="手机号" width="130" />
        <el-table-column prop="province" label="省" width="100" />
        <el-table-column prop="city" label="市" width="100" />
        <el-table-column prop="district" label="区" width="100" />
        <el-table-column prop="detailAddress" label="详细地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="tag" label="标签" width="80" align="center" >
          <template #default="{ row }">
            <el-tag v-if="row.tag" type="primary" size="small">{{ row.tag }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isDefault" label="默认" width="80" align="center" >
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 1" type="success">是</el-tag>
            <el-tag v-else type="info">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right" align="center" >
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="success" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="detailVisible" title="地址详情" width="500px">
      <el-descriptions :column="1" border v-if="currentRow">
        <el-descriptions-item label="用户ID">{{ currentRow.userId }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentRow.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentRow.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="所在地区">
          {{ currentRow.province }} {{ currentRow.city }} {{ currentRow.district }}
        </el-descriptions-item>
        <el-descriptions-item label="详细地址">{{ currentRow.detailAddress }}</el-descriptions-item>
        <el-descriptions-item label="邮政编码">{{ currentRow.postalCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="地址标签">
          <el-tag v-if="currentRow.tag" type="primary">{{ currentRow.tag }}</el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="默认地址">
          <el-tag v-if="currentRow.isDefault === 1" type="success">是</el-tag>
          <el-tag v-else type="info">否</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="editDialogVisible" :title="isEdit ? '编辑地址' : '新增地址'" width="600px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model.number="form.userId" placeholder="请输入用户ID" />
        </el-form-item>
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="form.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="receiverPhone">
          <el-input v-model="form.receiverPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="所在地区" required>
          <el-row :gutter="10">
            <el-col :span="8">
              <el-input v-model="form.province" placeholder="省" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="form.city" placeholder="市" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="form.district" placeholder="区" />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="form.detailAddress" type="textarea" :rows="3" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="邮政编码">
          <el-input v-model="form.postalCode" placeholder="请输入邮政编码（选填）" />
        </el-form-item>
        <el-form-item label="地址标签">
          <el-input v-model="form.tag" placeholder="如：家、公司（选填）" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const queryForm = reactive({ userId: '', name: '', phone: '' })
const tableData = ref([])
const loading = ref(false)
const pagination = reactive({ current: 1, size: 10, total: 0 })
const detailVisible = ref(false)
const currentRow = ref(null)

const editDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  userId: null,
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  postalCode: '',
  tag: '',
  isDefault: 0
})

const formRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  receiverName: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  receiverPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/api/user-address/list',
      method: 'get',
      params: { current: pagination.current, size: pagination.size, ...queryForm }
    })
    // request拦截器已经返回了data，所以res就是分页数据对象
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('查询地址列表失败:', error)
    ElMessage.error('查询地址列表失败')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  Object.assign(queryForm, { userId: '', name: '', phone: '' })
  pagination.current = 1
  handleQuery()
}

const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    userId: null,
    receiverName: '',
    receiverPhone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    postalCode: '',
    tag: '',
    isDefault: 0
  })
  editDialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  editDialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 使用管理后台专用API
        const url = isEdit.value ? `/api/user-address/admin/${form.id}` : '/api/user-address/admin'
        const method = isEdit.value ? 'put' : 'post'
        await request({ url, method, data: form })
        ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
        editDialogVisible.value = false
        handleQuery()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(isEdit.value ? '更新失败' : '新增失败')
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该地址吗？', '提示', { type: 'warning' })
    .then(async () => {
      try {
        // 使用管理后台专用API
        await request({ url: `/api/user-address/admin/${row.id}`, method: 'delete' })
        ElMessage.success('删除成功')
        handleQuery()
      } catch (error) {
        console.error('删除失败:', error)
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

onMounted(() => { handleQuery() })
</script>

<style scoped>
.address-container {
  padding: 20px;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
