<template>
  <div class="product-edit-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-icon class="title-icon" :size="22"><Goods /></el-icon>
        <h2 class="page-title">{{ isEdit ? '编辑商品' : '新增商品' }}</h2>
      </div>
      <div class="header-right">
        <el-button @click="goBack" plain>
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="edit-content" v-loading="loading">
      <el-row :gutter="24">
        <!-- 左侧：基本信息 -->
        <el-col :span="16">
          <el-card class="form-card">
            <template #header>
              <span class="card-title">基本信息</span>
            </template>
            
            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              label-width="100px"
              label-position="right"
            >
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="商品名称" prop="productName">
                    <el-input v-model="form.productName" placeholder="请输入商品名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="商品编码" prop="productCode">
                    <el-input v-model="form.productCode" placeholder="系统自动生成" disabled>
                      <template #append>
                        <el-button @click="regenerateCode" :icon="Refresh" title="重新生成"></el-button>
                      </template>
                    </el-input>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="所属店铺" prop="shopId">
                    <el-select v-model="form.shopId" placeholder="请选择店铺" style="width: 100%">
                      <el-option
                        v-for="shop in shopList"
                        :key="shop.id"
                        :label="shop.shopName"
                        :value="shop.id"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="所属品牌" prop="brandId">
                    <el-select v-model="form.brandId" placeholder="请选择品牌" clearable style="width: 100%">
                      <el-option
                        v-for="brand in brandList"
                        :key="brand.id"
                        :label="brand.name"
                        :value="brand.id"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="商品分类" prop="categoryPath">
                    <el-cascader
                      v-model="form.categoryPath"
                      :options="categoryTreeData"
                      :props="{
                        value: 'id',
                        label: 'name',
                        children: 'children',
                        checkStrictly: true,
                        emitPath: true
                      }"
                      placeholder="请选择分类"
                      clearable
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-divider content-position="left">价格与库存</el-divider>

              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="售价" prop="price">
                    <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="原价">
                    <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="库存" prop="stock">
                    <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20" v-if="isEdit">
                <el-col :span="8">
                  <el-form-item label="销量">
                    <el-input-number v-model="form.salesCount" :min="0" style="width: 100%" />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-divider content-position="left">商品描述</el-divider>

              <el-form-item label="商品描述">
                <el-input 
                  v-model="form.description" 
                  type="textarea" 
                  :rows="4" 
                  placeholder="请输入商品描述"
                />
              </el-form-item>

              <el-divider content-position="left">商品规格</el-divider>

              <el-form-item label="商品规格">
                <SpecificationEditor 
                  v-model="form.specifications" 
                  tip="配置商品规格（如颜色、尺码）"
                />
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>

        <!-- 右侧：图片和状态 -->
        <el-col :span="8">
          <el-card class="form-card">
            <template #header>
              <span class="card-title">商品图片</span>
            </template>

            <el-form label-width="80px">
              <el-form-item label="主图">
                <ImageUpload 
                  v-model="form.mainImage" 
                  placeholder="上传商品主图"
                  tip="建议尺寸: 800x800px"
                />
              </el-form-item>
              
              <el-form-item label="轮播图">
                <MultiImageUpload 
                  v-model="form.images" 
                  :max-count="5"
                  placeholder="上传轮播图（最多5张）"
                  tip="建议尺寸: 750x750px"
                />
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="form-card">
            <template #header>
              <span class="card-title">状态设置</span>
            </template>

            <el-form label-width="80px">
              <el-form-item label="上架状态">
                <el-switch
                  v-model="form.status"
                  :active-value="1"
                  :inactive-value="0"
                  active-text="上架"
                  inactive-text="下架"
                />
              </el-form-item>

              <el-form-item label="推荐商品">
                <el-switch
                  v-model="form.isRecommend"
                  :active-value="1"
                  :inactive-value="0"
                  active-text="是"
                  inactive-text="否"
                />
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 底部操作按钮 -->
    <div class="action-footer">
      <el-button @click="goBack">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        {{ isEdit ? '保存修改' : '创建商品' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Goods, Refresh } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload.vue'
import MultiImageUpload from '@/components/MultiImageUpload.vue'
import SpecificationEditor from '@/components/SpecificationEditor.vue'
import { getProductById, createProduct, updateProduct } from '@/api/product'
import { getAllShops } from '@/api/shop'
import { getCategoryTree } from '@/api/category'
import { getActiveBrands } from '@/api/brand'
import { getImageUrl } from '@/utils/image'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)

// 判断是编辑还是新增
const isEdit = computed(() => !!route.params.id)

