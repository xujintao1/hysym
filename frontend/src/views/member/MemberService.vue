<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <div class="header-content">
        <h2>会员服务</h2>
        <p class="header-desc">管理会员专享权益，如洗车、美容等会员服务</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="24" class="stats-row">
      <el-col :span="6" v-for="(stat, index) in statsData" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">{{ stat.label }}</div>
              <div class="stat-value">{{ stat.value }}</div>
            </div>
            <div class="stat-icon" :class="stat.class">
              <el-icon><component :is="stat.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选栏 -->
    <div class="filter-section">
      <div class="filter-left">
        <el-radio-group v-model="searchForm.category" @change="loadData" class="custom-radio-group">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="会员权益">会员权益</el-radio-button>
          <el-radio-button label="洗车洗衣">洗车洗衣</el-radio-button>
        </el-radio-group>
        
        <el-divider direction="vertical" />
        
        <el-select v-model="searchForm.status" placeholder="状态" clearable @change="loadData" style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </div>
      <div class="filter-right">
        <el-input
          v-model="searchForm.keyword"
          placeholder="搜索服务名称"
          prefix-icon="Search"
          clearable
          @input="loadData"
          style="width: 240px"
        />
        <el-button type="primary" @click="handleAdd" :icon="Plus" style="margin-left: 12px">添加服务</el-button>
      </div>
    </div>

    <!-- 服务卡片列表 -->
    <div class="service-grid" v-loading="loading">
      <el-empty v-if="!loading && tableData.length === 0" description="暂无服务数据" />
      
      <div v-else class="grid-container">
        <div v-for="item in tableData" :key="item.id" class="service-card">
          <div class="card-cover">
            <el-image 
              :src="item.coverImage || 'https://placeholder.co/400x200'" 
              fit="cover" 
              class="cover-image"
            >
              <template #error>
                <div class="image-slot">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="card-status">
              <el-tag :type="item.status === 1 ? 'success' : 'info'" effect="dark" size="small">
                {{ item.status === 1 ? '进行中' : '已结束' }}
              </el-tag>
            </div>
            <div class="card-type">
              <el-tag :type="item.serviceType === 'free' ? 'warning' : 'danger'" effect="light" size="small">
                {{ item.serviceType === 'free' ? '免费' : '付费' }}
              </el-tag>
            </div>
          </div>
          
          <div class="card-body">
            <h3 class="service-name" :title="item.name">{{ item.name }}</h3>
            <p class="service-desc" :title="item.description">{{ item.description || '暂无描述' }}</p>
            
            <div class="service-meta">
              <div class="meta-item">
                <el-icon><Folder /></el-icon>
                <span>{{ item.category }}</span>
              </div>
              <div class="meta-item">
                <el-icon><View /></el-icon>
                <span>{{ item.usageCount || 0 }}次使用</span>
              </div>
            </div>
            
            <div class="price-info" v-if="item.serviceType === 'paid'">
              <div class="current-price">¥{{ item.vipPrice }}</div>
              <div class="original-price">¥{{ item.originalPrice }}</div>
            </div>
            <div class="price-info free" v-else>
              <span>会员专享权益</span>
            </div>
          </div>
          
          <div class="card-footer">
            <div class="footer-left">
              <el-switch 
                v-model="item.status" 
                :active-value="1" 
                :inactive-value="0"
                size="small"
                @change="handleStatusChange(item)"
              />
            </div>
            <div class="footer-right">
              <el-button link type="primary" @click="handleEdit(item)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(item)">删除</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[12, 24, 48]"
        layout="total, prev, pager, next, sizes"
        @size-change="loadData"
        @current-change="loadData"
        background
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="isEdit ? '编辑服务' : '新增服务'" 
      width="600px"
      @close="resetForm"
      destroy-on-close
      class="custom-dialog"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px" class="service-form">
        <el-form-item label="服务名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入服务名称" maxlength="50" show-word-limit />
        </el-form-item>
        
        <el-form-item label="服务分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="会员权益" value="会员权益" />
            <el-option label="洗车洗衣" value="洗车洗衣" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="封面图片" prop="coverImage">
          <div class="image-upload-container">
            <el-upload
              class="cover-uploader"
              action="/api/upload/image"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <div v-if="form.coverImage" class="image-preview">
                <el-image :src="form.coverImage" fit="cover" style="width: 200px; height: 120px; border-radius: 8px;" />
                <div class="image-mask">
                  <el-icon><Upload /></el-icon>
                  <span>更换图片</span>
                </div>
              </div>
              <div v-else class="upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <span>点击上传封面</span>
              </div>
            </el-upload>
            <div class="upload-tip">支持 jpg、png 格式，建议尺寸 400x200</div>
          </div>
        </el-form-item>
        
        <el-form-item label="服务描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3"
            placeholder="简要描述该服务的内容和权益..."
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="服务类型" prop="serviceType">
              <el-radio-group v-model="form.serviceType">
                <el-radio value="free">免费</el-radio>
                <el-radio value="paid">付费</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序权重">
              <el-input-number v-model="form.sortOrder" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <div v-if="form.serviceType === 'paid'" class="price-group">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="原价">
                <el-input-number v-model="form.originalPrice" :min="0" :precision="2" :step="1" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="会员价">
                <el-input-number v-model="form.vipPrice" :min="0" :precision="2" :step="1" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
        </div>
        
        <el-divider content-position="left">服务设置</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="服务地点">
              <el-input v-model="form.serviceLocation" placeholder="如：一楼服务台" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="服务时间">
              <el-input v-model="form.serviceTime" placeholder="如：09:00-21:00" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="预约设置">
          <div class="booking-setting">
            <el-switch v-model="form.bookingRequired" :active-value="1" :inactive-value="0" active-text="需要预约" />
            <el-input 
              v-if="form.bookingRequired === 1" 
              v-model="form.bookingPhone" 
              placeholder="请输入预约电话" 
              style="width: 200px; margin-left: 20px;"
            />
          </div>
        </el-form-item>
        
        <el-form-item label="服务状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="立即启用" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" size="large">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading" size="large">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Tools, Present, Check, TrendCharts, Wallet, Upload, Plus } from '@element-plus/icons-vue'
