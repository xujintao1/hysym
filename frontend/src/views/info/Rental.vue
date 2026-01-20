<template>
  <div class="rental-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>招租管理</h2>
      <p class="header-desc">管理商贸城招商合作信息</p>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总招租数</div>
              <div class="metric-value">{{ statistics.total || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%)">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已上架</div>
              <div class="metric-value success">{{ statistics.online || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #bdc3c7 0%, #2c3e50 100%)">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">已下架</div>
              <div class="metric-value info">{{ statistics.offline || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card" shadow="hover">
          <div class="metric-content">
            <div class="metric-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon><View /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-label">总浏览量</div>
              <div class="metric-value warning">{{ statistics.views || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选区域 -->
    <el-card class="filter-card" shadow="hover">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="已上架" :value="1" />
            <el-option label="已下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.rentalType" placeholder="全部类型" clearable>
            <el-option label="商铺" value="商铺" />
            <el-option label="柜台" value="柜台" />
            <el-option label="仓库" value="仓库" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="标题/地址" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            发布招租
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="rentalType" label="类型" width="80" align="center" />
        <el-table-column prop="floor" label="楼层" width="80" align="center" />
        <el-table-column label="面积" width="100" align="center">
          <template #default="{ row }">
            {{ row.area ? row.area + '㎡' : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="租金" min-width="120">
          <template #default="{ row }">
            <span v-if="row.price" class="price-text">¥{{ row.price }}/{{ row.priceUnit }}</span>
            <span v-else>面议</span>
          </template>
        </el-table-column>
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="70" align="center" />
        <el-table-column label="发布时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleView(row)">查看</el-button>
            <el-button type="warning" size="small" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 1" type="info" size="small" link @click="handleStatus(row, 0)">下架</el-button>
            <el-button v-else type="success" size="small" link @click="handleStatus(row, 1)">上架</el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑招租' : '发布招租'" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="类型" prop="rentalType">
              <el-select v-model="form.rentalType" placeholder="请选择类型" style="width: 100%">
                <el-option label="商铺" value="商铺" />
                <el-option label="柜台" value="柜台" />
                <el-option label="仓库" value="仓库" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="楼层">
              <el-input v-model="form.floor" placeholder="如：1楼、B1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="面积(㎡)">
              <el-input-number v-model="form.area" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="租金">
              <el-input v-model="form.price" placeholder="租金金额">
                <template #append>
                  <el-select v-model="form.priceUnit" style="width: 80px">
                    <el-option label="月" value="月" />
                    <el-option label="年" value="年" />
                  </el-select>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="具体位置">
          <el-input v-model="form.address" placeholder="请输入具体位置" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="form.contactName" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="配套设施">
          <el-input v-model="form.facilities" placeholder="如：水电、空调、网络等" />
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入详细描述" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            v-model:file-list="imageList"
            action="/api/upload/image"
            list-type="picture-card"
            :limit="6"
            :headers="uploadHeaders"
            :before-upload="beforeUpload"
            :on-success="handleUploadSuccess"
            :on-remove="handleUploadRemove"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="form-tip">最多上传6张图片，支持jpg/png格式，单张不超2MB</div>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
          <span class="form-tip">数值越大越靠前</span>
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, OfficeBuilding, CircleCheck, CircleClose, View } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

// 搜索表单
const searchForm = reactive({
  status: null,
  rentalType: '',
  keyword: ''
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const statistics = ref({})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const imageList = ref([])

// 表单数据
const form = reactive({
  id: null,
  title: '',
  rentalType: '商铺',
  floor: '',
  area: null,
  price: '',
  priceUnit: '月',
  address: '',
  contactName: '',
  contactPhone: '',
  facilities: '',
  description: '',
  images: '',
  sortOrder: 0
})

// 表单校验
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  rentalType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    const res = await request.get('/api/admin/rental', { params })
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

// 加载统计
const loadStatistics = async () => {
  try {
    const res = await request.get('/api/admin/rental/statistics')
    if (res) {
      statistics.value = res
    }
  } catch (error) {
    statistics.value = { total: 0, online: 0, offline: 0, views: 0 }
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadData()
}

// 重置
const resetSearch = () => {
  searchForm.status = null
  searchForm.rentalType = ''
  searchForm.keyword = ''
  handleSearch()
}

// 查看详情 - 跳转到详情页
const handleView = (row) => {
  router.push(`/info/rental/detail/${row.id}`)
}

// 新增 - 跳转到编辑页
const handleAdd = () => {
  router.push('/info/rental/edit')
}

// 编辑 - 跳转到编辑页
const handleEdit = (row) => {
  router.push(`/info/rental/edit/${row.id}`)
  // 处理图片
  if (row.images) {
    try {
      const imgs = JSON.parse(row.images)
      imageList.value = imgs.map((url, index) => ({
        name: `image_${index}`,
        url: url
      }))
    } catch {
      imageList.value = []
    }
  } else {
    imageList.value = []
  }
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  form.id = null
  form.title = ''
  form.rentalType = '商铺'
  form.floor = ''
  form.area = null
  form.price = ''
  form.priceUnit = '月'
  form.address = ''
  form.contactName = ''
  form.contactPhone = ''
  form.facilities = ''
  form.description = ''
  form.images = ''
  form.sortOrder = 0
  imageList.value = []
}

// 上传请求头
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

// 上传前验证
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB!')
    return false
  }
  return true
}

// 上传成功
const handleUploadSuccess = (response, file, fileList) => {
  console.log('✅ 上传成功回调:', response, file, fileList)
  if (response.code === 200) {
    // ✅ 上传成功后手动更新列表
    imageList.value = fileList
    updateImages()
  }
}

// 移除图片
const handleUploadRemove = (file, fileList) => {
  console.log('🗑️ 删除图片回调:', file, fileList)
  imageList.value = fileList
  updateImages()
}

// 更新图片JSON
const updateImages = () => {
  console.log('📦 当前imageList:', imageList.value)
  const urls = imageList.value.map(item => {
    // ✅ 修复：优先从response获取服务器返回的URL，避免使用blob临时URL
    if (item.response?.data?.url) return item.response.data.url  // 新上传的，从响应获取
    if (item.url && !item.url.startsWith('blob:')) return item.url  // 已有的，但排除blob
    console.warn('⚠️ 无法获取有效URL:', item)
    return null
  })
  form.images = JSON.stringify(urls.filter(Boolean))
  console.log('📸 更新图片列表:', form.images)
}

// 提交
const handleSubmit = async () => {
  await formRef.value.validate()
  updateImages()
  
  try {
    if (isEdit.value) {
      await request.put(`/api/admin/rental/${form.id}`, form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/api/admin/rental', form)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 上下架
const handleStatus = async (row, status) => {
  try {
    await request.put(`/api/admin/rental/${row.id}/status`, null, {
      params: { status }
    })
    ElMessage.success(status === 1 ? '上架成功' : '下架成功')
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该招租信息吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/api/admin/rental/${row.id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  loadData()
  loadStatistics()
})
</script>

<style scoped>
.rental-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 120px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #2c3e50;
  font-weight: 600;
}

.header-desc {
  margin: 0;
  font-size: 14px;
  color: #6c757d;
}

.header-actions {
  display: flex;
  gap: 12px;
}

/* 指标卡片 */
.metrics-row {
  margin-bottom: 20px;
}

.metric-card {
  border-radius: 12px;
  transition: all 0.3s;
  border: none;
}

.metric-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.metric-content {
  display: flex;
  gap: 16px;
}

.metric-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.metric-icon .el-icon {
  font-size: 32px;
  color: white;
}

.metric-info {
  flex: 1;
}

.metric-label {
  font-size: 14px;
  color: #6c757d;
  margin-bottom: 8px;
}

.metric-value {
  font-size: 28px;
  font-weight: bold;
  color: #2c3e50;
}

.metric-value.success { color: #67c23a; }
.metric-value.info { color: #909399; }
.metric-value.warning { color: #e6a23c; }

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
}

/* 表格卡片 */
.table-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
}

.price-text {
  color: #f56c6c;
  font-weight: 500;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.form-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}
</style>
