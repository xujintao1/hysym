<template>
  <el-dialog
    v-model="visible"
    title="选择商品"
    width="1200px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="product-selector">
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索商品名称"
              prefix-icon="Search"
              @input="handleSearch"
              clearable
            />
          </el-col>
          <el-col :span="6">
            <el-select v-model="selectedCategoryId" placeholder="选择分类" clearable @change="handleCategoryChange">
              <el-option label="全部分类" :value="null" />
              <el-option
                v-for="category in categoryList"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-select v-model="selectedStatus" placeholder="商品状态" @change="handleStatusChange">
              <el-option label="全部状态" :value="null" />
              <el-option label="上架" :value="1" />
              <el-option label="下架" :value="0" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-button type="primary" @click="handleRefresh" icon="Refresh">刷新</el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 主要内容区域 -->
      <div class="main-content">
        <!-- 左侧：店铺列表 -->
        <div class="shop-panel">
          <div class="panel-header">
            <h4>店铺列表 ({{ shopList.length }})</h4>
          </div>
          <div class="shop-list" v-loading="shopLoading">
            <div
              v-for="shop in shopList"
              :key="shop.id"
              class="shop-item"
              :class="{ active: selectedShopId === shop.id }"
              @click="handleShopSelect(shop)"
            >
              <div class="shop-info">
                <div class="shop-name">{{ shop.shopName }}</div>
                <div class="shop-meta">
                  <span class="product-count">{{ shop.productCount || 0 }}个商品</span>
                  <span class="shop-status" :class="shop.status === 1 ? 'active' : 'inactive'">
                    {{ shop.status === 1 ? '营业中' : '已关闭' }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧：商品列表 -->
        <div class="product-panel">
          <div class="panel-header">
            <h4>
              商品列表 
              <span v-if="selectedShop">({{ selectedShop.shopName }})</span>
              <span class="product-total">({{ productPagination.total }})</span>
            </h4>
            <div class="header-actions">
              <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
              <span class="selected-count">已选择: {{ selectedProducts.length }}</span>
            </div>
          </div>
          
          <div class="product-list" v-loading="productLoading">
            <div v-if="productList.length === 0" class="empty-state">
              <el-empty description="暂无商品数据" />
            </div>
            <div
              v-for="product in productList"
              :key="product.id"
              class="product-item"
              :class="{ selected: isProductSelected(product.id) }"
              @click="handleProductSelect(product)"
            >
              <el-checkbox
                :model-value="isProductSelected(product.id)"
                @change="(checked) => handleProductCheck(product, checked)"
                @click.stop
              />
              <img
                :src="product.mainImage || product.image || '/placeholder.jpg'"
                :alt="product.productName || product.name"
                class="product-image"
                @error="handleImageError"
              />
              <div class="product-info">
                <div class="product-name">{{ product.productName || product.name }}</div>
                <div class="product-meta">
                  <span class="product-id">ID: {{ product.id }}</span>
                  <span class="product-prices">
                    <span class="original-price" v-if="product.originalPrice">原价: ¥{{ product.originalPrice }}</span>
                    <span class="product-price">售价: ¥{{ product.price || '0.00' }}</span>
                  </span>
                </div>
                <div class="product-extra">
                  <span class="product-stock" :class="{ 'low-stock': product.stock < 10 }">
                    库存: {{ product.stock || 0 }}
                  </span>
                  <span class="product-sales">销量: {{ product.salesCount || 0 }}</span>
                  <span class="product-status" :class="product.status === 1 ? 'online' : 'offline'">
                    {{ product.status === 1 ? '上架' : '下架' }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <!-- 分页 -->
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="productPagination.current"
              v-model:page-size="productPagination.size"
              :page-sizes="[20, 50, 100, 200]"
              :total="productPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleProductSizeChange"
              @current-change="handleProductCurrentChange"
            />
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <div class="selected-info">
          已选择 {{ selectedProducts.length }} 个商品
        </div>
        <div class="footer-actions">
          <el-button @click="handleClose">取消</el-button>
          <el-button type="primary" @click="handleConfirm" :disabled="selectedProducts.length === 0">
            确定选择
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProductList } from '@/api/product'
import { getAllShops } from '@/api/shop'
import { getCategoryTree } from '@/api/category'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  multiple: {
    type: Boolean,
    default: true
  },
  selectedIds: {
    type: Array,
    default: () => []
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'confirm'])

// 响应式数据
const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const shopLoading = ref(false)
const productLoading = ref(false)
const shopList = ref([])
const productList = ref([])
const categoryList = ref([])
const selectedProducts = ref([])
const selectedShopId = ref(null)
const selectedShop = ref(null)
const selectedCategoryId = ref(null)
const selectedStatus = ref(1) // 默认只显示上架商品
const searchKeyword = ref('')

