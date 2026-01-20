<template>
  <el-dialog
    v-model="dialogVisible"
    title="管理商品"
    width="1400px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="products-manager">
      <!-- 工具栏 -->
      <div class="toolbar">
        <el-button type="primary" icon="Plus" @click="handleAddProducts">
          添加商品
        </el-button>
        <el-button icon="Delete" @click="handleBatchDelete" :disabled="selectedRows.length === 0">
          批量删除
        </el-button>
        <div class="toolbar-info">
          <el-tag>共 {{ productList.length }} 个商品</el-tag>
        </div>
      </div>

      <!-- 商品列表 -->
      <el-table
        :data="productList"
        border
        stripe
        @selection-change="handleSelectionChange"
        v-loading="loading" 
      >
        <el-table-column type="selection" width="55" />
        <el-table-column label="商品图片" width="100" >
          <template #default="{ row }">
            <el-image
              :src="row.productImage"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px"
              :preview-src-list="[row.productImage]"
            />
          </template>
        </el-table-column>
        <el-table-column label="商品名称" prop="productName" min-width="200" show-overflow-tooltip />
        <el-table-column label="原价" width="100" >
          <template #default="{ row }">
            <span style="color: #999; text-decoration: line-through">
              ¥{{ row.originalPrice }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="促销价" width="120" >
          <template #default="{ row }">
            <el-input-number
              v-model="row.promotionPrice"
              :min="0.01"
              :max="row.originalPrice"
              :precision="2"
              :step="1"
              size="small"
              @change="handlePriceChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="库存" width="120" >
          <template #default="{ row }">
            <el-input-number
              v-model="row.stock"
              :min="0"
              :step="10"
              size="small"
            />
          </template>
        </el-table-column>
        <el-table-column label="排序" width="100" >
          <template #default="{ row }">
            <el-input-number
              v-model="row.sortOrder"
              :min="0"
              size="small"
            />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" >
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right" >
          <template #default="{ row }">
            <el-button
              type="danger"
              size="small"
              text
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 提示信息 -->
      <div v-if="productList.length === 0" class="empty-hint">
        <el-empty description="暂无商品，请点击上方“添加商品”按钮开始添加" />
      </div>
    </div>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          保存
        </el-button>
      </span>
    </template>

    <!-- 商品选择器 -->
    <product-selector
      v-model="selectorVisible"
      :multiple="true"
      :selected-ids="selectedProductIds"
      @confirm="handleProductsSelected"
    />
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import ProductSelector from '@/components/ProductSelector.vue'
import request from '@/api/request'

// Props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  activityId: {
    type: Number,
    default: null
  }
})

// Emits
const emit = defineEmits(['update:visible', 'success'])

// 响应式数据
const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

const loading = ref(false)
const saving = ref(false)
const selectorVisible = ref(false)
const productList = ref([])
const selectedRows = ref([])

// 已选商品ID列表
const selectedProductIds = computed(() => {
  return productList.value.map(item => item.productId)
})

// 监听活动ID变化，加载商品
watch(() => props.activityId, (newVal) => {
  if (newVal) {
    loadProducts()
  }
}, { immediate: true })

// 加载商品列表
const loadProducts = async () => {
  if (!props.activityId) return
  
  loading.value = true
  try {
    const response = await request.get(`/api/category-day/${props.activityId}/products`)
    if (response.data.code === 200) {
      productList.value = data || []
    }
  } catch (error) {
    console.error('加载商品失败:', error)
    ElMessage.error('加载商品失败')
  } finally {
    loading.value = false
  }
}

// 添加商品
const handleAddProducts = () => {
  selectorVisible.value = true
}

// 商品选择确认
const handleProductsSelected = (products) => {
  products.forEach(product => {
    // 检查是否已存在
    const exists = productList.value.some(item => item.productId === product.id)
    if (!exists) {
      productList.value.push({
        productId: product.id,
        productName: product.productName || product.name,
        productImage: product.mainImage || product.image,
        originalPrice: product.price || 0,
        promotionPrice: (product.price * 0.9).toFixed(2), // 默认9折
        stock: product.stock || 100,
        sortOrder: productList.value.length + 1,
        status: 1
      })
    }
  })
  ElMessage.success(`成功添加 ${products.length} 个商品`)
}

// 价格变化
const handlePriceChange = (row) => {
  if (row.promotionPrice > row.originalPrice) {
    ElMessage.warning('促销价不能高于原价')
    row.promotionPrice = row.originalPrice
  }
}

// 删除商品
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除商品"${row.productName}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const index = productList.value.findIndex(item => item.productId === row.productId)
    if (index > -1) {
      productList.value.splice(index, 1)
      ElMessage.success('删除成功')
    }
  }).catch(() => {})
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedRows.value.length} 个商品吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const idsToDelete = selectedRows.value.map(item => item.productId)
    productList.value = productList.value.filter(item => !idsToDelete.includes(item.productId))
    ElMessage.success(`成功删除 ${idsToDelete.length} 个商品`)
  }).catch(() => {})
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 保存
const handleSave = async () => {
  if (productList.value.length === 0) {
    ElMessage.warning('请至少添加一个商品')
    return
  }
  
  saving.value = true
  try {
    const response = await request.post(`/api/category-day/${props.activityId}/products/batch`, {
      products: productList.value
    })
    
    if (response.data.code === 200) {
      ElMessage.success('保存成功')
      emit('success')
      handleClose()
    } else {
      ElMessage.error(response.data.message || '保存失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 关闭对话框
const handleClose = () => {
  productList.value = []
  selectedRows.value = []
  dialogVisible.value = false
}
</script>

<style scoped lang="scss">
.products-manager {
  min-height: 400px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  
  .toolbar-info {
    margin-left: auto;
  }
}

.empty-hint {
  padding: 40px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