import request from '@/api/request'

// 上传请求头
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

// 上传前检查
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

// 上传成功
const handleUploadSuccess = (response) => {
  if (response.code === 200 && response.data) {
    form.coverImage = response.data.url || response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 上传失败
const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  category: '',
  status: '',
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 12,
  total: 0
})

const form = reactive({
  id: null,
  name: '',
  description: '',
  coverImage: '',
  category: '会员权益',
  serviceType: 'free',
  originalPrice: 0,
  vipPrice: 0,
  serviceLocation: '',
  serviceTime: '',
  bookingRequired: 0,
  bookingPhone: '',
  sortOrder: 0,
  status: 1
})

const formRules = {
  name: [{ required: true, message: '请输入服务名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择服务分类', trigger: 'change' }],
  serviceType: [{ required: true, message: '请选择服务类型', trigger: 'change' }]
}

// 统计数据
const statsData = computed(() => [
  { 
    label: '总服务数', 
    value: tableData.value.length, 
    icon: 'Present',
    class: 'icon-blue'
  },
  { 
    label: '启用中', 
    value: tableData.value.filter(item => item.status === 1).length,
    icon: 'Check',
    class: 'icon-green'
  },
  { 
    label: '总使用次数', 
    value: tableData.value.reduce((sum, item) => sum + (item.usageCount || 0), 0),
    icon: 'TrendCharts',
    class: 'icon-orange'
  },
  { 
    label: '免费权益', 
    value: tableData.value.filter(item => item.serviceType === 'free').length,
    icon: 'Wallet',
    class: 'icon-purple'
  }
])

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      category: searchForm.category || undefined,
      status: searchForm.status !== '' ? searchForm.status : undefined,
      keyword: searchForm.keyword || undefined
    }
    
    const data = await request.get('/api/member-service/list', { params })
    tableData.value = data.records || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该服务吗？', '提示', { 
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await request.delete(`/api/member-service/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleStatusChange = async (row) => {
  try {
    await request.put(
      `/api/member-service/${row.id}/status`,
      null,
      { params: { status: row.status } }
    )
    ElMessage.success('状态更新成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    console.error('状态更新失败:', error)
    ElMessage.error('状态更新失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      const url = isEdit.value 
        ? `/api/member-service/${form.id}`
        : '/api/member-service'
      
      const method = isEdit.value ? 'put' : 'post'
      await request[method](url, form)
      
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    description: '',
    coverImage: '',
    category: '会员权益',
    serviceType: 'free',
    originalPrice: 0,
    vipPrice: 0,
    serviceLocation: '',
    serviceTime: '',
    bookingRequired: 0,
    bookingPhone: '',
    sortOrder: 0,
    status: 1
  })
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.member-service-page {
  padding: 24px;
  background-color: #f6f8fa;
  min-height: calc(100vh - 60px);
}

/* ͷ����ʽ */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  background: #fff;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.02);
}

.title-icon-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: #eef2ff;
  border-radius: 8px;
  color: #4f46e5;
  margin-right: 12px;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
  display: flex;
  align-items: center;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #6b7280;
  padding-left: 44px;
}

.add-btn {
  box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.2);
}

/* ͳ�ƿ�Ƭ */
.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  border: none;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.02);
  transition: transform 0.3s ease;
  height: 100%;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #111827;
  line-height: 1;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.icon-blue { background: #eef2ff; color: #4f46e5; }
.icon-green { background: #ecfdf5; color: #059669; }
.icon-orange { background: #fff7ed; color: #ea580c; }
.icon-purple { background: #f3e8ff; color: #7c3aed; }

/* ɸѡ�� */
.filter-section {
  background: #fff;
  padding: 16px 24px;
  border-radius: 16px;
  margin-bottom: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.02);
}

.filter-left {
  display: flex;
  align-items: center;
  gap: 24px;
}

/* ����Ƭ���� */
.grid-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.service-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  border: 1px solid #f3f4f6;
  display: flex;
  flex-direction: column;
}

.service-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px -8px rgba(0, 0, 0, 0.08);
  border-color: #e5e7eb;
}

.card-cover {
  position: relative;
  height: 160px;
  background: #f9fafb;
}

.cover-image {
  width: 100%;
  height: 100%;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f3f4f6;
  color: #9ca3af;
  font-size: 32px;
}

.card-status {
  position: absolute;
  top: 12px;
  left: 12px;
}

.card-type {
  position: absolute;
  top: 12px;
  right: 12px;
}

.card-body {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.service-name {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #111827;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.service-desc {
  margin: 0 0 16px 0;
  font-size: 14px;
  color: #6b7280;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 42px;
}

.service-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 12px;
  color: #9ca3af;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.price-info {
  margin-top: auto;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.current-price {
  font-size: 18px;
  font-weight: 600;
  color: #ef4444;
}

.original-price {
  font-size: 12px;
  color: #9ca3af;
  text-decoration: line-through;
}

.price-info.free {
  color: #059669;
  font-weight: 500;
}

.card-footer {
  padding: 12px 16px;
  border-top: 1px solid #f3f4f6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fcfcfc;
}

.footer-right .el-button {
  padding: 4px 8px;
  height: auto;
}

.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

/* 上传组件样式 */
.image-upload-container {
  width: 100%;
}

.cover-uploader {
  display: block;
}

.upload-placeholder {
  width: 200px;
  height: 120px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafafa;
}

.upload-placeholder:hover {
  border-color: #409eff;
  background: #f5f7fa;
}

.upload-placeholder .upload-icon {
  font-size: 32px;
  color: #c0c4cc;
  margin-bottom: 8px;
}

.upload-placeholder span {
  font-size: 12px;
  color: #909399;
}

.image-preview {
  position: relative;
  width: 200px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.image-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  color: #fff;
}

.image-preview:hover .image-mask {
  opacity: 1;
}

.image-mask .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.price-group {
  background: #f9fafb;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 18px;
}

.booking-setting {
  display: flex;
  align-items: center;
}
</style>
