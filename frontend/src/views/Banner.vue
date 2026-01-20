<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <h2>轮播图管理</h2>
      <p class="header-desc">管理小程序首页轮播图，支持新建、编辑、排序等操作</p>
    </div>

    <el-card class="admin-table-card" shadow="hover">
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-select
              v-model="searchForm.scopeType"
              placeholder="适用范围"
              clearable
            >
              <el-option label="全局轮播图" value="global" />
              <el-option label="店铺专属" value="shop" />
            </el-select>
          </el-col>
          <el-col :span="5">
            <el-select
              v-model="searchForm.shopId"
              placeholder="选择店铺"
              clearable
              filterable
            >
              <el-option
                v-for="shop in shopList"
                :key="shop.id"
                :label="`${shop.shopName} - ${shop.address || ''}`"
                :value="shop.id"
              >
                <div style="display: flex; justify-content: space-between; align-items: center;">
                  <span>{{ shop.shopName }}</span>
                  <span style="color: #909399; font-size: 12px;">{{ shop.address }}</span>
                </div>
              </el-option>
            </el-select>
          </el-col>
          <el-col :span="5">
            <el-input
              v-model="searchForm.title"
              placeholder="请输入轮播图标题"
              clearable
            />
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="searchForm.status"
              placeholder="状态"
              clearable
            >
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-col>
          <el-col :span="5">
            <el-button type="primary" @click="handleSearch" icon="Search">
              搜索
            </el-button>
            <el-button @click="handleReset" icon="Refresh">
              重置
            </el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 操作按钮 -->
      <div class="actions-section">
        <el-button type="primary" @click="handleAdd" icon="Plus">
          新建轮播图
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
        border
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="轮播图" width="120" >
          <template #default="{ row }">
            <el-image
              :src="row.imageUrl"
              fit="cover"
              style="width: 80px; height: 40px; border-radius: 4px;"
              :preview-src-list="[row.imageUrl]"
              :z-index="3000"
              preview-teleported
              hide-on-click-modal
            />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="150" />
        <el-table-column label="适用范围" width="120" >
          <template #default="{ row }">
            <el-tag v-if="row.linkType === 6" type="danger">活动专属</el-tag>
            <el-tag v-else-if="row.shopId" type="primary">{{ row.shopName || '店铺专属' }}</el-tag>
            <el-tag v-else type="success">全局</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="跳转类型" width="120" >
          <template #default="{ row }">
            <el-tag v-if="row.linkType === 4" type="primary">小程序</el-tag>
            <el-tag v-else-if="row.linkType === 2" type="success">商品</el-tag>
            <el-tag v-else-if="row.linkType === 3" type="warning">分类</el-tag>
            <el-tag v-else-if="row.linkType === 5" type="primary">店铺</el-tag>
            <el-tag v-else-if="row.linkType === 6" type="danger">活动</el-tag>
            <el-tag v-else-if="row.linkType === 1">外链</el-tag>
            <el-tag v-else type="info">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="跳转目标" min-width="150" show-overflow-tooltip >
          <template #default="{ row }">
            <span v-if="row.linkType === 1 || row.linkType === 4">{{ row.linkUrl }}</span>
            <span v-else-if="row.linkType === 2">{{ row.targetName || getTargetName(row, 'product') }}</span>
            <span v-else-if="row.linkType === 3">{{ row.targetName || getTargetName(row, 'category') }}</span>
            <span v-else-if="row.linkType === 5">{{ row.targetName || getTargetName(row, 'shop') }}</span>
            <span v-else-if="row.linkType === 6">{{ row.targetName || getTargetName(row, 'activity') }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="() => handleToggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="操作" width="160" fixed="right" >
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" link type="primary" @click="handleView(row)">查看</el-button>
              <el-button size="small" link type="info" @click="handleEdit(row)">编辑</el-button>
              <el-button size="small" link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新建/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑轮播图' : '新建轮播图'"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="110px"
      >
        <el-form-item label="适用范围" prop="scopeType">
          <el-radio-group v-model="form.scopeType" @change="handleScopeTypeChange">
            <el-radio value="global">全局轮播图</el-radio>
            <el-radio value="shop">店铺专属</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="form.scopeType === 'shop'" label="选择店铺" prop="shopId">
          <el-select v-model="form.shopId" placeholder="请选择店铺" style="width: 100%" filterable>
            <el-option
              v-for="shop in shopList"
              :key="shop.id"
              :label="`${shop.shopName} - ${shop.address || ''}`"
              :value="shop.id"
            >
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span>{{ shop.shopName }}</span>
                <span style="color: #909399; font-size: 12px;">{{ shop.address }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="轮播图标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入轮播图标题" />
        </el-form-item>
        
        <el-form-item label="轮播图片" prop="imageUrl">
          <ImageUpload 
            v-model="form.imageUrl" 
            :tip="'建议尺寸：750x400px，支持jpg、png格式，大小不超2MB'"
          />
        </el-form-item>
        
        <el-form-item label="跳转类型" prop="linkType">
          <el-radio-group v-model="form.linkType">
            <el-radio value="miniprogram">小程序页面</el-radio>
            <el-radio value="product">商品详情</el-radio>
            <el-radio value="category">商品分类</el-radio>
            <el-radio value="shop">店铺详情</el-radio>
            <el-radio value="url">外部链接</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <!-- 小程序页面选择 -->
        <el-form-item v-if="form.linkType === 'miniprogram'" label="页面路径" prop="linkUrl">
          <el-select v-model="form.linkUrl" placeholder="请选择页面路径" style="width: 100%;" filterable allow-create>
            <el-option-group label="🏠 首页相关">
              <el-option label="首页" value="/pages/index/index" />
              <el-option label="搜索页面" value="/pages/search/index" />
            </el-option-group>
            <el-option-group label="🎉 营销相关">
              <el-option label="领券中心" value="/pages/coupon-center/index" />
              <el-option label="拼团活动" value="/pages/group-buying/index" />
              <el-option label="会员服务" value="/pages/member-service/index" />
              <el-option label="限时特价" value="/pages/flash-sale/index" />
            </el-option-group>
            <el-option-group label="🛒 购物相关">
              <el-option label="购物车" value="/pages/cart/cart" />
              <el-option label="商品列表" value="/pages/product/list" />
            </el-option-group>
          </el-select>
        </el-form-item>
        
        <!-- 外部链接 -->
        <el-form-item v-if="form.linkType === 'url'" label="链接地址" prop="linkUrl">
          <el-input v-model="form.linkUrl" placeholder="请输入完整URL地址，如：https://example.com" />
        </el-form-item>
        
        <!-- 商品选择 -->
        <el-form-item v-if="form.linkType === 'product'" label="目标商品" prop="linkUrl">
          <el-button @click="showProductSelector" icon="Search" :type="selectedProduct.id ? 'success' : 'primary'">
            {{ selectedProduct.productName || '点击选择商品' }}
          </el-button>
          <div v-if="selectedProduct.id" style="margin-top: 10px; padding: 10px; border: 1px dashed #dcdfe6; border-radius: 4px;">
            <span>商品ID: {{ selectedProduct.id }}</span>
            <span style="margin-left: 10px;">价格: ¥{{ selectedProduct.price }}</span>
            <el-button type="text" size="small" @click="clearSelectedProduct" style="margin-left: 10px;">清除</el-button>
          </div>
        </el-form-item>
        
        <!-- 分类选择 -->
        <el-form-item v-if="form.linkType === 'category'" label="目标分类" prop="linkUrl">
          <el-cascader v-model="form.linkUrl" :options="categoryTree" :props="cascaderProps" placeholder="请选择分类" style="width: 100%;" @focus="loadCategories" />
        </el-form-item>
        
        <!-- 店铺选择 -->
        <el-form-item v-if="form.linkType === 'shop'" label="目标店铺" prop="linkUrl">
          <el-select v-model="form.linkUrl" placeholder="请选择店铺" style="width: 100%;" filterable @focus="loadShops">
            <el-option
              v-for="shop in shopList"
              :key="shop.id"
              :label="`${shop.shopName} - ${shop.address || ''}`"
              :value="`/pages/shops/detail?id=${shop.id}`"
            >
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span>{{ shop.shopName }}</span>
                <span style="color: #909399; font-size: 12px;">{{ shop.address }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">数字越小越靠前</span>
        </el-form-item>
        
        <el-form-item label="展示时间">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="开始时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
            </el-col>
            <el-col :span="12">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="结束时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
            </el-col>
          </el-row>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 商品选择器 -->
    <ProductSelector
      v-model="productSelectorVisible"
      :multiple="false"
      @confirm="handleProductSelect"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import ProductSelector from '@/components/ProductSelector.vue'
import { getAllShops } from '@/api/shop'
import { getProductList } from '@/api/product'
import { getCategoryTree } from '@/api/category'
import request from '@/api/request'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const shopList = ref([])

// 商品和分类相关数据
const productList = ref([])
const activityList = ref([])
const productLoading = ref(false)
const categoryTree = ref([])
const productSelectorVisible = ref(false)
const selectedProduct = ref({})

// 分类选择器配置
const cascaderProps = {
  value: 'id',
  label: 'name',
  children: 'children',
  emitPath: false // 只返回最后一级的值
}

// 搜索表单
const searchForm = reactive({
  scopeType: null,
  shopId: null,
  title: '',
  status: null
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表单数据
const form = reactive({
  id: null,
  scopeType: 'global',
  shopId: null,
  title: '',
  imageUrl: '',
  linkType: 'url',
  linkUrl: '',
  sortOrder: 1,
  startTime: null,
  endTime: null,
  status: 1
})

// 表单验证规则
const formRules = {
  title: [
    { required: true, message: '请输入轮播图标题', trigger: 'blur' }
  ],
  imageUrl: [
    { required: true, message: '请上传轮播图片', trigger: 'change' }
  ],
  linkType: [
    { required: true, message: '请选择跳转类型', trigger: 'change' }
  ],
  sortOrder: [
    { required: true, message: '请输入排序值', trigger: 'blur' }
  ]
}

// 加载店铺列表
const loadShops = async () => {
  try {
    const response = await getAllShops()
    shopList.value = response || []
  } catch (error) {
    console.error('加载店铺列表失败:', error)
  }
}

// 处理适用范围变化
const handleScopeTypeChange = (value) => {
  if (value === 'global') {
    form.shopId = null
  }
}

// 从linkUrl中提取ID
const extractIdFromUrl = (linkUrl) => {
  if (!linkUrl) return null
  const match = linkUrl.match(/id=(\d+)/)
  if (match) return parseInt(match[1])
  // 如果linkUrl本身就是数字
  if (/^\d+$/.test(linkUrl)) return parseInt(linkUrl)
  return null
}

// 获取跳转目标名称
const getTargetName = (row, type) => {
  const targetId = extractIdFromUrl(row.linkUrl)
  if (!targetId) return row.linkUrl || '-'
  
  if (type === 'product') {
    const product = productList.value.find(p => p.id === targetId)
    return product ? product.productName : `商品ID: ${targetId}`
  } else if (type === 'shop') {
    const shop = shopList.value.find(s => s.id === targetId)
    return shop ? shop.shopName : `店铺ID: ${targetId}`
  } else if (type === 'category') {
    return `分类ID: ${targetId}`
  } else if (type === 'activity') {
    const activity = activityList.value.find(a => a.id === targetId)
    return activity ? activity.title : `活动ID: ${targetId}`
  }
  return row.linkUrl || '-'
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      shopId: searchForm.scopeType === 'global' ? 0 : searchForm.shopId || undefined,
      title: searchForm.title || undefined,
      status: searchForm.status !== null ? searchForm.status : undefined
    }
    
    const data = await request.get('/api/banner/list', { params })
    tableData.value = data.records || []
    pagination.total = data.total || 0
    
    // 填充跳转目标名称
    await fillTargetNames()
  } catch (error) {
    console.error('加载轮播图数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 填充跳转目标名称
const fillTargetNames = async () => {
  // 确保商品、店铺和活动列表已加载
  if (productList.value.length === 0) {
    await loadProducts()
  }
  if (shopList.value.length === 0) {
    await loadShops()
  }
  if (activityList.value.length === 0) {
    await loadActivities()
  }
  
  // 为每条记录填充目标名称
  tableData.value.forEach(row => {
    const targetId = extractIdFromUrl(row.linkUrl)
    if (targetId) {
      if (row.linkType === 2) {
        const product = productList.value.find(p => p.id === targetId)
        row.targetName = product ? product.productName : null
      } else if (row.linkType === 5) {
        const shop = shopList.value.find(s => s.id === targetId)
        row.targetName = shop ? shop.shopName : null
      } else if (row.linkType === 6) {
        const activity = activityList.value.find(a => a.id === targetId)
        row.targetName = activity ? activity.title : null
      }
    }
  })
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    title: '',
    status: null
  })
  handleSearch()
}

// 新建 - 跳转到详情页
const handleAdd = () => {
  router.push('/marketing/banner/add')
}

// 查看 - 跳转到详情页
const handleView = (row) => {
  router.push(`/marketing/banner/view/${row.id}`)
}

// 编辑 - 跳转到详情页
const handleEdit = (row) => {
  router.push(`/marketing/banner/edit/${row.id}`)
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该轮播图？', '提示', {
      type: 'warning'
    })
    
    await request.delete(`/api/banner/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除轮播图失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '启用' : '停用'
  try {
    await request.put(`/api/banner/${row.id}/status`, null, {
      params: { status: row.status }
    })
    ElMessage.success(`${action}成功`)
  } catch (error) {
    console.error('切换轮播图状态失败:', error)
    ElMessage.error(`${action}失败`)
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      // 准备提交数据，转换linkType为数字
      const submitData = { ...form }
      
      // 字符串linkType转换为对应的数字
      const linkTypeMap = {
        'url': 1,        // URL链接
        'product': 2,    // 商品
        'category': 3,   // 分类
        'miniprogram': 4,// 小程序页面
        'shop': 5        // 店铺详情
      }
      
      if (typeof submitData.linkType === 'string') {
        submitData.linkType = linkTypeMap[submitData.linkType] || 1
      }
      
      console.log('提交数据:', submitData)
      
      if (isEdit.value) {
        await request.put('/api/banner', submitData)
        ElMessage.success('更新成功')
      } else {
        await request.post('/api/banner', submitData)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('保存轮播图失败:', error)
      ElMessage.error('保存失败')
    }
  })
}

// 分页变化
const handleSizeChange = (size) => {
  pagination.size = size
  loadData()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadData()
}

// 加载商品列表
const loadProducts = async () => {
  if (productList.value.length > 0) return // 避免重复加载
  
  try {
    productLoading.value = true
    const response = await getProductList({ current: 1, size: 50, status: 1 }) // 只加载上架商品
    console.log('商品列表响应:', response)
    
    if (response && response.records) {
      productList.value = response.records
      console.log('加载的商品数量:', response.records.length)
      console.log('第一个商品数据:', response.records[0])
    } else if (response && Array.isArray(response)) {
      productList.value = response
      console.log('加载的商品数量:', response.length)
    } else {
      console.warn('商品数据格式异常:', response)
      productList.value = []
    }
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载商品列表失败')
  } finally {
    productLoading.value = false
  }
}

// 加载活动列表
const loadActivities = async () => {
  if (activityList.value.length > 0) return // 避免重复加载
  
  try {
    const res = await request.get('/api/activity/list', { params: { current: 1, size: 100, status: 1 } })
    // API返回的是分组对象，合并所有活动
    if (res && typeof res === 'object' && !Array.isArray(res)) {
      activityList.value = [
        ...(res.ongoingActivities || []),
        ...(res.previewActivities || []),
        ...(res.pastActivities || [])
      ]
    } else if (res && res.records) {
      activityList.value = res.records
    } else {
      activityList.value = res || []
    }
  } catch (error) {
    console.error('加载活动列表失败:', error)
  }
}

// 搜索商品
const searchProducts = async (query) => {
  if (!query) {
    loadProducts()
    return
  }
  
  try {
    productLoading.value = true
    const response = await getProductList({ 
      current: 1, 
      size: 20, 
      name: query 
    })
    if (response && response.records) {
      productList.value = response.records
    }
  } catch (error) {
    console.error('搜索商品失败:', error)
  } finally {
    productLoading.value = false
  }
}

// 加载分类树
const loadCategories = async () => {
  if (categoryTree.value.length > 0) return // 避免重复加载
  
  try {
    const response = await getCategoryTree()
    if (response) {
      categoryTree.value = response
    }
  } catch (error) {
    console.error('加载分类树失败:', error)
  }
}

// 图片加载错误处理
const handleImageError = (event) => {
  // 隐藏加载失败的图片
  event.target.style.display = 'none'
}

// 显示商品选择器
const showProductSelector = () => {
  productSelectorVisible.value = true
}

// 处理商品选择
const handleProductSelect = (products) => {
  if (products && products.length > 0) {
    const product = products[0] // 单选模式取第一个
    selectedProduct.value = product
    form.linkUrl = String(product.id)  // 存储商品ID到linkUrl
    ElMessage.success('商品选择成功')
  }
}

// 清除选中的商品
const clearSelectedProduct = () => {
  selectedProduct.value = {}
  form.linkUrl = ''
}

// 表格选择变化处理
const handleSelectionChange = () => {
  // 多选变化处理
}

onMounted(() => {
  loadShops()
  loadData()
})
</script>

<style scoped>
.banner-page {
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

.search-section {
  margin-bottom: var(--spacing-lg, 20px);
  padding: var(--spacing-lg, 20px);
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: var(--radius-lg, 12px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
}

.actions-section {
  margin-bottom: var(--spacing-lg, 20px);
  display: flex;
  gap: var(--spacing-sm, 12px);
}

.pagination {
  margin-top: var(--spacing-lg, 20px);
  display: flex;
  justify-content: flex-end;
}

.el-table {
  margin-top: var(--spacing-md, 16px);
}

.el-image {
  border-radius: var(--radius-sm, 4px);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.el-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 商品选择器样式 */
.product-selector-wrapper {
  width: 100%;
}

.selected-product-info {
  margin-top: 12px;
  padding: 12px;
  border: 1px dashed #d9ecff;
  border-radius: 6px;
  background: #f0f9ff;
}

.product-card {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-thumb {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
}

.product-details {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
  font-size: 12px;
}

.product-id {
  color: #909399;
}

.product-price {
  color: #f56c6c;
  font-weight: 500;
}

.product-extra {
  display: flex;
  gap: 12px;
  font-size: 11px;
  color: #909399;
}

.product-stock {
  color: #67c23a;
}

.product-shop {
  color: #409eff;
}

/* 操作按钮布局 */
.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 8px;
  justify-content: center;
}

.action-buttons .el-button {
  margin: 0 !important;
  padding: 4px 0;
}
</style>