// 分页数据
const productPagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 全选状态
const selectAll = computed({
  get: () => {
    return productList.value.length > 0 && 
           productList.value.every(product => isProductSelected(product.id))
  },
  set: (value) => {
    if (value) {
      productList.value.forEach(product => {
        if (!isProductSelected(product.id)) {
          selectedProducts.value.push(product)
        }
      })
    } else {
      selectedProducts.value = selectedProducts.value.filter(
        selected => !productList.value.some(product => product.id === selected.id)
      )
    }
  }
})

// 方法
const isProductSelected = (productId) => {
  return selectedProducts.value.some(product => product.id === productId)
}

// 默认占位图（灰色背景+图标的SVG）
const PLACEHOLDER_IMAGE = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="100" height="100" viewBox="0 0 100 100"%3E%3Crect fill="%23f5f5f5" width="100" height="100"/%3E%3Cpath fill="%23ccc" d="M35 40h30v20H35z"/%3E%3Ccircle fill="%23ccc" cx="60" cy="35" r="5"/%3E%3C/svg%3E'

const handleImageError = (event) => {
  event.target.src = PLACEHOLDER_IMAGE
}

const loadShops = async () => {
  try {
    shopLoading.value = true
    const response = await getAllShops()
    shopList.value = response || []
    
    // 获取每个店铺的商品数量
    for (const shop of shopList.value) {
      try {
        const productResponse = await getProductList({
          current: 1,
          size: 1,
          shopId: shop.id,
          status: selectedStatus.value
        })
        shop.productCount = productResponse?.total || 0
      } catch (error) {
        shop.productCount = 0
      }
    }
  } catch (error) {
    console.error('加载店铺列表失败:', error)
    ElMessage.error('加载店铺列表失败')
  } finally {
    shopLoading.value = false
  }
}

// 递归展开树形结构为平级列表（带层级标识）
const flattenCategoryTree = (tree, level = 0, prefix = '') => {
  const result = []
  if (!tree || !Array.isArray(tree)) return result
  
  tree.forEach((item, index) => {
    const indent = '　'.repeat(level) // 全角空格缩进
    const levelPrefix = level > 0 ? `${prefix}├─ ` : ''
    result.push({
      id: item.id,
      name: `${indent}${levelPrefix}${item.categoryName || item.name}`,
      originalName: item.categoryName || item.name,
      level: level,
      parentId: item.parentId || item.parent_id
    })
    
    if (item.children && item.children.length > 0) {
      const childPrefix = level > 0 ? prefix + '│　' : ''
      result.push(...flattenCategoryTree(item.children, level + 1, childPrefix))
    }
  })
  return result
}

const loadCategories = async () => {
  try {
    const response = await getCategoryTree()
    // 将树形结构展开为带层级的平级列表
    categoryList.value = flattenCategoryTree(response || [])
    console.log('分类列表加载成功:', categoryList.value.length)
  } catch (error) {
    console.error('加载分类列表失败:', error)
  }
}

const loadProducts = async () => {
  try {
    productLoading.value = true
    const params = {
      current: productPagination.current,
      size: productPagination.size,
      status: selectedStatus.value
    }
    
    if (selectedShopId.value) {
      params.shopId = selectedShopId.value
    }
    if (selectedCategoryId.value) {
      params.categoryId = selectedCategoryId.value
    }
    if (searchKeyword.value) {
      params.productName = searchKeyword.value // 后端期望的是productName参数
    }
    
    console.log('🔍 商品查询参数:', {
      selectedShopId: selectedShopId.value,
      selectedShop: selectedShop.value?.shopName,
      params: params
    })
    console.log('📋 关键参数 - shopId:', params.shopId, '店铺名称:', selectedShop.value?.shopName)
    
    const response = await getProductList(params)
    productList.value = response?.records || response || []
    productPagination.total = response?.total || 0
    
    const shopIds = [...new Set(productList.value.map(p => p.shopId || p.shop_id))]
    console.log('📦 商品查询结果:', {
      params,
      count: productList.value.length,
      total: productPagination.total,
      firstProduct: productList.value[0],
      shopIds: shopIds
    })
    console.log('🎯 关键结果 - 商品数量:', productList.value.length, '涉及店铺ID:', shopIds)
    
    // 验证商品是否属于选中的店铺
    if (selectedShopId.value && productList.value.length > 0) {
      const mismatchedProducts = productList.value.filter(product => {
        const productShopId = product.shopId || product.shop_id
        return productShopId != selectedShopId.value
      })
      
      if (mismatchedProducts.length > 0) {
        console.warn('⚠️ 发现不匹配的商品:', {
          selectedShopId: selectedShopId.value,
          mismatchedProducts: mismatchedProducts.map(p => ({
            id: p.id,
            name: p.productName || p.name,
            shopId: p.shopId || p.shop_id
          }))
        })
      }
    }
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载商品列表失败')
  } finally {
    productLoading.value = false
  }
}

