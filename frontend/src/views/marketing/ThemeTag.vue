<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>主题标签管理</h2>
      <p class="header-desc">管理小程序主题标签和分类信息</p>
    </div>
    <!-- 页头 -->
    <div class="theme-tag-container">
      <!-- 页头 -->
      <div class="page-header">
        <h2>主题标签管理</h2>
        <p class="description">管理首页场景元素，如二次元、美食专区等的标签</p>
      </div>

      <!-- 搜索栏 -->
      <el-card class="search-card">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="所属板块">
            <el-select v-model="searchForm.section" placeholder="请选择" clearable style="width: 150px">
              <el-option label="全部" value="" />
              <el-option label="二次元潮物区" value="anime" />
              <el-option label="生活服务" value="lifestyle" />
              <el-option label="美食" value="food" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
              <el-option label="全部" :value="null" />
              <el-option label="启用" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
            <el-button type="success" @click="handleAdd">新建标签</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 数据表格 -->
      <el-card class="table-card">
        <el-table :data="tableData" style="width: 100%" v-loading="loading" >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="tagName" label="标签名称" width="150" />
          <el-table-column prop="tagType" label="标签类型" width="150" />
          <el-table-column prop="section" label="所属板块" width="120" >
            <template #default="{ row }">
              <el-tag v-if="row.section === 'anime'" type="danger">二次元潮物区</el-tag>
              <el-tag v-else-if="row.section === 'lifestyle'" type="success">生活服务</el-tag>
              <el-tag v-else-if="row.section === 'food'" type="warning">美食</el-tag>
              <el-tag v-else>{{ row.section }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="linkType" label="跳转类型" width="100" >
            <template #default="{ row }">
              <el-tag v-if="row.linkType === 'category'" size="small">品类页</el-tag>
              <el-tag v-else-if="row.linkType === 'page'" type="success" size="small">小程序页面</el-tag>
              <el-tag v-else type="info" size="small">外部链接</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="linkUrl" label="跳转地址" show-overflow-tooltip />
          <el-table-column prop="sortOrder" label="排序" width="80" />
          <el-table-column prop="status" label="状态" width="80" >
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="1"
                :inactive-value="0"
                @change="handleStatusChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" >
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
          @size-change="loadData"
          @current-change="loadData"
          style="margin-top: 20px; justify-content: center"
        />
      </el-card>

      <!-- 新建/编辑对话框 -->
      <el-dialog
        :title="dialogTitle"
        v-model="dialogVisible"
        width="600px"
        @close="handleDialogClose"
      >
        <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px">
          <el-form-item label="标签名称" prop="tagName">
            <el-input v-model="formData.tagName" placeholder="请输入标签名称" />
          </el-form-item>
          <el-form-item label="标签类型" prop="tagType">
            <el-input v-model="formData.tagType" placeholder="英文标识，如：anime_station" />
          </el-form-item>
          <el-form-item label="所属板块" prop="section">
            <el-select v-model="formData.section" placeholder="请选择" style="width: 100%">
              <el-option label="二次元潮物区" value="anime" />
              <el-option label="生活服务" value="lifestyle" />
              <el-option label="美食" value="food" />
            </el-select>
          </el-form-item>
          <el-form-item label="图标URL" prop="iconUrl">
            <el-input v-model="formData.iconUrl" placeholder="/uploads/icons/xxx.svg" />
          </el-form-item>
          <el-form-item label="跳转类型" prop="linkType">
            <el-select v-model="formData.linkType" placeholder="请选择" style="width: 100%">
              <el-option label="品类页" value="category" />
              <el-option label="小程序页面" value="page" />
              <el-option label="外部链接" value="url" />
            </el-select>
          </el-form-item>
          <el-form-item label="跳转地址" prop="linkUrl">
            <el-input v-model="formData.linkUrl" placeholder="/pages/category/detail?type=anime" />
          </el-form-item>
          <el-form-item label="品类ID">
            <el-input-number v-model="formData.categoryId" :min="0" placeholder="品类ID（可选）" />
          </el-form-item>
          <el-form-item label="关键词">
            <el-input
              v-model="formData.keywords"
              type="textarea"
              :rows="2"
              placeholder="请输入关键词，多个用逗号分隔，例如：美妆,二次元,亲子"
            />
          </el-form-item>
          <el-form-item label="显示权重" prop="sortOrder">
            <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
            <span style="margin-left: 10px; color: #999; font-size: 12px">数字越小越靠前</span>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :value="1">启用</el-radio>
              <el-radio :value="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>

        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'

// 搜索表单
const searchForm = reactive({
  section: '',
  status: null
})

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 分页信息
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新建标签')
const formRef = ref(null)
const submitting = ref(false)

// 表单数据
const formData = reactive({
  id: null,
  tagName: '',
  tagType: '',
  iconUrl: '',
  categoryId: null,
  keywords: '',
  linkType: 'category',
  linkUrl: '',
  sortOrder: 0,
  status: 1,
  section: 'anime'
})

// 表单校验规则
const rules = {
  tagName: [{ required: true, message: '请输入标签名称', trigger: 'blur' }],
  tagType: [{ required: true, message: '请输入标签标识', trigger: 'blur' }],
  section: [{ required: true, message: '请选择所属板块', trigger: 'change' }],
  linkType: [{ required: true, message: '请选择跳转类型', trigger: 'change' }],
  linkUrl: [{ required: true, message: '请输入跳转地址', trigger: 'blur' }]
}

// 加载标签数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      section: searchForm.section || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined
    }
    
    const data = await request.get('/api/theme-tags/list', { params })
    tableData.value = data.records || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('加载主题标签列表失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.section = ''
  searchForm.status = null
  pagination.current = 1
  loadData()
}

// 新建标签
const handleAdd = () => {
  dialogTitle.value = '新建标签'
  resetForm()
  dialogVisible.value = true
}

// 编辑标签
const handleEdit = (row) => {
  dialogTitle.value = '编辑标签'
  Object.assign(formData, {
    id: row.id,
    tagName: row.tagName,
    tagType: row.tagType,
    iconUrl: row.iconUrl,
    categoryId: row.categoryId,
    keywords: row.keywords,
    linkType: row.linkType,
    linkUrl: row.linkUrl,
    sortOrder: row.sortOrder,
    status: row.status,
    section: row.section
  })
  dialogVisible.value = true
}

// 删除标签
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该标签吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/api/theme-tags/${row.id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  })
}

// 状态切换
const handleStatusChange = async (row) => {
  try {
    await request.put(`/api/theme-tags/${row.id}/status?status=${row.status}`)
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('状态更新失败:', error)
    ElMessage.error('状态更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      const method = formData.id ? 'put' : 'post'
      await request[method]('/api/theme-tags', formData)
      ElMessage.success(formData.id ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error('保存失败')
    } finally {
      submitting.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    id: null,
    tagName: '',
    tagType: '',
    iconUrl: '',
    categoryId: null,
    keywords: '',
    linkType: 'category',
    linkUrl: '',
    sortOrder: 0,
    status: 1,
    section: 'anime'
  })
  formRef.value?.clearValidate()
}

// 对话框关闭时重置表单
const handleDialogClose = () => {
  resetForm()
}

// ҳ�����
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.theme-tag-page {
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

.theme-tag-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #303133;
}

.description {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  min-height: 500px;
}
</style>
