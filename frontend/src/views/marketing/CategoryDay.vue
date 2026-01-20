<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>品类日管理</h2>
      <p class="header-desc">管理品类专场活动，推送品类优惠</p>
    </div>

    <!-- 统计面板 -->
    <div class="stats-panel">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalActivities || 0 }}</div>
              <div class="stat-label">活动数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">¥{{ formatNumber(stats.totalSales) || 0 }}</div>
              <div class="stat-label">累计销售额</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon><View /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(stats.totalViews) || 0 }}</div>
              <div class="stat-label">累计浏览量</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(stats.totalOrders) || 0 }}</div>
              <div class="stat-label">总订单数</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-card>
      <div class="actions-section">
        <el-button type="primary" @click="handleAdd" icon="Plus">新建品类日</el-button>
        <el-button @click="handleExport" icon="Download">导出数据</el-button>
        <el-button @click="loadStats" icon="Refresh">刷新统计</el-button>
        <el-button 
          v-if="selectedRows.length > 0" 
          type="danger" 
          @click="handleBatchDelete" 
          icon="Delete">
          批量删除 ({{ selectedRows.length }})
        </el-button>
      </div>

      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-input v-model="searchForm.activityName" placeholder="活动名称" clearable />
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.status" placeholder="状态" clearable>
              <el-option label="全部" :value="null" />
              <el-option label="进行中" :value="1" />
              <el-option label="已结束" :value="0" />
              <el-option label="未开始" :value="2" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="searchForm.categoryId" placeholder="品类" clearable>
              <el-option label="全部品类" :value="null" />
              <el-option 
                v-for="cat in categories" 
                :key="cat.id"
                :label="cat.name" 
                :value="cat.id">
              </el-option>
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              size="default"
              style="width: 100%;">
            </el-date-picker>
          </el-col>
          <el-col :span="5">
            <el-button type="primary" @click="handleSearch" icon="Search">搜索</el-button>
            <el-button @click="handleReset" icon="Refresh">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <el-table v-loading="loading" :data="tableData" stripe @selection-change="handleSelectionChange" >
        <el-table-column type="selection" width="55" ></el-table-column>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="Banner图" width="120" >
          <template #default="{ row }">
            <el-image 
              v-if="row.bannerImage" 
              :src="row.bannerImage" 
              fit="cover" 
              style="width: 100px; height: 60px; border-radius: 4px;"
              :preview-src-list="[row.bannerImage]"
            />
          </template>
        </el-table-column>
        <el-table-column prop="activityName" label="活动名称" min-width="150" />
        <el-table-column prop="categoryName" label="品类" width="120" >
          <template #default="{ row }">
            <el-tag type="info">{{ row.categoryName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="活动描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="viewCount" label="浏览量" width="100" >
          <template #default="{ row }">
            <span style="color: #67c23a;">{{ row.viewCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)" icon="Edit">编辑</el-button>
            <el-button type="info" size="small" @click="handleManageProducts(row)" icon="List">商品</el-button>
            <el-button 
              v-if="row.status !== 1" 
              type="success" 
              size="small" 
              @click="handleUpdateStatus(row, 1)" 
              icon="VideoPlay"
            >启动</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)" icon="Delete">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑品类日' : '新建品类日'" width="700px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px">
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="form.activityName" placeholder="如：美妆节-超值专场" maxlength="100" />
        </el-form-item>
        
        <el-form-item label="品类ID" prop="categoryId">
          <el-input-number v-model="form.categoryId" :min="1" style="width: 100%;" />
          <span style="color: #999; font-size: 12px;">提示：61-美妆, 84-运动, 65-女装, 90-家电, 95-母婴</span>
        </el-form-item>
        
        <el-form-item label="品类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="如：美妆专场" maxlength="50" />
        </el-form-item>
        
        <el-form-item label="Banner图片" prop="bannerImage">
          <el-input v-model="form.bannerImage" placeholder="/uploads/category-day/xxx.jpg">
            <template #append>
              <el-button icon="Upload">上传</el-button>
            </template>
          </el-input>
          <el-image 
            v-if="form.bannerImage" 
            :src="form.bannerImage" 
            style="width: 400px; height: 200px; margin-top: 10px;"
            fit="cover"
          />
        </el-form-item>
        
        <el-form-item label="活动描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3"
            placeholder="如：美妆节专场5折起，限时抢购" 
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="活动时间">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-date-picker 
                v-model="form.startTime" 
                type="datetime" 
                placeholder="开始时间" 
                format="YYYY-MM-DD HH:mm:ss" 
                value-format="YYYY-MM-DD HH:mm:ss" 
                style="width: 100%;" 
              />
            </el-col>
            <el-col :span="12">
              <el-date-picker 
                v-model="form.endTime" 
                type="datetime" 
                placeholder="结束时间" 
                format="YYYY-MM-DD HH:mm:ss" 
                value-format="YYYY-MM-DD HH:mm:ss" 
                style="width: 100%;" 
              />
            </el-col>
          </el-row>
        </el-form-item>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%;" />
          <span style="color: #999; font-size: 12px;">数字越小排名越靠前</span>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="2">未开始</el-radio>
            <el-radio :value="1">进行中</el-radio>
            <el-radio :value="0">已结束</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 商品管理对话框 -->
    <el-dialog v-model="productDialogVisible" title="管理商品" width="1200px">
      <div style="margin-bottom: 20px;">
        <el-button type="primary" @click="showProductSelector = true" icon="Plus">选择商品</el-button>
        <el-button @click="handleAddProduct" icon="Edit">手动添加</el-button>
        <el-button 
          v-if="selectedProducts.length > 0" 
          type="danger" 
          @click="handleBatchDeleteProducts" 
          icon="Delete">
          批量删除 ({{ selectedProducts.length }})
        </el-button>
      </div>

      <el-table :data="productList" stripe @selection-change="handleProductSelectionChange" >
        <el-table-column type="selection" width="55" ></el-table-column>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="商品图片" width="100" >
          <template #default="{ row }">
            <el-image 
              v-if="row.productImage" 
              :src="row.productImage" 
              fit="cover" 
              style="width: 60px; height: 60px;"
            />
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column label="价格" width="180" >
          <template #default="{ row }">
            <div>
              <span style="color: #f56c6c; font-weight: bold;">¥{{ row.promotionPrice }}</span>
              <span style="text-decoration: line-through; color: #999; margin-left: 8px; font-size: 12px;">¥{{ row.originalPrice }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="soldCount" label="已售" width="80" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="80" >
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right" >
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEditProduct(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeleteProduct(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 商品添加/编辑对话框 -->
    <el-dialog v-model="productFormVisible" :title="isEditProduct ? '编辑商品' : '添加商品'" width="600px">
      <el-form ref="productFormRef" :model="productForm" label-width="100px">
        <el-form-item label="商品ID" prop="productId">
          <el-input-number v-model="productForm.productId" :min="1" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="productForm.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品图片" prop="productImage">
          <el-input v-model="productForm.productImage" placeholder="/uploads/products/xxx.jpg" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="productForm.originalPrice" :min="0.01" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="促销价" prop="promotionPrice">
          <el-input-number v-model="productForm.promotionPrice" :min="0.01" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="productForm.stock" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="productForm.sortOrder" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="productForm.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="productFormVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitProduct">确定</el-button>
      </template>
    </el-dialog>

    <!-- 商品选择器 -->
    <ProductSelector 
      v-model="showProductSelector" 
      @confirm="handleProductsSelected" 
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DataAnalysis, Money, View, ShoppingCart } from '@element-plus/icons-vue'
import ProductSelector from '@/components/ProductSelector.vue'
import request from '@/api/request'

const API_BASE = '/api'
 
// 基础状态
const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const productDialogVisible = ref(false)
const productFormVisible = ref(false)
const isEditProduct = ref(false)
const productList = ref([])
const currentActivityId = ref(null)
const selectedRows = ref([])
const selectedProducts = ref([])
const showProductSelector = ref(false)

// 统计数据
const stats = reactive({
  totalActivities: 0,
  totalSales: 0,
  totalViews: 0,
  totalOrders: 0
})

// 品类列表
const categories = ref([])

// 搜索条件
const searchForm = reactive({
  activityName: '',
  status: null,
  categoryId: null,
  dateRange: null
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 活动表单
const form = reactive({
  id: null,
  activityName: '',
  categoryId: null,
  categoryName: '',
  bannerImage: '',
  description: '',
  startTime: '',
  endTime: '',
  status: 2,
  sortOrder: 0
})

// 商品表单
const productForm = reactive({
  id: null,
  productId: null,
  productName: '',
  productImage: '',
  originalPrice: null,
  promotionPrice: null,
  stock: 0,
  sortOrder: 0,
  status: 1
})
 
// 表单校验规则
const formRules = {
  activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请输入品类ID', trigger: 'blur' }],
  categoryName: [{ required: true, message: '请输入品类名称', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

// 加载统计数据
const loadStats = async () => {
  try {
    const data = await request.get(`${API_BASE}/category-day/stats`)
    Object.assign(stats, data || {})
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载品类列表
const loadCategories = async () => {
  try {
    const data = await request.get(`${API_BASE}/product-categories/list`, { 
      params: { size: 100 } 
    })
    categories.value = data.records || []
  } catch (error) {
    console.error('加载品类列表失败:', error)
  }
}

// 加载活动列表
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }

    // 处理时间范围
    if (params.dateRange && params.dateRange.length === 2) {
      params.startTime = params.dateRange[0]
      params.endTime = params.dateRange[1]
      delete params.dateRange
    }

    const data = await request.get(`${API_BASE}/category-day/list`, { params })
    tableData.value = data.records || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('加载活动列表失败:', error)
    ElMessage.error('加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.activityName = ''
  searchForm.status = null
  searchForm.categoryId = null
  searchForm.dateRange = null
  pagination.current = 1
  loadData()
}

// 勾选行变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 批量删除活动
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要删除的活动')
    return
  }

  ElMessageBox.confirm(`确定删除选中的 ${selectedRows.value.length} 个活动？删除后将同时移除关联商品。`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const deletePromises = selectedRows.value.map(row => 
        request.delete(`${API_BASE}/category-day/${row.id}`)
      )

      await Promise.all(deletePromises)
      ElMessage.success('批量删除成功')
      loadData()
      loadStats()
    } catch (error) {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

// 导出数据
const handleExport = async () => {
  if (tableData.value.length === 0) {
    ElMessage.warning('没有数据可导出')
    return
  }
  
  try {
    ElMessage.info('正在导出数据...')
    
    // 构建CSV内容
    const headers = ['ID', '活动名称', '品类', '活动描述', '浏览量', '开始时间', '结束时间', '状态']
    const rows = tableData.value.map(row => [
      row.id,
      row.activityName,
      row.categoryName,
      row.description || '',
      row.viewCount || 0,
      row.startTime,
      row.endTime,
      getStatusText(row.status)
    ])
    
    // 生成CSV
    const csvContent = [
      headers.join(','),
      ...rows.map(row => row.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(','))
    ].join('\n')
    
    // 添加BOM以支持中文
    const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `品类日活动_${new Date().toISOString().slice(0, 10)}.csv`
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请重试')
  }
}

// 格式化数字展示
const formatNumber = (num) => {
  if (!num) return 0
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  return num.toLocaleString()
}

// 新建活动
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    activityName: '',
    categoryId: null,
    categoryName: '',
    bannerImage: '',
    description: '',
    startTime: '',
    endTime: '',
    status: 2,
    sortOrder: 0
  })
  dialogVisible.value = true
}

// 编辑活动
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 提交活动表单
const handleSubmit = async () => {
  submitting.value = true
  try {
    const url = isEdit.value ? `${API_BASE}/category-day` : `${API_BASE}/category-day`
    const method = isEdit.value ? 'put' : 'post'

    await request[method](url, form)
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    loadData()
    loadStats()
  } catch (error) {
    console.error('保存活动失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 删除活动
const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该品类日活动？删除后将同时移除关联商品。', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`${API_BASE}/category-day/${row.id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 更新活动状态
const handleUpdateStatus = async (row, status) => {
  try {
    await request.put(`${API_BASE}/category-day/${row.id}/status?status=${status}`)
    ElMessage.success('状态更新成功')
    loadData()
  } catch (error) {
    console.error('状态更新失败:', error)
    ElMessage.error('状态更新失败')
  }
}

// 管理活动商品
const handleManageProducts = async (row) => {
  currentActivityId.value = row.id
  productDialogVisible.value = true

  try {
    const data = await request.get(`${API_BASE}/category-day/${row.id}/products`)
    productList.value = data || []
  } catch (error) {
    console.error('加载活动商品失败:', error)
    ElMessage.error('加载活动商品失败')
  }
}

// 新增商品
const handleAddProduct = () => {
  isEditProduct.value = false
  Object.assign(productForm, {
    id: null,
    productId: null,
    productName: '',
    productImage: '',
    originalPrice: null,
    promotionPrice: null,
    stock: 0,
    sortOrder: 0,
    status: 1
  })
  productFormVisible.value = true
}

// 编辑商品
const handleEditProduct = (row) => {
  isEditProduct.value = true
  Object.assign(productForm, { ...row })
  productFormVisible.value = true
}

// 提交商品表单
const handleSubmitProduct = async () => {
  try {
    if (isEditProduct.value) {
      // 更新
      await request.put(`${API_BASE}/category-day/products/${productForm.id}`, productForm)
      ElMessage.success('更新成功')
    } else {
      // 新增
      await request.post(`${API_BASE}/category-day/${currentActivityId.value}/products`, [productForm])
      ElMessage.success('添加成功')
    }
    productFormVisible.value = false
    handleManageProducts({ id: currentActivityId.value })
  } catch (error) {
    console.error('保存商品失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  }
}

// 删除单个商品
const handleDeleteProduct = (row) => {
  ElMessageBox.confirm('确定删除该商品吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`${API_BASE}/category-day/products/${row.id}`)
      ElMessage.success('删除成功')
      handleManageProducts({ id: currentActivityId.value })
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 商品多选变化
const handleProductSelectionChange = (selection) => {
  selectedProducts.value = selection
}

// 批量删除商品
const handleBatchDeleteProducts = () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }

  ElMessageBox.confirm(`确定删除选中的 ${selectedProducts.value.length} 个商品吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const deletePromises = selectedProducts.value.map(product => 
        request.delete(`${API_BASE}/category-day/products/${product.id}`)
      )

      await Promise.all(deletePromises)
      ElMessage.success('批量删除成功')
      handleManageProducts({ id: currentActivityId.value })
    } catch (error) {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

// 商品选择器确认
const handleProductsSelected = async (products) => {
  if (!currentActivityId.value || !products.length) return

  try {
    const addData = products.map(product => ({
      categoryDayId: currentActivityId.value,
      productId: product.id,
      productName: product.name || product.productName,
      productImage: product.mainImage || product.productImage,
      originalPrice: product.originalPrice || product.price,
      promotionPrice: (product.price * 0.8).toFixed(2), // 默认8折
      stock: 100, // 默认库存100
      sortOrder: 0,
      status: 1
    }))

    await request.post(`${API_BASE}/category-day/${currentActivityId.value}/products`, addData)
    ElMessage.success('添加商品成功')
    handleManageProducts({ id: currentActivityId.value })
  } catch (error) {
    console.error('添加商品失败:', error)
    ElMessage.error('添加商品失败')
  }
}

// 状态文案映射
const getStatusText = (status) => {
  const map = { 0: '已结束', 1: '进行中', 2: '未开始' }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}

// 初始化
onMounted(() => {
  loadData()
  loadStats()
  loadCategories()
})
</script>

<style scoped>
.category-day-page {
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

.category-day-page-inner {
  padding: 20px;
}
/* 统计面板样式 */
.stats-panel {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.stat-icon .el-icon {
  font-size: 24px;
  color: #fff;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.actions-section {
  margin-bottom: 20px;
}

.search-section {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
/* 表格样式优化 */
.el-table {
  border-radius: 8px;
  overflow: hidden;
}

.el-image {
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.el-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>