const handleShopSelect = (shop) => {
  console.log('🏪 选择店铺:', {
    shopId: shop.id,
    shopName: shop.shopName,
    shopData: shop
  })
  
  selectedShopId.value = shop.id
  selectedShop.value = shop
  productPagination.current = 1
  loadProducts()
}

const handleProductSelect = (product) => {
  if (props.multiple) {
    handleProductCheck(product, !isProductSelected(product.id))
  } else {
    selectedProducts.value = [product]
  }
}

const handleProductCheck = (product, checked) => {
  if (checked) {
    if (!isProductSelected(product.id)) {
      selectedProducts.value.push(product)
    }
  } else {
    selectedProducts.value = selectedProducts.value.filter(p => p.id !== product.id)
  }
}

const handleSelectAll = (checked) => {
  selectAll.value = checked
}

const handleSearch = () => {
  productPagination.current = 1
  loadProducts()
}

const handleCategoryChange = () => {
  productPagination.current = 1
  loadProducts()
}

const handleStatusChange = () => {
  productPagination.current = 1
  loadProducts()
  loadShops() // 重新加载店铺商品数量
}

const handleRefresh = () => {
  loadShops()
  loadProducts()
}

const handleProductSizeChange = (size) => {
  productPagination.size = size
  productPagination.current = 1
  loadProducts()
}

const handleProductCurrentChange = (current) => {
  productPagination.current = current
  loadProducts()
}

const handleConfirm = () => {
  emit('confirm', selectedProducts.value)
  handleClose()
}

const handleClose = () => {
  visible.value = false
}

// 监听对话框打开
watch(visible, (newValue) => {
  if (newValue) {
    selectedProducts.value = []
    selectedShopId.value = null
    selectedShop.value = null
    productPagination.current = 1
    loadShops()
    loadCategories()
    loadProducts()
  }
})

// 初始化已选择的商品
watch(() => props.selectedIds, (newIds) => {
  if (newIds && newIds.length > 0) {
    // 这里可以根据ID加载已选择的商品信息
    console.log('初始化已选择商品:', newIds)
  }
}, { immediate: true })
</script>

<style scoped>
.product-selector {
  height: 600px;
  display: flex;
  flex-direction: column;
}

.search-section {
  margin-bottom: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.main-content {
  flex: 1;
  display: flex;
  gap: 16px;
  min-height: 0;
}

.shop-panel {
  width: 300px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
}

.product-panel {
  flex: 1;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.panel-header {
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
  background: #fafafa;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-header h4 {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
}

.product-total {
  color: #909399;
  font-weight: normal;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.selected-count {
  font-size: 12px;
  color: #409eff;
}

.shop-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.shop-item {
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.shop-item:hover {
  border-color: #409eff;
  background: #f0f9ff;
}

.shop-item.active {
  border-color: #409eff;
  background: #e6f7ff;
}

.shop-info .shop-name {
  font-weight: 500;
  margin-bottom: 4px;
}

.shop-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

.shop-status.active {
  color: #67c23a;
}

.shop-status.inactive {
  color: #f56c6c;
}

.product-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.product-item:hover {
  border-color: #409eff;
  background: #f0f9ff;
}

.product-item.selected {
  border-color: #409eff;
  background: #e6f7ff;
}

.product-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
  margin: 0 12px;
  border: 1px solid #e4e7ed;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-weight: 500;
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

.product-prices {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}

.original-price {
  color: #909399;
  text-decoration: line-through;
  font-size: 11px;
}

.product-price {
  color: #f56c6c;
  font-weight: 500;
}

.product-extra {
  display: flex;
  gap: 12px;
  font-size: 11px;
}

.product-stock {
  color: #67c23a;
}

.product-stock.low-stock {
  color: #e6a23c;
}

.product-sales {
  color: #909399;
}

.product-status.online {
  color: #67c23a;
}

.product-status.offline {
  color: #f56c6c;
}

.pagination-wrapper {
  padding: 16px;
  border-top: 1px solid #e4e7ed;
  background: #fafafa;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.selected-info {
  font-size: 14px;
  color: #409eff;
}

.footer-actions {
  display: flex;
  gap: 12px;
}
</style>