// 下拉数据
const shopList = ref([])
const brandList = ref([])
const categoryTreeData = ref([])

// 表单数据
const form = reactive({
  id: null,
  productName: '',
  productCode: '',
  shopId: null,
  brandId: null,
  categoryId: null,
  categoryPath: [],
  price: 0,
  originalPrice: null,
  stock: 0,
  salesCount: 0,
  mainImage: '',
  images: [],
  description: '',
  specifications: '',
  status: 1,
  isRecommend: 0
})

/**
 * 生成唯一商品编码
 * 格式: P + 年月日时分秒 + 4位随机数
 * 示例: P202512151430001234
 */
const generateProductCode = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  const ms = String(now.getMilliseconds()).padStart(3, '0')
  const random = String(Math.floor(Math.random() * 10000)).padStart(4, '0')
  return `P${year}${month}${day}${hours}${minutes}${seconds}${ms}${random}`
}

// 重新生成商品编码
const regenerateCode = () => {
  form.productCode = generateProductCode()
}

// 表单验证规则
const rules = {
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  shopId: [{ required: true, message: '请选择店铺', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

// 返回列表
const goBack = () => {
  router.push('/product/list')
}

// 加载下拉数据
const loadSelectData = async () => {
  try {
    const [shops, brands, categories] = await Promise.all([
      getAllShops(),
      getActiveBrands(),
      getCategoryTree()
    ])
    shopList.value = shops || []
    brandList.value = brands || []
    categoryTreeData.value = categories || []
  } catch (error) {
    console.error('加载下拉数据失败:', error)
  }
}

// 加载商品数据（编辑模式）
const loadProduct = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const product = await getProductById(id)
    if (product) {
      // 填充表单
      form.id = product.id
      form.productName = product.productName
      form.productCode = product.productCode
      form.shopId = product.shopId
      form.brandId = product.brandId
      form.categoryId = product.categoryId
      form.price = product.price
      form.originalPrice = product.originalPrice
      form.stock = product.stock
      form.salesCount = product.salesCount || 0
      form.mainImage = product.mainImage ? getImageUrl(product.mainImage) : ''
      form.description = product.description || ''
      form.status = product.status
      form.isRecommend = product.isRecommend || 0
      
      // 处理轮播图
      if (product.images) {
        try {
          const images = typeof product.images === 'string' 
            ? JSON.parse(product.images) 
            : product.images
          form.images = Array.isArray(images) ? images.map(img => getImageUrl(img)) : []
        } catch {
          form.images = []
        }
      }
      
      // 处理规格
      form.specifications = product.specifications || ''
      
      // 处理分类路径（需要从分类树中查找）
      if (product.categoryId) {
        form.categoryPath = findCategoryPath(categoryTreeData.value, product.categoryId)
      }
    }
  } catch (error) {
    console.error('加载商品失败:', error)
    ElMessage.error('加载商品数据失败')
  } finally {
    loading.value = false
  }
}

// 查找分类路径
const findCategoryPath = (tree, targetId, path = []) => {
  for (const node of tree) {
    const currentPath = [...path, node.id]
    if (node.id === targetId) {
      return currentPath
    }
    if (node.children && node.children.length > 0) {
      const result = findCategoryPath(node.children, targetId, currentPath)
      if (result.length > 0) {
        return result
      }
    }
  }
  return []
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请完善必填信息')
    return
  }

  submitting.value = true
  try {
    // 处理分类ID（取最后一级）
    const categoryId = form.categoryPath && form.categoryPath.length > 0 
      ? form.categoryPath[form.categoryPath.length - 1] 
      : null

    const submitData = {
      ...form,
      categoryId,
      // 将轮播图数组转为JSON字符串
      images: form.images && form.images.length > 0 ? JSON.stringify(form.images) : null
    }
    
    // 移除不需要的字段
    delete submitData.categoryPath

    if (isEdit.value) {
      await updateProduct(submitData)
      ElMessage.success('保存成功')
    } else {
      await createProduct(submitData)
      ElMessage.success('创建成功')
    }
    
    goBack()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error(isEdit.value ? '保存失败' : '创建失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadSelectData()
  if (isEdit.value) {
    await loadProduct()
  } else {
    // 新增模式：自动生成商品编码
    form.productCode = generateProductCode()
  }
})
</script>

<style scoped>
.product-edit-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 100px);
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  color: #667eea;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1d2c;
}

.action-footer {
  margin-top: 16px;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.form-card {
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

:deep(.el-divider__text) {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}
</style>
